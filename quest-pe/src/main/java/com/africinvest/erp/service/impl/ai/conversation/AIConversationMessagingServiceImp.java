package com.africinvest.erp.service.impl.ai.conversation;

import com.africinvest.erp.agentic.coordinator.AgentCoordinator;
import com.africinvest.erp.config.propertiesConfig.AiClientProperties;
import com.africinvest.erp.domain.ai.chatbot.conversation.AIConversation;
import com.africinvest.erp.domain.ai.chatbot.message.AIMessage;
import com.africinvest.erp.domain.ai.chatbot.message.AIMessageDTO;
import com.africinvest.erp.domain.ai.chatbot.message.MessageSender;
import com.africinvest.erp.dto.ai.AiProvider;
import com.africinvest.erp.service.ai.conversation.IAIConversationMessagingService;
import com.africinvest.erp.service.ai.conversation.IAIConversationService;
import com.africinvest.erp.service.ai.conversation.IAIConversationSummaryService;
import com.africinvest.erp.service.ai.message.IAIMessageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.SignalType;

import java.security.Principal;
import java.util.*;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Service
public class AIConversationMessagingServiceImp implements IAIConversationMessagingService {
    private static final int WINDOW_SIZE = 20;
    private static final int THRESHOLD = 10;
    private static final int TOKEN_THRESHOLD = 4000;

    private final IAIConversationService aiConversationService;
    private final IAIMessageService aiMessageService;
    private final IAIConversationSummaryService aiConversationSummary;
    private final AiClientProperties aiClientProperties;
    private final AgentCoordinator agentCoordinator;

    public AIConversationMessagingServiceImp(
            IAIConversationService aiConversationService,
            IAIMessageService aiMessageService,
            IAIConversationSummaryService aiConversationSummary,
            AiClientProperties aiClientProperties,
            AgentCoordinator agentCoordinator) {
        this.aiConversationService = aiConversationService;
        this.aiMessageService = aiMessageService;
        this.aiConversationSummary = aiConversationSummary;
        this.aiClientProperties = aiClientProperties;
        this.agentCoordinator = agentCoordinator;
    }

    @Override
    public Flux<String> sendMessage(Principal principal, List<Long> documentIds, AIMessageDTO messageDto) {
        return null; // RAG — not changing this
    }

    @Override
    public String sendMessageWithTool(Principal principal, AIMessageDTO messageDTO) {
        AIConversation conversation = aiConversationService
                .verifyConversationOwnership(principal, messageDTO.getConversationId());

        AIMessage userMessage = aiMessageService.createMessageWithAttachedFileNames(
                messageDTO.getContent(),
                MessageSender.USER,
                conversation,
                messageDTO.getAttachedFiles()
        );
        aiMessageService.saveMessage(userMessage);
        aiConversationService.updateTimeStamps(
                conversation.getId(),
                userMessage.getTimestamp(),
                userMessage.getTimestamp()
        );

        AiProvider aiProvider = aiClientProperties.getAiProvider();
        String vizMetaJson = switch (aiProvider) {
            case QUEST_AI -> sendMessageToQuestAiAgent(
                    messageDTO,
                    conversation.getId(),
                    conversation.getSummary()
            );
            case GEMINI, OPEN_AI -> throw new UnsupportedOperationException("Provider not implemented");
        };

        CompletableFuture.runAsync(() ->
                aiConversationService.saveBotMessageAsync(
                        messageDTO.getConversationId(),
                        vizMetaJson
                )
        );

        return vizMetaJson;
    }

    private String sendMessageToQuestAiAgent(AIMessageDTO messageDTO, Long conversationId, String summary) {
        List<Message> history = prepareHistory(conversationId, summary);
        String result = routeToAgent(messageDTO, history);
        log.debug("LLM Response: {}", result);
        triggerSummarizationIfNeeded(conversationId,
                aiConversationService.getUnSummarizedMessages(conversationId));
        return result;
    }

    private String routeToAgent(AIMessageDTO messageDTO, List<Message> history) {
        List<Message> routerContext = history.subList(
                Math.max(0, history.size() - THRESHOLD),
                history.size()
        );
        ConversationCompactingAdvisor advisor = new ConversationCompactingAdvisor(
                messageDTO.getConversationId(), history
        );
        String result = agentCoordinator.route(messageDTO, advisor, routerContext);
        return (result == null || result.isEmpty())
                ? "I couldn't generate a response. Please try again or rephrase your question."
                : result;
    }

    private List<Message> prepareHistory(Long conversationId, String summary) {
        List<AIMessage> unSummarizedMessages = aiConversationService
                .getUnSummarizedMessages(conversationId);

        if (unSummarizedMessages.isEmpty()) return new ArrayList<>();

        List<AIMessage> historyMessages = unSummarizedMessages
                .subList(0, unSummarizedMessages.size() - 1);

        List<AIMessage> windowedMessages = applyWindowStrategy(historyMessages);
        return buildHistory(summary, windowedMessages);
    }

    private List<AIMessage> applyWindowStrategy(List<AIMessage> messages) {
        return messages.size() <= WINDOW_SIZE
                ? messages
                : messages.subList(messages.size() - THRESHOLD, messages.size());
    }

    private List<Message> buildHistory(String summary, List<AIMessage> messages) {
        List<Message> history = new ArrayList<>();
        if (summary != null && !summary.isEmpty()) {
            history.add(new AssistantMessage("Summary of previous messages: " + summary));
        }
        history.addAll(aiConversationService.toSpringAiMessage(messages));
        return history;
    }

    private void triggerSummarizationIfNeeded(Long conversationId,
                                              List<AIMessage> unSummarizedMessages) {
        if (unSummarizedMessages.size() > WINDOW_SIZE ||
                aiConversationService.countToken(unSummarizedMessages) >= TOKEN_THRESHOLD) {
            log.info("Triggering summarization for conversation: {}", conversationId);
            aiConversationSummary.summarizeHistoryAsync(conversationId);
        }
    }
}