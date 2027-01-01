package com.aymanfouda.askyourdocuments.dto;

public record RetrievedSource(
    SourceReferenceMetadata metadata,
    String content,
    String rawText
) {}