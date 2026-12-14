package com.aymanfouda.askyourdocuments.controller;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.aymanfouda.askyourdocuments.entity.Document;
import com.aymanfouda.askyourdocuments.service.DocumentService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;


@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    @GetMapping
    public List<Document> getAllDocuments(@RequestParam String param) {
        return documentService.getAllDocuments();
    }
    
    @GetMapping("/{id}")
    public Document getDocumentById(@PathVariable UUID id) {
        return documentService.getDocumentById(id);
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Document uploadDocument(@RequestParam("file") MultipartFile file) throws IOException { 
        return documentService.saveDocument(file);
    }

    @DeleteMapping
    public void deleteDocumentById(@PathVariable UUID id) {
        documentService.deleteDocumentById(id);
    }
}
