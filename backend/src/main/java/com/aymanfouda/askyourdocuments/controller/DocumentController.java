package com.aymanfouda.askyourdocuments.controller;

import java.io.IOException;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.aymanfouda.askyourdocuments.service.DocumentService;
import org.springframework.web.bind.annotation.PostMapping;


@RestController
@RequestMapping("/api/document")
public class DocumentController {

    private DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public void uploadDocument(@RequestParam("file") MultipartFile file) throws IOException { 
        documentService.uploadDocument(file);
    }
}
