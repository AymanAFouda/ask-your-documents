package com.aymanfouda.askyourdocuments.startup;

import java.util.Map;

import org.springframework.ai.model.ollama.autoconfigure.OllamaChatProperties;
import org.springframework.ai.model.ollama.autoconfigure.OllamaConnectionProperties;
import org.springframework.ai.model.ollama.autoconfigure.OllamaEmbeddingProperties;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class OllamaModelWarmupRunner implements ApplicationRunner {
    
    private final RestClient ollamaClient;
    private final String chatModel;
    private final String embeddingModel;
    private final String chatKeepAlive;
    private final String embeddingKeepAlive;

    public OllamaModelWarmupRunner(
        OllamaConnectionProperties connectionProperties,
        OllamaChatProperties chatProperties,
        OllamaEmbeddingProperties embeddingProperties
    ) {
        ollamaClient = RestClient.create(connectionProperties.getBaseUrl());
        chatModel = chatProperties.getModel();
        embeddingModel = embeddingProperties.getModel();
        chatKeepAlive = chatProperties.getKeepAlive();
        embeddingKeepAlive = embeddingProperties.getKeepAlive();
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        preloadChatModel();
        preloadEmbeddingModel();
    }

    private void preloadEmbeddingModel() {
        try {
            log.info("Preloading Ollama chat model: {}", chatModel);

            ollamaClient.post()
                .uri("/api/generate")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of(
                    "model", chatModel,
                    "keep_alive", chatKeepAlive,
                    "stream", false
                ))
                .retrieve()
                .toBodilessEntity();

            log.info("Successfully preloaded chat model: {}", chatModel);

        } catch(RestClientException e) {
            log.warn("Failed to preload chat model: {}", chatModel, e);
        }
    }

    private void preloadChatModel() {
        try {
            log.info("Preloading Ollama embedding model: {}", embeddingModel);

            ollamaClient.post()
                .uri("/api/embed")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of(
                    "model", embeddingModel,
                    "input", "Model warm-up",
                    "keep_alive", embeddingKeepAlive
                ))
                .retrieve()
                .toBodilessEntity();

            log.info("Successfully preloaded embedding model: {}", embeddingModel);

        } catch(RestClientException e) {
            log.warn("Failed to preload embedding model: {}", embeddingModel, e);
        }
    }
}