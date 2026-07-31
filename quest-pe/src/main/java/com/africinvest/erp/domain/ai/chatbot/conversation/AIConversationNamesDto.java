package com.africinvest.erp.domain.ai.chatbot.conversation;

import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

public class AIConversationNamesDto {

  private Long id;
  private String name;
  private LocalDateTime lastSeenAt;
}
