package com.africinvest.erp.dto.chat;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TypingMessageDto {
    private boolean memberTyping;
    private Long memberId;
    private Long conversationId;
    private String typingMemberName;
}
