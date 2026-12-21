package com.aymanfouda.askyourdocuments.service;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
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
import com.aymanfouda.askyourdocuments.entity.DocumentStatus;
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
            .orElseThrow(() -> new RuntimeException("Could not find document with id: " + id));
    }

    public void updateDocumentStatus(UUID documentId, DocumentStatus status) {
        Document document = getDocumentById(documentId);
        document.setStatus(status);
        documentRepository.save(document);
    }

    @Transactional
    public Document saveDocument(MultipartFile file) throws IOException {

        // Validate the uploaded file
        if( file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Please upload a document");
        }

        // Generate a unique file name
        String originalFileName = file.getOriginalFilename() != null
            ? file.getOriginalFilename()
            : "document";

        String extension = originalFileName.substring(originalFileName.lastIndexOf("."));
        String storedFileName = UUID.randomUUID() + extension;

        // Save the file to disk
        Path uploadPath = Paths.get(uploadDir);
        Files.createDirectories(uploadPath);

        Path filePath = uploadPath.resolve(storedFileName);
        try (InputStream inputStream = file.getInputStream()) {
            Files.copy(inputStream, filePath);
        }

        // Save document in database
        Document document = new Document(
            originalFileName,
            filePath.toString(),
            file.getContentType()
        );

        return documentRepository.save(document);
    }

    @Transactional
    public void deleteDocumentById(UUID id) {

        // Retrieve document from database
        Document document = documentRepository
            .findById(id)
            .orElseThrow(() -> new RuntimeException("Could not find document with id: " + id));
        
        // Delete all ingested chunks from PgVector
        documentIngestionService.deleteIngestedDocument(document.getId());

        // Delete the original uploaded file
        Path path = Path
            .of(document.getFilePath().replace("\\", "/"))
            .toAbsolutePath()
            .normalize();

        try {
            Files.deleteIfExists(path);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to delete uploaded file: " + path, e);
        }

        // Delete the document metadata record
        documentRepository.delete(document);
    }
}