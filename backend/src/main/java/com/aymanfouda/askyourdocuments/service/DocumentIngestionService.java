package com.aymanfouda.askyourdocuments.service;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.Filter;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import com.aymanfouda.askyourdocuments.entity.Document;
import com.aymanfouda.askyourdocuments.ingestion.RawTextDoclingDocumentParser;

import ai.docling.serve.api.DoclingServeApi;
import ai.docling.serve.api.chunk.request.options.HybridChunkerOptions;
import ai.docling.serve.api.convert.request.options.ConvertDocumentOptions;
import io.arconia.ai.document.docling.DoclingDocumentReader;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class DocumentIngestionService {

    private final VectorStore vectorStore;
    private final DoclingServeApi doclingServeApi;

    public void ingestDocument(Document savedDocument) {
        
        // Retireve and Validate the uploaded file
        Resource resource = new FileSystemResource(savedDocument.getFilePath());

        if(!resource.exists() || !resource.isReadable()) {
            throw new IllegalStateException("Unable to read the uploaded document");
        }

        // Extract and filter document chunks
        long doclingStart = System.nanoTime();

        List<org.springframework.ai.document.Document> chunks = 
            DoclingDocumentReader.builder()
                .doclingServeApi(doclingServeApi)
                .files(resource)
                .chunkerOptions(
                    HybridChunkerOptions.builder()
                        .maxTokens(512)
                        .tokenizer("Qwen/Qwen3-Embedding-0.6B")
                        .mergePeers(true)
                        .includeRawText(true)
                        .useMarkdownTables(true)
                        .build()
                )
                .convertOptions(
                    ConvertDocumentOptions.builder()
                        .doOcr(false)
                        .build()
                )
                .documentParser(new RawTextDoclingDocumentParser())
                .build()
                .get()
                .stream()
                .filter(
                    chunk -> chunk.getText() != null 
                    && !chunk.getText().isBlank()
                )
                .toList();

        long doclingTime = TimeUnit.NANOSECONDS.toMillis(
            System.nanoTime() - doclingStart
        );

        log.info(
            "Docling processing completed in {} ms. Generated {} chunks.",
            doclingTime,
            chunks.size()
        );

        if(chunks.isEmpty()) {
            throw new IllegalStateException("No readable text was found in the document");
        }

        // Attach document metadata to each chunk
        for(int i=0; i<chunks.size(); i++) {
            chunks.get(i).getMetadata()
                .put("chunk_index", i);

            chunks.get(i).getMetadata()
                .put("document_id", savedDocument.getId().toString());

            chunks.get(i).getMetadata()
                .put("file_name", savedDocument.getFileName());

            if(savedDocument.getContentType() != null) {
                chunks.get(i).getMetadata()
                    .put("content_type", savedDocument.getContentType());
            }
        }

        // Store chunks in the vector database
        long vectorStart = System.nanoTime();

        vectorStore.add(chunks);

        long vectorTime = TimeUnit.NANOSECONDS.toMillis(
            System.nanoTime() - vectorStart
        );

        log.info(
            "Embedding generation and vector storage completed in {} ms.",
            vectorTime
        );
    }

    public void deleteIngestedDocument(UUID id) {
        Filter.Expression filter = new FilterExpressionBuilder()
            .eq("document_id", id.toString())
            .build();
        
        vectorStore.delete(filter);
    }
}