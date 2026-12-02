package com.aymanfouda.askyourdocuments.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.aymanfouda.askyourdocuments.dto.ChatRagResponse;
import com.aymanfouda.askyourdocuments.service.RagService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
@RequestMapping("/api/chat")
public class AiChatController {

    private RagService ragService;

    public AiChatController(RagService ragService) {
        this.ragService = ragService;
    }

    //TODO: include document id with request to allow the user to choose which docuements to use as sources
    @GetMapping
    public ChatRagResponse getChatResponse(@RequestParam String message) {
        return ragService.getChatResponse(message);
    }
    
}
