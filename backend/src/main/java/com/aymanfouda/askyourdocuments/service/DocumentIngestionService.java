package com.aymanfouda.askyourdocuments.service;

import java.util.List;
import java.util.Locale;

import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import com.aymanfouda.askyourdocuments.entity.Document;

@Component 
public class DocumentIngestionService {

    private final VectorStore vectorStore;

    private final TokenTextSplitter textSplitter = 
        TokenTextSplitter.builder()
            .withChunkSize(800)
            .withChunkOverlap(100)
            .build();

    public DocumentIngestionService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    public void ingestDocument(Document savedDocument) {
        
        String extension = StringUtils.getFilenameExtension(savedDocument.getFileName());

        if (extension == null) {
            throw new IllegalArgumentException("Unable to determine document format");
        }

        extension = extension.toLowerCase(Locale.ROOT);

        Resource resource = new FileSystemResource(savedDocument.getFilePath());

        if(!resource.exists() || !resource.isReadable()) {
            throw new IllegalStateException("Unable to read the uploaded document");
        }

        TikaDocumentReader reader = new TikaDocumentReader(resource);

        List<org.springframework.ai.document.Document> extractedDocuments = reader.read();

        List<org.springframework.ai.document.Document> documents = extractedDocuments
            .stream()
            .filter(document -> document.getText() != null && !document.getText().isBlank())
            .toList();

        if(documents.isEmpty()) {
            throw new IllegalStateException("No readable text was found in the document");
        }

        for(org.springframework.ai.document.Document document: documents) {
            document.getMetadata()
                .put("document_id", savedDocument.getId());

            document.getMetadata()
                .put("file_name", savedDocument.getFileName());

            if(savedDocument.getContentType() != null) {
                document.getMetadata()
                    .put("content_type", savedDocument.getContentType());
            }
        }

        List<org.springframework.ai.document.Document> chunks = textSplitter.apply(documents);
        
        if(chunks.isEmpty()) {
            throw new IllegalStateException("No chunks were generated from the document.");
        }

        for(int i=0; i<chunks.size(); i++) {
            chunks.get(i).getMetadata()
                .put("chunk_index", i);
        }

        vectorStore.add(chunks);
    }


    //TODO: deleteDocumentChunksFromVectorDB
}
