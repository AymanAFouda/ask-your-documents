package com.aymanfouda.askyourdocuments.dto;

import java.util.List;

public record SourceReferenceMetadata(
    Integer sourceNumber,
    String documentId,
    String fileName,
    Integer chunkIndex,
    List<Integer> pageNumbers
) {}
