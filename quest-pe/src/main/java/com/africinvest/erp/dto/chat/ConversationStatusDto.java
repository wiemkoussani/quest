package com.africinvest.erp.dto.chat;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ConversationStatusDto {
   private Long memberId;
   private Long conversationId;
   private boolean open;
}
