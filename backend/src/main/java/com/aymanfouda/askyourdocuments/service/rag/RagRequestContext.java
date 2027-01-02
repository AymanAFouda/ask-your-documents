package com.aymanfouda.askyourdocuments.service.rag;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.aymanfouda.askyourdocuments.dto.RetrievedSource;
import com.aymanfouda.askyourdocuments.dto.SourceReferenceMetadata;

public class RagRequestContext {

    public static final String CONTEXT_KEY = "ragRequestContext";

    private final Map<ChunkKey, RetrievedSource> sourcesByChunk =
        new LinkedHashMap<>();

    private final Map<Integer, RetrievedSource> sourcesByNumber  =
        new LinkedHashMap<>();


    public synchronized RetrievedSource register(
        org.springframework.ai.document.Document chunk
    ) {

        Map<String, Object> metadata = chunk.getMetadata();

        String documentId = metadata.get("document_id").toString();
        String fileName = metadata.get("file_name").toString();
        int chunkIndex = (Integer) metadata.get("chunk_index");

        ChunkKey key = new ChunkKey(documentId, chunkIndex);

        // Reuse the existing source number if this chunk was already retrieved
        RetrievedSource existingSource = sourcesByChunk.get(key);

        if (existingSource != null) {
            return existingSource;
        }

        int sourceNumber = sourcesByNumber.size() + 1;

        // Read page numbers from chunk metadata and handle no page numbers
        List<Integer> pageNumbers;

        if (!( metadata.get("page_numbers") instanceof List<?> pages)) {
            pageNumbers = List.of();
        } else {
            pageNumbers = pages.stream()
                .filter(Number.class::isInstance)
                .map(Number.class::cast)
                .map(Number::intValue)
                .toList();
        }

        String content = chunk.getText();

        Object rawTextValue = metadata.get("raw_text");

        String rawText = rawTextValue instanceof String value && !value.isBlank()
            ? value
            : content;

        SourceReferenceMetadata sourceMetadata =
            new SourceReferenceMetadata(
                sourceNumber,
                documentId,
                fileName,
                chunkIndex,
                pageNumbers
            );

        RetrievedSource source = new RetrievedSource(
            sourceMetadata,
            content,
            rawText
        );

        sourcesByChunk.put(key, source);
        sourcesByNumber.put(sourceNumber, source);

        return source;
    }

    public synchronized RetrievedSource getBySourceNumber(int sourceNumber) {
        return sourcesByNumber.get(sourceNumber);
    }

    private record ChunkKey(
        String documentId,
        int chunkIndex
    ) {}
}