package com.aymanfouda.askyourdocuments.dto;

import java.util.List;

public record ChatRagResponse(
    String answer,
    List<SourceReferenceMetadata> sources
) {}
