package com.aymanfouda.askyourdocuments.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.document.Document;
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
        
        //TODO: adjust topk and similarityThreshold to get better responses
        SearchRequest searchRequest = SearchRequest.builder()
            .query(message)
            .topK(3)
            .similarityThreshold(0.5)
            .build();

        List<org.springframework.ai.document.Document> retrievedDocuments = vectorStore.similaritySearch(searchRequest);

        String context = buildContext(retrievedDocuments);
        List<SourceReferenceMetadata> sourcesMetadata = buildSourcesMetadata(retrievedDocuments);

        String userPrompt = """
            Question:
            %s


            Retrieved document excerpts:
            %s
            """.formatted(message, context);

        Prompt prompt = new Prompt(List.of(
            new SystemMessage(systemPrompt),
            new UserMessage(userPrompt)
        ));

        String answer = chatClient
            .prompt(prompt)
            .call()
            .content();

        return new ChatRagResponse(answer, sourcesMetadata);
    }

    private String buildContext(List<org.springframework.ai.document.Document> retrievedDocuments) {
        StringBuilder context = new StringBuilder();

        for( int i=0; i<retrievedDocuments.size(); i++ ) {
            org.springframework.ai.document.Document document = retrievedDocuments.get(i);

            int sourceNumber = i+1;
            
            String fileName = document.getMetadata()
                .getOrDefault("file_name", "Uploaded document")
                .toString();

            String text = document.getText();

            context.append("===== RETRIEVED SOURCE ")
                .append(sourceNumber)
                .append(" =====\n\n")
                .append("sourceNumber: ")
                .append(sourceNumber)
                .append("\n")
                .append("fileName: ")
                .append(fileName)
                .append("\n\n")
                .append("BEGIN SOURCE CONTENT\n\n")
                .append(text)
                .append("\n\n")
                .append("END SOURCE CONTENT\n\n");
        }

        context.append("===== END RETRIEVED SOURCE 1 =====");

        return context.toString();
    }

    private List<SourceReferenceMetadata> buildSourcesMetadata(List<Document> retrievedDocuments) {
        List<SourceReferenceMetadata> sourcesMetadata = new ArrayList<>();

        for(int i=0; i<retrievedDocuments.size(); i++) {
            org.springframework.ai.document.Document document = retrievedDocuments.get(i);

            int sourceNumber = i+1;

            String fileName = document.getMetadata()
                .getOrDefault("file_name", "Uploaded document")
                .toString();

            Integer chunkIndex = (Integer) document.getMetadata().get("chunk_index");

            sourcesMetadata.add(new SourceReferenceMetadata(
                sourceNumber,
                fileName,
                chunkIndex
            ));
        }

        return sourcesMetadata;
    }

    private String loadSystemPrompt(Resource resource) {
        try {
            InputStream inputStream = resource.getInputStream();
            return StreamUtils.copyToString(inputStream, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Could not load the system prmpt");
        }
    }

    /*
    List<SourceReference> sources = new ArrayList<>();
    
    String snippet = text.length() > 500 
        ? text.substring(0, 500) + "..." 
        : text;

    sources.add(new SourceReference(
        sourceNumber,
        fileName,
        chunkIndex,
        snippet
    ));
    */

    /*
    AI TIME LOGS:

    Long startTime = System.currentTimeMillis();

    Long retrievalTime = System.currentTimeMillis() - startTime;

    long generationStartTime = System.currentTimeMillis();

    long generationTime = System.currentTimeMillis() - generationStartTime;

    System.out.println("Retrieval time: " + retrievalTime + " ms");
    System.out.println("Generation time: " + generationTime + " ms");

    */

}