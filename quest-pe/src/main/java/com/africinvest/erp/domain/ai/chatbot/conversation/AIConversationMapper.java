package com.africinvest.erp.domain.ai.chatbot.conversation;

import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.domain.ai.chatbot.message.AIMessageMapper;
import java.util.ArrayList;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class AIConversationMapper implements Function<AIConversation, AIConversationDTO> {

  private final AIMessageMapper messageMapper;
  private final DocumentMapper documentMapper;

  public AIConversationMapper(AIMessageMapper messageMapper, DocumentMapper documentMapper) {
    this.messageMapper = messageMapper;
    this.documentMapper = documentMapper;
  }

  @Override
  public AIConversationDTO apply(AIConversation conversation) {
    if (conversation == null) {
      return null;
    }

    AIConversationDTO conversationDto = new AIConversationDTO();

    conversationDto.setId(conversation.getId());
    conversationDto.setName(conversation.getName());
    conversationDto.setStartedAt(conversation.getStartedAt());
    conversationDto.setModifiedAt(conversation.getModifiedAt());
    conversationDto.setLastSeenAt(conversation.getLastSeenAt());
    conversationDto.setConversationMode(conversation.getConversationMode());
    if (conversation.getDocument() != null) {
      conversationDto.setDocumentDto(documentMapper.documentToDocumentDto(conversation.getDocument()));
    }
    conversationDto.setMessages(
        conversation.getMessages() != null
            ? conversation.getMessages().stream()
            .map(messageMapper)
            .collect(Collectors.toList())
            : new ArrayList<>()
    );
    return conversationDto;
  }
}
