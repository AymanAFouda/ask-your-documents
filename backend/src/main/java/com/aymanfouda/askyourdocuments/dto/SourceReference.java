package com.aymanfouda.askyourdocuments.dto;

public record SourceReference(
    SourceReferenceMetadata metadata,
    String text
) {}
