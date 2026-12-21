package com.aymanfouda.askyourdocuments.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

@Configuration
@EnableAsync
public class AsyncConfig {

    @Bean(name = "documentIngestionExecutor")
    public ThreadPoolTaskExecutor documentIngestionExecutor() {
        ThreadPoolTaskExecutor excutor = new ThreadPoolTaskExecutor();

        excutor.setCorePoolSize(1);
        excutor.setMaxPoolSize(1);
        excutor.setQueueCapacity(5);
        excutor.setThreadNamePrefix("document-ingestion-");

        return excutor;
    }
}