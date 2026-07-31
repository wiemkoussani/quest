package com.africinvest.erp.domain.chat;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.persistence.Embeddable;
import java.io.Serializable;


@NoArgsConstructor
@AllArgsConstructor
@Data
@Embeddable
public class ConversationMemberId implements Serializable {

    private Long conversationId;
    private Long memberId;
}
