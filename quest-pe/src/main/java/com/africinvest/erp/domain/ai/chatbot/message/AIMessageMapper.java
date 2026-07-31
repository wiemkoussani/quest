package com.africinvest.erp.domain.ai.chatbot.message;

import java.util.function.Function;

import com.africinvest.erp.agentic.model.visualization.VisualizationMetaConverter;
import org.springframework.stereotype.Component;

@Component
public class AIMessageMapper implements Function<AIMessage, AIMessageDTO> {

  @Override
  public AIMessageDTO apply(AIMessage message) {
    AIMessageDTO messageDto = new AIMessageDTO();
    messageDto.setId(message.getId());
    messageDto.setContent(message.getContent());
    messageDto.setTimestamp(message.getTimestamp());
    messageDto.setSender(message.getSender());
    messageDto.setConversationId(message.getConversation().getId());
    messageDto.setAttachedFiles(message.getAttachedFiles());
    messageDto.setFormattedContent(VisualizationMetaConverter.fromJson(message.getFormattedContent()));
    return messageDto;
  }
}
