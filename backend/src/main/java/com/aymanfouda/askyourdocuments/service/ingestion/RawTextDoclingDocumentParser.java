package com.aymanfouda.askyourdocuments.service.ingestion;

import java.util.List;
import java.util.Map;

import org.springframework.ai.document.Document;

import ai.docling.serve.api.chunk.response.Chunk;
import io.arconia.ai.document.docling.DefaultDoclingDocumentParser;
import io.arconia.ai.document.docling.DoclingDocumentParser;

public final class RawTextDoclingDocumentParser implements DoclingDocumentParser{

    private final DefaultDoclingDocumentParser defaultParser = 
        new DefaultDoclingDocumentParser();

    @Override
    public List<Document> parse(
        List<Chunk> chunks,
        Map<String, Object> commonMetadata
    ) {
        // Build the documents using Arconia's default metadata mapping
        List<Document> documents = defaultParser.parse(chunks, commonMetadata);

        // Preserve each chunk's raw text in its Spring AI Document metadata
        for (int i = 0; i < chunks.size(); i++) {
            String rawText = chunks.get(i).getRawText();

            if (rawText != null && !rawText.isBlank()) {
                documents.get(i).getMetadata().put("raw_text", rawText);
            }
        }

        return documents;
    }
}