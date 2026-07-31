package com.africinvest.erp.domain.ai.chatbot.conversation;

import java.util.function.Function;
import org.springframework.stereotype.Component;

@Component
public class AIConversationNamesMapper implements Function<AIConversation, AIConversationNamesDto> {

  @Override
  public AIConversationNamesDto apply(AIConversation aiConversation) {
    AIConversationNamesDto conversationDto = new AIConversationNamesDto();
    conversationDto.setId(aiConversation.getId());
    conversationDto.setName(aiConversation.getName());
    conversationDto.setLastSeenAt(aiConversation.getLastSeenAt());
    return conversationDto;
  }
}
