package com.aymanfouda.askyourdocuments.service;

import java.util.UUID;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.aymanfouda.askyourdocuments.entity.Document;
import com.aymanfouda.askyourdocuments.entity.DocumentStatus;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class DocumentIngestionJobService {

    private DocumentService documentService;
    private DocumentIngestionService documentIngestionService;

    public DocumentIngestionJobService(
        DocumentService documentService, 
        DocumentIngestionService documentIngestionService
    ) {
        this.documentService = documentService;
        this.documentIngestionService = documentIngestionService;
    }

    @Async("documentIngestionExecutor")
    public void ingestDocument(UUID documentId) {

        try {
            // Retrieve the document
            Document document = documentService.getDocumentById(documentId);

            // Perform document ingestion
            documentIngestionService.ingestDocument(document);

            // Mark the document as ready
            documentService.updateDocumentStatus(
                documentId,
                DocumentStatus.READY
            );

        } catch(Exception e) {
            log.error("Document ingestion failed: {}", documentId, e);

            // Remove any partially ingested chunks
            documentIngestionService.deleteIngestedDocument(documentId);

            // Mark the document as failed
            documentService.updateDocumentStatus(
                documentId,
                DocumentStatus.FAILED
            );
        }
    }
}