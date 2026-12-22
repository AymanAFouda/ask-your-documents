package com.aymanfouda.askyourdocuments.dto;

public record ChatRequest(
    String conversationId,
    String message
) {}