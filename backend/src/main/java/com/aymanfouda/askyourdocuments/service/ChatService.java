package com.aymanfouda.askyourdocuments.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.rag.Query;
import org.springframework.ai.rag.preretrieval.query.transformation.QueryTransformer;
import org.springframework.ai.session.CreateSessionRequest;
import org.springframework.ai.session.Session;
import org.springframework.ai.session.SessionEvent;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.compaction.CompactionStrategy;
import org.springframework.ai.session.compaction.CompactionTrigger;
import org.springframework.ai.session.compaction.TokenCountTrigger;
import org.springframework.ai.session.compaction.WindowCompactionStrategy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.StreamUtils;

import com.aymanfouda.askyourdocuments.dto.ChatRagResponse;
import com.aymanfouda.askyourdocuments.dto.RetrievedSource;
import com.aymanfouda.askyourdocuments.dto.SourceReference;
import com.aymanfouda.askyourdocuments.dto.SourceReferenceMetadata;
import com.aymanfouda.askyourdocuments.service.rag.RagRequestContext;
import com.aymanfouda.askyourdocuments.tool.DocumentTools;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class ChatService {

    private final ChatClient chatClient;
    private final DocumentTools documentTools;
    private final SessionService sessionService;
    private final QueryTransformer queryTransformer;

    private final CompactionTrigger historyCompactionTrigger;
    private final CompactionStrategy histoCompactionStrategy;

    private final String systemPrompt;

    private static final Pattern CITATION_PATTERN =
        Pattern.compile("\\[(§\\d+(?:\\s*,\\s*§\\d+)*)\\]");

    public ChatService(
        OllamaChatModel chatModel,
        SessionService sessionService,
        QueryTransformer queryTransformer,
        DocumentTools documentTools,
        @Value("${rag-system-prompt.path}") Resource systemPromptSource,
        @Value("${rag.history.compaction-threshold}") int compactionThreshold,
        @Value("${rag.history.token-budget}") int historyTokenBudget
    ) {
        this.chatClient = ChatClient.create(chatModel);
        this.sessionService = sessionService;
        this.queryTransformer = queryTransformer;
        this.documentTools = documentTools;

        this.systemPrompt = loadSystemPrompt(systemPromptSource);

        this.historyCompactionTrigger = TokenCountTrigger.builder()
            .threshold(compactionThreshold)
            .build();

        this.histoCompactionStrategy = WindowCompactionStrategy.builder()
            .tokenBudget(historyTokenBudget)
            .build();
    }

    public ChatRagResponse getChatResponse(String conversationId, String message) {

        // Find the existing conversation or create a new one
        Session session;
        
        if(conversationId == null || conversationId.isBlank()) {

            // Use the initial message as the conversation title
            String title = message.length() > 60
                ? message.substring(0, 60) + "..."
                : message;

            session = sessionService.create(
                CreateSessionRequest.builder()
                    .timeToLive(Duration.ofDays(60))
                    .metadata("title", title)
                    .build()
            );
        } else {
            session = sessionService.findById(conversationId);
        }

        String sessionId = session.id();

        // Compact the conversation history if it exceeds the token threshold
        sessionService.compact(
            sessionId,
            historyCompactionTrigger,
            histoCompactionStrategy
        );

        List<Message> history = sessionService.getActiveMessages(sessionId);
        
        // Contextualize follow-up questions before they are used for document searches
        String retrievalQuery = message;
        
        if (!history.isEmpty()) {
            Query query = Query.builder()
                    .text(message)
                    .history(history)
                    .build();

            retrievalQuery = queryTransformer.transform(query).text();
        }

        // Keep retrieved sources isolated to this chat request
        RagRequestContext requestContext = new RagRequestContext();

        List<Message> promptMessages = new ArrayList<>();

        promptMessages.add(new SystemMessage(systemPrompt));
        promptMessages.addAll(history);

        promptMessages.add(new UserMessage("""
            User question:
            %s

            Standalone retrieval query:
            %s
            """.formatted(message, retrievalQuery)));

        Prompt prompt = new Prompt(promptMessages);

        // Allow the model to select and execute the available document tools
        String answer = chatClient
            .prompt(prompt)
            .tools(documentTools)
            .toolContext(Map.of(
                RagRequestContext.CONTEXT_KEY,
                requestContext
            ))
            .call()
            .content();

        if (answer == null) {
            answer = "";
        }

        // Validate citations and assign new numbers based on their first appearance
        Map<Integer, Integer> citationMap = new LinkedHashMap<>();

        Matcher matcher = CITATION_PATTERN.matcher(answer);
        StringBuffer updatedAnswer = new StringBuffer();

        while (matcher.find()) {

            String[] numbers = matcher.group(1).split(",");
            Set<Integer> newNumbers = new LinkedHashSet<>();

            for (String number : numbers) {
                int original = Integer.parseInt(number.trim().substring(1));

                // Accept only sources registered during this request
                if (requestContext.getBySourceNumber(original) != null) {

                    citationMap.putIfAbsent(
                        original,
                        citationMap.size() + 1
                    );

                    newNumbers.add(citationMap.get(original));
                }
            }

            // Reconstruct the citation using the new source numbers
            String replacement = newNumbers.isEmpty()
                ? ""
                : newNumbers.stream()
                    .map(n -> "§" + n)
                    .collect(Collectors.joining(", ", "[", "]"));

            matcher.appendReplacement(
                updatedAnswer,
                Matcher.quoteReplacement(replacement)
            );
        }

        matcher.appendTail(updatedAnswer);

        // Build the response sources in citation order
        List<SourceReferenceMetadata> filteredSourcesMetadata = new ArrayList<>();

        List<SourceReference> filteredSourcesWithContent = new ArrayList<>();

        for (Map.Entry<Integer, Integer> entry : citationMap.entrySet()) {

            RetrievedSource source = requestContext.getBySourceNumber(entry.getKey());

            SourceReferenceMetadata originalMetadata = source.metadata();

            SourceReferenceMetadata updatedMetadata = new SourceReferenceMetadata(
                entry.getValue(),
                originalMetadata.documentId(),
                originalMetadata.fileName(),
                originalMetadata.chunkIndex(),
                originalMetadata.pageNumbers()
            );

            filteredSourcesMetadata.add(updatedMetadata);

            filteredSourcesWithContent.add( new SourceReference(
                updatedMetadata,
                source.rawText()
            ));
        }

        // Persist the user message and the final answer with its corresponding source metadata
        saveConversationTurn(
            sessionId,
            message,
            updatedAnswer.toString(),
            filteredSourcesMetadata
        );

        return new ChatRagResponse(
            sessionId,
            updatedAnswer.toString(),
            filteredSourcesWithContent
        );
    }

    private void saveConversationTurn(
        String sessionId,
        String message,
        String answer,
        List<SourceReferenceMetadata> sources
    ) {
        // Store the original user message
        sessionService.appendMessage(sessionId, new UserMessage(message));

        // Store the assistant response and its associated sources
        SessionEvent assistantEvent = SessionEvent.builder()
            .sessionId(sessionId)
            .message(new AssistantMessage(answer))
            .metadata("sources", sources)
            .build();

        sessionService.appendEvent(assistantEvent);
    }

    private String loadSystemPrompt(Resource resource) {
        try (InputStream inputStream = resource.getInputStream()) {
            return StreamUtils.copyToString(inputStream, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Could not load the system prompt");
        }
    }

}