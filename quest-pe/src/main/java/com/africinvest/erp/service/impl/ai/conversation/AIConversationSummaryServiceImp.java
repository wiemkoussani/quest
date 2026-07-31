package com.africinvest.erp.service.impl.ai.conversation;

import com.africinvest.erp.agentic.AgentPrompt;
import com.africinvest.erp.domain.ai.chatbot.conversation.AIConversation;
import com.africinvest.erp.domain.ai.chatbot.message.AIMessage;
import com.africinvest.erp.service.ai.conversation.IAIConversationService;
import com.africinvest.erp.service.ai.conversation.IAIConversationSummaryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class AIConversationSummaryServiceImp implements IAIConversationSummaryService {

    private static final int WINDOW_SIZE = 20;
    private static final int THRESHOLD = 10;
    private static final int TOKEN_THRESHOLD = 2000;
    private static final String FALLBACK_SUMMARY = "No summary available";


    private final IAIConversationService aiConversationService;
    private final ChatClient simpleChatClient;


    public AIConversationSummaryServiceImp(IAIConversationService aiConversationService, ChatClient simpleChatClient) {
        this.aiConversationService = aiConversationService;
        this.simpleChatClient = simpleChatClient;
    }


    @Async("mvcTaskExecutor")
    @Override
    public void summarizeHistoryAsync(Long conversationId) {
        log.info("Starting summarization on thread: {}", Thread.currentThread().getName());
        log.info("Starting summarization for conversation {}", conversationId);
        List<AIMessage> unSummarizedMessages = aiConversationService.getUnSummarizedMessages(conversationId);
        if (unSummarizedMessages.isEmpty()){
            log.info("No unsummarized messages found for conversation {}, skipping", conversationId);
            return;
        }

        // Determine how many recent messages to keep out of summarization
        int splitIndex = computeSplitIndex(unSummarizedMessages);
        if (splitIndex <= 0){
            log.debug("Split index {} is <= 0 for conversation {}, nothing to summarize", splitIndex, conversationId);
            return;
        }

        log.debug("Summarizing {} messages, keeping last {} for conversation {}",
                splitIndex, unSummarizedMessages.size() - splitIndex, conversationId);

        List<AIMessage> messagesToSummarize = unSummarizedMessages.subList(0, splitIndex);
        String oldSummary = getOldSummary(conversationId);

        String newSummary = getSummaryFromLlm(aiConversationService.toSpringAiMessage(messagesToSummarize), oldSummary);
        if (newSummary == null || newSummary.isBlank()){
            log.warn("LLM returned empty summary for conversation {}, using fallback", conversationId);
            newSummary = FALLBACK_SUMMARY;
        }

        // Timestamp of the first kept message marks where summarization stopped
        aiConversationService.updateSummary(conversationId, newSummary, unSummarizedMessages.get(splitIndex).getTimestamp());
        log.info("Summarization complete for conversation {}", conversationId);

    }

    // Token-heavy conversations shrink the keep window to 1 to avoid exceeding context limits
    private int computeSplitIndex(List<AIMessage> messages) {
        boolean tokenHeavy = isTokenHeavy(messages);
        int effectiveThreshold = tokenHeavy ? 1 : THRESHOLD;
        log.debug("Token-heavy: {}, effectiveThreshold: {}", tokenHeavy, effectiveThreshold);
        return messages.size() - effectiveThreshold;
    }
    // Token-heavy: few messages but already exceeding the token budget
    private boolean isTokenHeavy(List<AIMessage> messages) {
        return messages.size() <= WINDOW_SIZE &&
                aiConversationService.countToken(messages) > TOKEN_THRESHOLD;
    }

    private String getOldSummary(Long conversationId) {
        String summary = aiConversationService.getSummary(conversationId);
        return summary == null ? FALLBACK_SUMMARY : summary;
    }

    private String getSummaryFromLlm(List<Message> history, String oldSummary) {
        String formattedHistory = history.stream()
                .map(m -> m.getMessageType() + ": " + m.getText())
                .collect(Collectors.joining("\n"));

        String prompt = AgentPrompt.SUMMARY_PROMPT.formatted(oldSummary, formattedHistory);

        log.debug("Sending {} messages to LLM for summarization", history.size());
        String result = simpleChatClient.prompt()
                .system(prompt)
                .call()
                .content();
        log.debug("LLM summarization response received");

        return result;
    }

}

//
//        String prompt = """
//Update the summary using the new messages.
//
//Rules:
//- Keep it short (max 150 words)
//- Keep important facts and decisions
//- Remove small talk
//- If nothing new, return the previous summary
//- NEVER return empty text
//
//Previous summary:
//%s
//
//Previous Messages:
//%s
//
//Write the updated summary:
//""".formatted(oldSummary, history);