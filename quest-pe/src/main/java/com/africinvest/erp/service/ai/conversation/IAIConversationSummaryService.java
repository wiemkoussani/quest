package com.africinvest.erp.service.ai.conversation;

import org.springframework.scheduling.annotation.Async;

public interface IAIConversationSummaryService {

    /**
     * Asynchronously summarizes the unsummarized messages of a conversation.
     *
     * <p>Summarization is triggered when message count or token count exceeds defined thresholds.
     * The resulting summary is persisted and used in subsequent turns to keep the prompt context bounded.
     *
     * @param conversationId the ID of the conversation to summarize
     */
    @Async
    void summarizeHistoryAsync(Long conversationId);
}
