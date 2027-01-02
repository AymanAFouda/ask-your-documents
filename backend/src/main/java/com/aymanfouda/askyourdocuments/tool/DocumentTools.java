package com.aymanfouda.askyourdocuments.tool;

import java.util.List;

import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import com.aymanfouda.askyourdocuments.dto.DocumentSummary;
import com.aymanfouda.askyourdocuments.dto.RetrievedSource;
import com.aymanfouda.askyourdocuments.service.DocumentService;
import com.aymanfouda.askyourdocuments.service.rag.RagRequestContext;
import com.aymanfouda.askyourdocuments.service.rag.VectorSearchService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class DocumentTools {

    private final DocumentService documentService;
    private final VectorSearchService vectorSearchService;

    @Tool(description = """
        List all documents uploaded by the user.
        Returns document IDs, filenames, processing statuses, and upload dates.
        Use this when the user asks about their uploaded documents
        or when you need to identify a document before searching it.
        """)
    public List<DocumentSummary> listUploadedDocuments() {
        log.info("Tool called: listUploadedDocuments");

        return documentService.findAllSummaries();
    }

    @Tool(description = """
        Search uploaded documents for passages relevant to a question.
        Use this for questions requiring information from document contents.
        Provide a document ID to search within a specific document.
        Leave documentId empty to search across all uploaded documents.
        The query must be standalone and understandable without conversation history.
        """)
    public List<String> searchDocuments(
        @ToolParam(description = "Standalone search query")
        String query,

        @ToolParam(
            description = "Document ID to restrict the search to a specific document." + 
                " Omit this parameter to search all uploaded documents.",
            required = false
        )
        String documentId,

        ToolContext toolContext
    ) {
        log.info(
            "Tool called: searchDocuments, documentId={}",
            documentId
        );

        try {
            RagRequestContext requestContext = getRequestContext(toolContext);

            List<org.springframework.ai.document.Document> chunks =
                vectorSearchService.search(query, documentId);

            return chunks.stream()
                .map(requestContext::register)
                .map(DocumentTools::formatSource)
                .toList();

        } catch(RuntimeException e) {
            log.error(
                "searchDocuments failed. documentId={}",
                documentId,
                e
            );

            throw e;
        }
    }

    @Tool(description = """
        Retrieve the chunks immediately before and after a previously retrieved
        chunk from the same document. Use this when additional context is needed
        because a passage, paragraph, or table appears incomplete.
        """)
    public List<String> getSurroundingChunks(
        @ToolParam(description = "Document ID of the retrieved chunk")
        String documentId,

        @ToolParam(description = "Chunk index of the retrieved chunk")
        Integer chunkIndex,

        ToolContext toolContext
    ) {
        log.info(
            "Tool called: getSurroundingChunks, documentId={}, chunkIndex={}",
            documentId,
            chunkIndex
        );

        RagRequestContext requestContext = getRequestContext(toolContext);

        if (chunkIndex == null) {
            throw new IllegalArgumentException("Chunk index cannot be null.");
        }

        List<org.springframework.ai.document.Document> chunks =
            vectorSearchService.findSurroundingChunks(documentId, chunkIndex);
        
        return chunks.stream()
            .map(requestContext::register)
            .map(DocumentTools::formatSource)
            .toList();
    }

    private static RagRequestContext getRequestContext(ToolContext toolContext) {
        Object context = toolContext.getContext().get(RagRequestContext.CONTEXT_KEY);

        if(context instanceof RagRequestContext requestContext) {
            return requestContext;
        }

        throw new IllegalStateException(
            "RAG request context was not provided to the tools."
        );
    }

    private static String formatSource(RetrievedSource source) {
        var metadata = source.metadata();

        List<Integer> pageNumbers = metadata.pageNumbers() == null
            ? List.of()
            : metadata.pageNumbers();

        String pages = pageNumbers.isEmpty()
            ? "Not available"
            : pageNumbers.toString();

        return """
            [§%d]
            Document ID: %s
            Filename: %s
            Chunk index: %d
            Pages: %s

            Content:
            %s
            """.formatted(
                metadata.sourceNumber(),
                metadata.documentId(),
                metadata.fileName(),
                metadata.chunkIndex(),
                pages,
                source.content()
            );
    }
}