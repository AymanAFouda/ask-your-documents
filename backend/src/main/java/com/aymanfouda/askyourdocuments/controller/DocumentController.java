package com.aymanfouda.askyourdocuments.controller;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import com.aymanfouda.askyourdocuments.entity.Document;
import com.aymanfouda.askyourdocuments.service.DocumentEventService;
import com.aymanfouda.askyourdocuments.service.DocumentService;
import com.aymanfouda.askyourdocuments.service.ingestion.DocumentIngestionJobService;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
public class DocumentController {

    private final DocumentService documentService;
    private final DocumentIngestionJobService documentIngestionJobService;
    private final DocumentEventService documentEventService;

    @GetMapping
    public List<Document> getAllDocuments() {
        return documentService.getAllDocuments();
    }
    
    @GetMapping("/{id}")
    public Document getDocumentById(@PathVariable UUID id) {
        return documentService.getDocumentById(id);
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Document> uploadDocument(@RequestParam("file") MultipartFile file) throws IOException {

        // Save the file and create its database record
        Document document = documentService.saveDocument(file);

        // Schedule backend ingestion
        documentIngestionJobService.ingestDocument(document.getId());

        // Return without waiting for ingestion
        return ResponseEntity.accepted().body(document);
    }

    @DeleteMapping("/{id}")
    public void deleteDocumentById(@PathVariable UUID id) {
        documentService.deleteDocumentById(id);
    }

    @GetMapping(value = "/events", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter subscribeToDocumentEvents() {
        return documentEventService.subscribe();
    }
}