package com.aymanfouda.askyourdocuments.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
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
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.ollama.OllamaChatModel;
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
    private final String systemPrompt;
    private static final Pattern CITATION_PATTERN =
        Pattern.compile("\\[(§\\d+(?:\\s*,\\s*§\\d+)*)\\]");

    public RagService(
            OllamaChatModel chatModel, 
            VectorStore vectorStore,
            @Value("classpath:/prompts/rag-system-prompt.txt")
            Resource systemPromptSource) {
        this.chatClient = ChatClient.create(chatModel);
        this.vectorStore = vectorStore;
        this.systemPrompt = loadSystemPrompt(systemPromptSource);
    }

    public ChatRagResponse getChatResponse(String message) {
        
        //Retrieve relevant document chunks
        //TODO: adjust topk and similarityThreshold to get better responses
        SearchRequest searchRequest = SearchRequest.builder()
            .query(message)
            .topK(5)
            .similarityThreshold(0.5)
            .build();

        List<org.springframework.ai.document.Document> retrievedChunks = vectorStore.similaritySearch(searchRequest);

        // Collect metadata for each retrieved chunk
        List<SourceReferenceMetadata> sourcesMetadata = new ArrayList<>();

        for(int i=0; i<retrievedChunks.size(); i++) {
            org.springframework.ai.document.Document chunk  = retrievedChunks.get(i);

            int sourceNumber = i+1;

            String documentId = chunk.getMetadata().get("document_id").toString();

            String fileName = chunk.getMetadata()
                .getOrDefault("file_name", "Uploaded document")
                .toString();

            Integer chunkIndex = (Integer) chunk.getMetadata().get("chunk_index");

            List<Integer> pageNumbers = (List<Integer>) chunk.getMetadata().get("page_numbers");

            sourcesMetadata.add(new SourceReferenceMetadata(
                sourceNumber,
                documentId,
                fileName,
                chunkIndex,
                pageNumbers
            ));
        }

        // Assemble the retrieved chunks into a context for the AI model
        StringBuilder context = new StringBuilder();

        for( int i=0; i<retrievedChunks.size(); i++ ) {
            org.springframework.ai.document.Document chunk = retrievedChunks.get(i);

            int sourceNumber = i+1;
            
            String fileName = chunk.getMetadata()
                .getOrDefault("file_name", "Uploaded document")
                .toString();

            String text = chunk.getText();

            context.append("""
                ===== SOURCE %d =====

                sourceNumber: %d
                fileName: %s

                BEGIN SOURCE CONTENT

                %s

                END SOURCE CONTENT

                """.formatted(sourceNumber, sourceNumber, fileName, text));
        }

        // Construct the user prompt
        String userPrompt = """
            Question:
            %s


            Retrieved document excerpts:
            %s
            """.formatted(message, context);

        // Combine system instructions and user prompt
        Prompt prompt = new Prompt(List.of(
            new SystemMessage(systemPrompt),
            new UserMessage(userPrompt)
        ));

        // Generate the answer
        String answer = chatClient
            .prompt(prompt)
            .call()
            .content();

        // Handle an empty answer
        if (answer == null || answer.isBlank()) {
            return new ChatRagResponse("", List.of());
        }

        // Map original source numbers to new citation numbers based on their first appearance 
        Map<Integer, Integer> citationMap = new LinkedHashMap<>();
        
        // 1. Identify all valid source citations used in the generated answer
        Matcher matcher = CITATION_PATTERN.matcher(answer);

        while (matcher.find()) {

            // Extract individual citation numbers
            String[] numbers = matcher.group(1).split(",");

            for (String number : numbers) {

                Integer original = Integer.parseInt(number.trim().substring(1));

                // Keep only citation numbers that correspond to retrieved chunks
                if (original != null &&
                    original >= 1 &&
                    original <= retrievedChunks.size()) {

                    // Assign a sequential citation number the first time a source appears
                    citationMap.putIfAbsent(
                        original,
                        citationMap.size() + 1
                    );
                }
            }
        }

        // 2. Replace the original citation numbers with their new sequential numbers
        Matcher replaceMatcher = CITATION_PATTERN.matcher(answer);

        StringBuffer updatedAnswer = new StringBuffer();

        while (replaceMatcher.find()) {

            String[] numbers = replaceMatcher.group(1).split(",");

            // Collect the new citation numbers while preserving their order and removing duplicates
            Set<Integer> newNumbers = new LinkedHashSet<>();

            for (String number : numbers) {

                Integer original = Integer.parseInt(number.trim().substring(1));

                if (original != null) {
                    Integer newNumber = citationMap.get(original);

                    if (newNumber != null) {
                        newNumbers.add(newNumber);
                    }
                }
            }

            // Reconstruct the citation using the new source numbers
            String replacement = newNumbers.isEmpty()
                ? ""
                : newNumbers.stream()
                    .map(n -> "§" + n)
                    .collect(Collectors.joining(", ", "[", "]"));

            replaceMatcher.appendReplacement(
                updatedAnswer,
                Matcher.quoteReplacement(replacement)
            );
        }

        replaceMatcher.appendTail(updatedAnswer);

        // 3. Build a filtered source list containing only the chunks cited by the AI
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

        // Return the renumbered answer together with metadata for only the cited sources
        return new ChatRagResponse(updatedAnswer.toString(), filteredSources);
    }

    private String loadSystemPrompt(Resource resource) {
        try {
            InputStream inputStream = resource.getInputStream();
            return StreamUtils.copyToString(inputStream, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Could not load the system prmpt");
        }
    }
}