package com.africinvest.erp.domain.ai.chatbot.conversation;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Embeddable
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ConversationSummary {
    private String summary;
    private LocalDateTime lastSummarizedMessageTimeStamp;
}
