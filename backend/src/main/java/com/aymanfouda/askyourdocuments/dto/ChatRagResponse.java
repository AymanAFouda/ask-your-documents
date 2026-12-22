package com.aymanfouda.askyourdocuments.dto;

import java.util.List;

public record ChatRagResponse(
    String conversationId,
    String answer,
    List<SourceReferenceMetadata> sources
) {}