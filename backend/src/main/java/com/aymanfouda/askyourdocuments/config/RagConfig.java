package com.aymanfouda.askyourdocuments.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.rag.preretrieval.query.transformation.CompressionQueryTransformer;
import org.springframework.ai.rag.preretrieval.query.transformation.QueryTransformer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RagConfig {

    @Bean
    public QueryTransformer queryTransformer(ChatClient.Builder chatClientBuilder) {
        return CompressionQueryTransformer.builder()
            .chatClientBuilder(chatClientBuilder)
            .build();
    }
}