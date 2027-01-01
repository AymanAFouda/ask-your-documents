package com.aymanfouda.askyourdocuments.service;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.aymanfouda.askyourdocuments.dto.DocumentSummary;
import com.aymanfouda.askyourdocuments.entity.Document;
import com.aymanfouda.askyourdocuments.entity.DocumentStatus;
import com.aymanfouda.askyourdocuments.repository.DocumentRepository;
import com.aymanfouda.askyourdocuments.service.ingestion.DocumentIngestionService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DocumentService {

    @Value("${upload.dir}")
    private String uploadDir;

    private final DocumentRepository documentRepository;
    private final DocumentIngestionService documentIngestionService;

    private static final Set<String> SUPPORTED_EXTENSIONS = Set.of(
        "pdf", "docx", "txt", "md", "html", "htm", "pptx", "odt", "rtf", "epub"
    );


    public List<Document> getAllDocuments() {
        return documentRepository.findAllByOrderByUploadedAtAsc();
    }
    
    public List<DocumentSummary> findAllSummaries() {
        return getAllDocuments().stream().map(DocumentSummary::from).toList();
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

        validateFileType(file);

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

        // Prevent deletion if document is being processed
        if (document.getStatus() == DocumentStatus.PROCESSING) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Cannot delete a document while it is being processed."
            );
        }
        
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

        // Delete the document record
        documentRepository.delete(document);
    }

    private void validateFileType(MultipartFile file) {
        String originalFileName = file.getOriginalFilename();
        String extension = StringUtils.getFilenameExtension(originalFileName);

        if (extension == null ||
            !SUPPORTED_EXTENSIONS.contains(extension.toLowerCase(Locale.ROOT))) {

            throw new ResponseStatusException(
                HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                "Unsupported file type."
            );
        }
    }
}