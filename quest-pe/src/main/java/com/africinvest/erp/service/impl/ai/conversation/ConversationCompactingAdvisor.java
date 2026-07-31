package com.africinvest.erp.service.impl.ai.conversation;

import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.tokenizer.JTokkitTokenCountEstimator;
import org.springframework.ai.tokenizer.TokenCountEstimator;
import org.springframework.util.Assert;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
public class ConversationCompactingAdvisor implements CallAdvisor {

    private final TokenCountEstimator tokenCountEstimator;
    private final Long conversationId;
    private final List<Message> historyMessages;

    public ConversationCompactingAdvisor(Long conversationId, List<Message> historyMessages) {

        this.conversationId = conversationId;
        this.historyMessages = historyMessages;
        this.tokenCountEstimator = new JTokkitTokenCountEstimator();
    }

    @Override
    public ChatClientResponse adviseCall(@NonNull ChatClientRequest chatClientRequest, @NonNull CallAdvisorChain callAdvisorChain) {
        Assert.notNull(chatClientRequest, "the chatClientRequest cannot be null");
        // Validate configuration

        // 4. Combine: compactedHistory + current prompt messages
        List<Message> combined = new ArrayList<>();
        combined.addAll(historyMessages);
        combined.add(chatClientRequest.prompt().getSystemMessage());
        combined.addAll(chatClientRequest.prompt().getUserMessages());

        int tokenCount = estimateTokenCount(combined);
        log.debug("Retrieved {} messages ({} tokens) from memory for conversation {}",
                combined.size(), tokenCount, conversationId);

        Prompt augmentedPrompt = Prompt.builder()
                .messages(combined)
                .chatOptions(chatClientRequest.prompt().getOptions()).build();
        ChatClientRequest modifiedRequest = ChatClientRequest.builder()
                .prompt(augmentedPrompt)
                .context(Map.copyOf(chatClientRequest.context()))
                .build();

        // 6. Continue chain
        return callAdvisorChain.nextCall(modifiedRequest);
    }

    /**
     * Estimate the total number of tokens in a list of messages.
     */
    private int estimateTokenCount(List<Message> messages) {
        return messages.stream()
                .mapToInt(msg -> {
                    String text = msg instanceof UserMessage ?
                            ((UserMessage) msg).getText() :
                            (msg instanceof AssistantMessage ? ((AssistantMessage) msg).getText() :
                                    (msg instanceof SystemMessage ? ((SystemMessage) msg).getText() : ""));
                    return tokenCountEstimator.estimate(text);
                })
                .sum();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

    @Override
    public int getOrder() {
        return 0;
    }
}
