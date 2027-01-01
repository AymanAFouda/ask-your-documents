package com.aymanfouda.askyourdocuments.service.ingestion;

import java.util.UUID;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.aymanfouda.askyourdocuments.entity.Document;
import com.aymanfouda.askyourdocuments.entity.DocumentStatus;
import com.aymanfouda.askyourdocuments.service.DocumentEventService;
import com.aymanfouda.askyourdocuments.service.DocumentService;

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
            Document document = documentService.getDocumentById(documentId);

            documentIngestionService.ingestDocument(document);

            documentService.updateDocumentStatus(documentId, DocumentStatus.READY);

            // Notify connected clients that document processing completed successfully
            documentEventService.publishStatusChanged(documentId, DocumentStatus.READY);

        } catch(Exception e) {
            log.error("Document ingestion failed: {}", documentId, e);

            documentIngestionService.deleteIngestedDocument(documentId);

            documentService.updateDocumentStatus(documentId, DocumentStatus.FAILED);

            // Notify connected clients that document processing failed
            documentEventService.publishStatusChanged(documentId, DocumentStatus.FAILED);
        }
    }
}