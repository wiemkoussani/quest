package com.africinvest.erp.domain.ai.chatbot.conversation;

import com.africinvest.erp.domain.ai.chatbot.message.AIMessageDTO;
import com.africinvest.erp.dto.document.DocumentDto;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AIConversationDTO {

  private Long id;
  private String name;
  private LocalDateTime startedAt;
  private LocalDateTime modifiedAt;
  private LocalDateTime lastSeenAt;
  private DocumentDto documentDto;
  private List<AIMessageDTO> messages;
  private ConversationMode conversationMode;


}
