package com.aymanfouda.askyourdocuments.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.aymanfouda.askyourdocuments.dto.ChatRagResponse;
import com.aymanfouda.askyourdocuments.dto.ChatRequest;
import com.aymanfouda.askyourdocuments.service.ChatService;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService ragService;

    @PostMapping
    public ChatRagResponse getChatResponse(@RequestBody ChatRequest request) {
        return ragService.getChatResponse(
                request.conversationId(),
                request.message()
        );
    }
}