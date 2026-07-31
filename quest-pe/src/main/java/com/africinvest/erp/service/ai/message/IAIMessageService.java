package com.africinvest.erp.service.ai.message;

import com.africinvest.erp.domain.ai.chatbot.conversation.AIConversation;
import com.africinvest.erp.domain.ai.chatbot.message.AIMessage;
import com.africinvest.erp.domain.ai.chatbot.message.AIMessageDTO;
import com.africinvest.erp.domain.ai.chatbot.message.AttachedFile;
import com.africinvest.erp.domain.ai.chatbot.message.MessageSender;

import java.time.LocalDateTime;
import java.util.List;

public interface IAIMessageService {

  AIMessage createMessage(String content, MessageSender messageSender, AIConversation conversation);

  AIMessage createMessageWithAttachedFileNames(String content, MessageSender messageSender, AIConversation conversation, List<AttachedFile> attachedFileNames);

  AIMessage saveMessage(AIMessage message);

    List<AIMessage> getLastMessages(Long conversationId, int limit);

  List<AIMessage> getMessagesByConversationId(Long conversationId);

  List<AIMessage> getMessagesAfterTime(Long conversationId, LocalDateTime time);

  AIMessageDTO updateMessage(Long id, AIMessageDTO messageDTO);
}
