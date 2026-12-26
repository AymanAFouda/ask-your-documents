package com.aymanfouda.askyourdocuments.service;

import java.util.UUID;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.aymanfouda.askyourdocuments.entity.Document;
import com.aymanfouda.askyourdocuments.entity.DocumentStatus;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class DocumentIngestionJobService {

    private final DocumentService documentService;
    private final DocumentIngestionService documentIngestionService;
    private final DocumentEventService documentEventService;

    @Async("documentIngestionExecutor")
    public void ingestDocument(UUID documentId) {

        try {
            // Retrieve the document
            Document document = documentService.getDocumentById(documentId);

            // Perform document ingestion
            documentIngestionService.ingestDocument(document);

            // Change document status to READY
            documentService.updateDocumentStatus(documentId, DocumentStatus.READY);

            documentEventService.publishStatusChanged(documentId, DocumentStatus.READY);

        } catch(Exception e) {
            log.error("Document ingestion failed: {}", documentId, e);

            // Remove any partially ingested chunks
            documentIngestionService.deleteIngestedDocument(documentId);

            // Change document status to FAILED
            documentService.updateDocumentStatus(documentId, DocumentStatus.FAILED);

            
            documentEventService.publishStatusChanged(documentId, DocumentStatus.FAILED);
        }
    }
}