package com.aymanfouda.askyourdocuments.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.rag.Query;
import org.springframework.ai.rag.preretrieval.query.transformation.QueryTransformer;
import org.springframework.ai.session.CreateSessionRequest;
import org.springframework.ai.session.Session;
import org.springframework.ai.session.SessionEvent;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.StreamUtils;

import com.aymanfouda.askyourdocuments.dto.ChatRagResponse;
import com.aymanfouda.askyourdocuments.dto.SourceReferenceMetadata;

@Service 
public class RagService {

    private final ChatClient chatClient;
    private final VectorStore vectorStore;
    private final SessionService sessionService;
    private final QueryTransformer queryTransformer;

    private final String systemPrompt;

    private static final Pattern CITATION_PATTERN =
        Pattern.compile("\\[(§\\d+(?:\\s*,\\s*§\\d+)*)\\]");

    public RagService(
            OllamaChatModel chatModel, 
            VectorStore vectorStore,
            SessionService sessionService,
            QueryTransformer queryTransformer,
            @Value("${rag-system-prompt.path}") Resource systemPromptSource
        ) {
        this.chatClient = ChatClient.create(chatModel);
        this.vectorStore = vectorStore;
        this.sessionService = sessionService;
        this.queryTransformer = queryTransformer;
        this.systemPrompt = loadSystemPrompt(systemPromptSource);
    }

    public ChatRagResponse getChatResponse(String conversationId, String message) {

        Session session;

        // Create new session if needed
        if(conversationId == null || conversationId.isBlank()) {

            // Create session title
            String title = message.length() > 60
                ? message.substring(0, 60) + "..."
                : message;

            session = sessionService.create(
                CreateSessionRequest.builder()
                    .timeToLive(Duration.ofDays(60))
                    .metadata("title", title)
                    .build()
            );
        } else {
            session = sessionService.findById(conversationId);
        }

        String sessionId = session.id();

        // Retrieve previous messages from the conversation
        List<Message> history = sessionService.getActiveMessages(sessionId);
        
        // Transform the current question into a standalone retrieval query
        String retrievalQuery = message;
        
        if (!history.isEmpty()) {
            Query query = Query.builder()
                    .text(message)
                    .history(history)
                    .build();

            retrievalQuery = queryTransformer.transform(query).text();
        }

        // Retrieve relevant document chunks
        SearchRequest searchRequest = SearchRequest.builder()
            .query(retrievalQuery)
            .topK(8)
            .similarityThreshold(0.4)
            .build();

        List<org.springframework.ai.document.Document> retrievedChunks = vectorStore
            .similaritySearch(searchRequest);

        // Return early when no relevant chunks are found
        if (retrievedChunks.isEmpty()) {
            String fallbackAnswer = "I couldn't find enough relevant information in your uploaded documents to answer this question." 
                + " Try rephrasing your question or uploading a document that covers this topic.";

            saveConversationTurn(sessionId, message, fallbackAnswer, List.of());

            return new ChatRagResponse(
                sessionId,
                fallbackAnswer,
                List.of()
            );
        }

        // Collect metadata and build the context for each retrieved chunk
        List<SourceReferenceMetadata> sourcesMetadata = new ArrayList<>();
        StringBuilder context = new StringBuilder();

        for (int i=0; i < retrievedChunks.size(); i++) {
            org.springframework.ai.document.Document chunk  = retrievedChunks.get(i);
            Map<String, Object> metadata = chunk.getMetadata();

            // Extract the chunk's metadata and assign its source number
            int sourceNumber = i+1;
            String documentId = metadata.get("document_id").toString();
            String fileName = metadata.get("file_name").toString();
            Integer chunkIndex = (Integer) metadata.get("chunk_index");
            List<Integer> pageNumbers = (List<Integer>) metadata.get("page_numbers");
            String text = chunk.getText();

            // Add the chunk's content to the AI context
            context.append("""
                ===== SOURCE %d =====

                sourceNumber: %d
                fileName: %s

                BEGIN SOURCE CONTENT

                %s

                END SOURCE CONTENT

                """.formatted(sourceNumber, sourceNumber, fileName, text));

            // Store the metadata associated with the retrieved chunk
            sourcesMetadata.add(new SourceReferenceMetadata(
                sourceNumber,
                documentId,
                fileName,
                chunkIndex,
                pageNumbers
            ));
        }

        // Construct the user message containing the question and retrieved context
        String userPrompt = """
            Question:
            %s


            Retrieved document excerpts:
            %s
            """.formatted(message, context);

        // Combine the system instructions, user message, and conversation history into a single prompt
        List<Message> promptMessages = new ArrayList<>();

        promptMessages.add(new SystemMessage(systemPrompt));
        promptMessages.addAll(history);
        promptMessages.add(new UserMessage(userPrompt));

        Prompt prompt = new Prompt(promptMessages);

        // Generate an answer
        String answer = chatClient
            .prompt(prompt)
            .call()
            .content();

        // Map original source numbers to new citation numbers based on their first appearance 
        Map<Integer, Integer> citationMap = new LinkedHashMap<>();

        Matcher matcher = CITATION_PATTERN.matcher(answer);
        StringBuffer updatedAnswer = new StringBuffer();

        while (matcher.find()) {

            // Extract individual source numbers from the citation group
            String[] numbers = matcher.group(1).split(",");

            // Collect the new citation numbers while preserving their order and removing duplicates
            Set<Integer> newNumbers = new LinkedHashSet<>();

            for (String number : numbers) {
                Integer original = Integer.parseInt(number.trim().substring(1));

                // Keep only citation numbers that correspond to retrieved chunks
                if (original >= 1 &&
                    original <= retrievedChunks.size()) {

                    // Assign a sequential citation number the first time a source appears
                    citationMap.putIfAbsent(
                        original,
                        citationMap.size() + 1
                    );

                    // Retrieve the new citation number assigned to the original source
                    newNumbers.add(citationMap.get(original));
                }
            }

            // Reconstruct the citation using the new source numbers.
            String replacement = newNumbers.isEmpty()
                ? ""
                : newNumbers.stream()
                    .map(n -> "§" + n)
                    .collect(Collectors.joining(", ", "[", "]"));

            matcher.appendReplacement(
                updatedAnswer,
                Matcher.quoteReplacement(replacement)
            );
        }

        matcher.appendTail(updatedAnswer);

        // Build a filtered source list containing only the chunks cited by the AI
        List<SourceReferenceMetadata> filteredSources = new ArrayList<>();

        for (Map.Entry<Integer, Integer> entry : citationMap.entrySet()) {

            // Retrieve the original chunk metadata using its original source number
            SourceReferenceMetadata chunkMetadata = sourcesMetadata.get(entry.getKey() - 1);

            // Preserve the original metadata while assigning the new citation number
            filteredSources.add(new SourceReferenceMetadata(
                entry.getValue(),
                chunkMetadata.documentId(),
                chunkMetadata.fileName(),
                chunkMetadata.chunkIndex(),
                chunkMetadata.pageNumbers()
            ));
        }

        // Save the user message and final AI response in conversation history
        saveConversationTurn(
            sessionId, 
            message, 
            updatedAnswer.toString(), 
            filteredSources
        );

        // Return the renumbered answer together with metadata for only the cited sources
        return new ChatRagResponse(
            sessionId, 
            updatedAnswer.toString(), 
            filteredSources
        );
    }

    private void saveConversationTurn(
        String sessionId,
        String message,
        String answer,
        List<SourceReferenceMetadata> sources
    ) {
        // Store the original user message
        sessionService.appendMessage(sessionId, new UserMessage(message));

        // Store the assistant response and its associated sources
        SessionEvent assistantEvent = SessionEvent.builder()
            .sessionId(sessionId)
            .message(new AssistantMessage(answer))
            .metadata("sources", sources)
            .build();

        sessionService.appendEvent(assistantEvent);
    }

    private String loadSystemPrompt(Resource resource) {
        try (InputStream inputStream = resource.getInputStream()) {
            return StreamUtils.copyToString(inputStream, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Could not load the system prompt");
        }
    }

}