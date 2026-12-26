package com.aymanfouda.askyourdocuments.service;

import java.io.IOException;
import java.time.Duration;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import com.aymanfouda.askyourdocuments.entity.DocumentStatus;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class DocumentEventService {

    private static final long SSE_TIMEOUT =
        Duration.ofMinutes(30).toMillis();

    private final Set<SseEmitter> emitters = ConcurrentHashMap.newKeySet();

    private final ApplicationEventPublisher eventPublisher;

    // Register a new SSE Connection
    public SseEmitter subscribe() {

        SseEmitter emitter = new SseEmitter(SSE_TIMEOUT);

        emitters.add(emitter);

        // Remove the connection when it is completed, timed out, or encounters an error
        emitter.onCompletion(() -> emitters.remove(emitter));
        emitter.onTimeout(() -> emitters.remove(emitter));
        emitter.onError(error -> emitters.remove(emitter));
    
        // Send an initial event to confirm that the connection is established
        try {

            emitter.send(
                SseEmitter.event()
                    .name("connected")
                    .data("Connected to document events")
            );

        } catch(IOException | IllegalStateException e) {

            emitters.remove(emitter);
            log.debug("Failed to establish SSE connection: {}", e.getMessage());
        }

        return emitter;
    }

    // Publish a document status change as a Spring application event
    public void publishStatusChanged(UUID documentId, DocumentStatus status) {
        eventPublisher.publishEvent(
            new DocumentStatusChangedEvent(documentId, status)
        );
    }

    // Broadcast status changes after the database transaction commits
    @TransactionalEventListener(
        phase = TransactionPhase.AFTER_COMMIT,
        fallbackExecution = true
    )
    public void handleDocumentStatusChanged(DocumentStatusChangedEvent event) {

        Map<String, String> data = Map.of(
            "documentId", event.documentId().toString(),
            "status", event.status().toString()
        );

        for(SseEmitter emitter : emitters) {

            try {

                emitter.send(
                    SseEmitter.event()
                        .name("document-status")
                        .data(data, MediaType.APPLICATION_JSON)
                );
            } catch(IOException | IllegalStateException e) {

                // Remove connections that can no longer receive events
                emitters.remove(emitter);

                log.debug("Failed to send document status event: {}", e.getMessage());
            }
        }
    }

    // Send periodic heartbeat comments to detect disconnected clients
    @Scheduled(fixedRate = 25_000)
    public void sendHeartbeats() {

        for(SseEmitter emitter : emitters) {

            try {

                emitter.send(
                    SseEmitter.event()
                        .comment("keep-alive")
                );
            } catch(IOException | IllegalStateException e) {

                // Remove connections that are no longer usable
                emitters.remove(emitter);
            }
        }
    }

    // Internal event used to defer SSE notifications until a transaction commits.
    private record DocumentStatusChangedEvent(
        UUID documentId,
        DocumentStatus status
    ) {}
}