package com.aymanfouda.askyourdocuments.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.aymanfouda.askyourdocuments.entity.Document;
import com.aymanfouda.askyourdocuments.repository.DocumentRepository;

@Service 
public class DocumentService {

    @Value("${upload.dir}")
    private String uploadDir;

    private DocumentRepository documentRepository;
    private DocumentIngestionService documentIngestionService;

    public DocumentService(
        DocumentIngestionService documentIngestionService, 
        DocumentRepository documentRepository
    ) {
        this.documentIngestionService = documentIngestionService;
        this.documentRepository = documentRepository;
    }

    public List<Document> getAllDocuments() {
        return documentRepository.findAll();
    }

    public Document getDocumentById(UUID id) {
        return documentRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Could not find content with id: " + id));
    }

    @Transactional
    public Document saveDocument(MultipartFile file) throws IOException {

        // Validate the uploaded file
        if( file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Please upload a document");
        }

        // Generate a unique file name
        String originalFileName = file.getOriginalFilename() != null ? file.getOriginalFilename() : "document";
        String extension = originalFileName.substring(originalFileName.lastIndexOf("."));
        String storedFileName = UUID.randomUUID() + extension;

        // Save the file to disk
        Path uploadPath = Paths.get(uploadDir);
        if(!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        Path filePath = uploadPath.resolve(storedFileName);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        // Save document in database
        String contentType = file.getContentType();
        String savedFilePath = filePath.toString();
        Document document = new Document(originalFileName, savedFilePath, contentType);

        Document savedDocument = documentRepository.save(document);

        // Send document for ingestion
        documentIngestionService.ingestDocument(savedDocument);
        return savedDocument;
    }

    //TODO: Add a Method That Handles Deleting a Document
}