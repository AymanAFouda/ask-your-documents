package com.aymanfouda.askyourdocuments.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.aymanfouda.askyourdocuments.dto.ChatRagResponse;
import com.aymanfouda.askyourdocuments.service.RagService;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class AiChatController {

    private final RagService ragService;

    //TODO: include document ids with request to allow the user to choose which docuements to use as sources
    @GetMapping
    public ChatRagResponse getChatResponse(@RequestParam String message) {
        return ragService.getChatResponse(message);
    }
}