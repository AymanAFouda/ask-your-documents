package com.aymanfouda.askyourdocuments.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.aymanfouda.askyourdocuments.dto.ChatRagResponse;
import com.aymanfouda.askyourdocuments.dto.ChatRequest;
import com.aymanfouda.askyourdocuments.service.RagService;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class AiChatController {

    private final RagService ragService;

    //TODO: include document ids with request to allow the user to choose which docuements to use as sources
    @PostMapping
    public ChatRagResponse getChatResponse(@RequestBody ChatRequest request) {
        return ragService.getChatResponse(
                request.conversationId(),
                request.message()
        );
    }
}