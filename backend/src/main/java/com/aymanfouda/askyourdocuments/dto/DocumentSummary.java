package com.aymanfouda.askyourdocuments.dto;

import java.time.LocalDateTime;

import com.aymanfouda.askyourdocuments.entity.Document;

public record DocumentSummary(
    String documentId,
    String fileName,
    String status,
    LocalDateTime uploadedAt
) {
    public static DocumentSummary from(Document doc) {
        return new DocumentSummary(
            doc.getId().toString(), 
            doc.getFileName(),
            doc.getStatus().name(), 
            doc.getUploadedAt()
        );
    }
}