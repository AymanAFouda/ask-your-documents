package com.aymanfouda.askyourdocuments.dto;

public record SourceReferenceMetadata(
    Integer sourceNumber,
    String fileName,
    Integer chunkIndex
) {}
