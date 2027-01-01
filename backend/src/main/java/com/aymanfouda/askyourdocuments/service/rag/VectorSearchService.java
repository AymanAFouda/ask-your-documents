package com.aymanfouda.askyourdocuments.service.rag;

import lombok.RequiredArgsConstructor;

import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.Filter;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.aymanfouda.askyourdocuments.repository.VectorStoreChunkRepository;

@Service
@RequiredArgsConstructor
public class VectorSearchService {

    private final VectorStore vectorStore;
    private final VectorStoreChunkRepository vectorStoreChunkRepository;

    private static final int TOP_K = 8;
    private static final double SIMILARITY_THRESHOLD = 0.4;
    
    private static final String RETRIEVAL_INSTRUCTION = 
        "Given a user question, retrieve relevant passages from the " +
        "provided documents that directly answer the question.";


    public List<org.springframework.ai.document.Document> search(String query, String documentId) {
        String formattedQuery = "Instruct: " + RETRIEVAL_INSTRUCTION
            + "\nQuery: " + query;
        
        SearchRequest.Builder searchRequest = SearchRequest.builder()
            .query(formattedQuery)
            .topK(TOP_K)
            .similarityThreshold(SIMILARITY_THRESHOLD);
        
        // Restrict retrieval to a specific document when requested
        if (documentId != null && !documentId.isBlank()) {
            Filter.Expression filter = new FilterExpressionBuilder()
                .eq("document_id", documentId)
                .build();

            searchRequest.filterExpression(filter);
        }
        
        return vectorStore.similaritySearch(searchRequest.build());
    }

    public List<org.springframework.ai.document.Document> findSurroundingChunks(
        String documentId,
        int chunkIndex
    ) {
        UUID id = UUID.fromString(documentId);

        return vectorStoreChunkRepository.findAdjacentChunks(id, chunkIndex);
    }
}
