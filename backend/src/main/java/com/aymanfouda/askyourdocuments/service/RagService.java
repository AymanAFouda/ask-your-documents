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
import org.springframework.ai.session.compaction.CompactionStrategy;
import org.springframework.ai.session.compaction.CompactionTrigger;
import org.springframework.ai.session.compaction.TokenCountTrigger;
import org.springframework.ai.session.compaction.WindowCompactionStrategy;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.StreamUtils;

import com.aymanfouda.askyourdocuments.dto.ChatRagResponse;
import com.aymanfouda.askyourdocuments.dto.SourceReference;
import com.aymanfouda.askyourdocuments.dto.SourceReferenceMetadata;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class RagService {

    private final ChatClient chatClient;
    private final VectorStore vectorStore;
    private final SessionService sessionService;
    private final QueryTransformer queryTransformer;

    private final CompactionTrigger historyCompactionTrigger;
    private final CompactionStrategy histoCompactionStrategy;

    private final String systemPrompt;

    private static final Pattern CITATION_PATTERN =
        Pattern.compile("\\[(§\\d+(?:\\s*,\\s*§\\d+)*)\\]");

    public RagService(
        OllamaChatModel chatModel,
        VectorStore vectorStore,
        SessionService sessionService,
        QueryTransformer queryTransformer,
        @Value("${rag-system-prompt.path}") Resource systemPromptSource,
        @Value("${rag.history.compaction-threshold}") int compactionThreshold,
        @Value("${rag.history.token-budget}") int historyTokenBudget
    ) {
        this.chatClient = ChatClient.create(chatModel);
        this.vectorStore = vectorStore;
        this.sessionService = sessionService;
        this.queryTransformer = queryTransformer;

        this.systemPrompt = loadSystemPrompt(systemPromptSource);

        this.historyCompactionTrigger = TokenCountTrigger.builder()
            .threshold(compactionThreshold)
            .build();

        this.histoCompactionStrategy = WindowCompactionStrategy.builder()
            .tokenBudget(historyTokenBudget)
            .build();
    }

    public ChatRagResponse getChatResponse(String conversationId, String message) {

        // Find the existing conversation or create a new one
        Session session;
        
        if(conversationId == null || conversationId.isBlank()) {

            // Use the initial message as the conversation title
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

        // Compact the conversation history if it exceeds the token threshold
        sessionService.compact(
            sessionId,
            historyCompactionTrigger,
            histoCompactionStrategy
        );

        // Load the conversation history to provide context for follow-up questions and answer generation
        List<Message> history = sessionService.getActiveMessages(sessionId);
        
        // Convert follow-up questions into standalone queries before document retrieval
        String retrievalQuery = message;
        
        if (!history.isEmpty()) {
            Query query = Query.builder()
                    .text(message)
                    .history(history)
                    .build();

            retrievalQuery = queryTransformer.transform(query).text();
        }

        // Add Qwen3's retrieval-specific instruction to guide query embedding
        String instruction = "Given a user question, retrieve relevant passages from the" + 
            "provided documents that directly answer the question";
        String formattedQuery = "Instruct: " + instruction + "\nQuery: " + retrievalQuery;
        
        // Retrieve the most relevant document chunks using vector similarity search
        SearchRequest searchRequest = SearchRequest.builder()
            .query(formattedQuery)
            .topK(8)
            .similarityThreshold(0.4)
            .build();

        List<org.springframework.ai.document.Document> retrievedChunks = vectorStore
            .similaritySearch(searchRequest);

        // Skip LLM generation when no chunks satisfy the retrieval criteria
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

        // Build the LLM context and collect metadata for the retrieved chunks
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

            // Include the source content and its identifier in the context provided to the LLM
            context.append("""
                ===== SOURCE %d =====

                sourceNumber: %d
                fileName: %s

                BEGIN SOURCE CONTENT

                %s

                END SOURCE CONTENT

                """.formatted(sourceNumber, sourceNumber, fileName, text));

            // Keep the original source metadata for citation mapping after answer generation
            sourcesMetadata.add(new SourceReferenceMetadata(
                sourceNumber,
                documentId,
                fileName,
                chunkIndex,
                pageNumbers
            ));
        }

        // Combine the original user question with the retrieved excerpts
        String userPrompt = """
            Question:
            %s


            Retrieved document excerpts:
            %s
            """.formatted(message, context);

        // Build the prompt with the system instructions, conversation history, and current request
        List<Message> promptMessages = new ArrayList<>();

        promptMessages.add(new SystemMessage(systemPrompt));
        promptMessages.addAll(history);
        promptMessages.add(new UserMessage(userPrompt));

        Prompt prompt = new Prompt(promptMessages);

        // Generate the response using the retrieved document context
        String answer = chatClient
            .prompt(prompt)
            .call()
            .content();

        // Renumber citations according to the order in which sources first appear in the answer 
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

        // Build the final source list in the order citations appear in the answer
        List<SourceReferenceMetadata> filteredSourcesMetadata = new ArrayList<>();
        List<SourceReference> filteredSourcesWithContent = new ArrayList<>();

        for (Map.Entry<Integer, Integer> entry : citationMap.entrySet()) {

            // Retrieve the original chunk metadata using its original source number
            SourceReferenceMetadata chunkMetadata = sourcesMetadata.get(entry.getKey() - 1);

            // Assign the updated citation number while preserving the source metadata
            SourceReferenceMetadata sourceReference = new SourceReferenceMetadata(
                entry.getValue(),
                chunkMetadata.documentId(),
                chunkMetadata.fileName(),
                chunkMetadata.chunkIndex(),
                chunkMetadata.pageNumbers()
            );

            filteredSourcesMetadata.add(sourceReference);

            // Retrieve the original chunk content using its original source number
            Object rawTextValue = retrievedChunks.get(entry.getKey() - 1)
                .getMetadata()
                .get("raw_text");

            String sourceContent;

            if (rawTextValue instanceof String rawText && !rawText.isBlank()) {
                sourceContent = rawText;
            } else {
                // Fallback to the contextualized chunk content
                sourceContent = retrievedChunks.get(entry.getKey() - 1).getText();
            }

            filteredSourcesWithContent.add( new SourceReference(
                sourceReference,
                sourceContent
            ));
        }

        // Persist the user message and the final answer with its corresponding source metadata
        saveConversationTurn(
            sessionId,
            message,
            updatedAnswer.toString(),
            filteredSourcesMetadata
        );

        // Return the final answer and metadata for the sources it references
        return new ChatRagResponse(
            sessionId,
            updatedAnswer.toString(),
            filteredSourcesWithContent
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