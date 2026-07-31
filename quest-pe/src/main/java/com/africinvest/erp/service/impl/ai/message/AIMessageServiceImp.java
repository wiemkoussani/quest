package com.africinvest.erp.service.impl.ai.message;

import com.africinvest.erp.domain.ai.chatbot.conversation.AIConversation;
import com.africinvest.erp.domain.ai.chatbot.message.*;
import com.africinvest.erp.repository.ai.chatbot.AIMessageRepository;
import com.africinvest.erp.service.ai.message.IAIMessageService;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
public class AIMessageServiceImp implements IAIMessageService {

  private final AIMessageRepository aiMessageRepository;
  private final AIMessageMapper aiMessageMapper;

    public AIMessageServiceImp(AIMessageRepository aiMessageRepository, AIMessageMapper aiMessageMapper) {
    this.aiMessageRepository = aiMessageRepository;
    this.aiMessageMapper = aiMessageMapper ;
    }

  @Override
  public AIMessage createMessage(String content, MessageSender messageSender, AIConversation conversation) {
    AIMessage newMessage = AIMessage.builder()
            .sender(messageSender)
            .content(content)
            .conversation(conversation)
            .timestamp(LocalDateTime.now())
            .build();
    return saveMessage(newMessage);
  }

  @Override
  public AIMessage createMessageWithAttachedFileNames(String content, MessageSender messageSender, AIConversation conversation, List<AttachedFile> attachedFileNames) {
    AIMessage newMessage = AIMessage.builder()
            .sender(messageSender)
            .timestamp(LocalDateTime.now())
            .content(content)
            .conversation(conversation)
            .attachedFiles(attachedFileNames)
            .build();

    saveMessage(newMessage);
    return saveMessage(newMessage);
  }

  @Override
  public AIMessage saveMessage(AIMessage message) {
    return aiMessageRepository.save(message);
  }

  @Override
  public List<AIMessage> getLastMessages(Long conversationId, int limit) {
    List<AIMessage> msgs =
            aiMessageRepository.findLastMessages(conversationId, PageRequest.of(0, limit));

    Collections.reverse(msgs);
    return msgs;
  }
  @Override
  public List<AIMessage> getMessagesByConversationId(Long conversationId) {
    return aiMessageRepository.findByConversationIdOrderByTimestampAsc(conversationId);
  }
  @Override
  public List<AIMessage> getMessagesAfterTime(Long conversationId, LocalDateTime time) {
    return aiMessageRepository.getAIMessageByTimestampAfter(conversationId, time);
  }

  @Override
  public AIMessageDTO updateMessage(Long id, AIMessageDTO messageDTO) {
    AIMessage message = aiMessageRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Message not found: " + id));

    message.setFormattedContent(messageDTO.getContent());

    AIMessage saved = aiMessageRepository.save(message);
    return aiMessageMapper.apply(saved);
  }
}
