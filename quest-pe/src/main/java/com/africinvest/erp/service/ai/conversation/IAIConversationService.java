package com.africinvest.erp.service.ai.conversation;

import com.africinvest.erp.domain.ai.chatbot.conversation.AIConversation;
import com.africinvest.erp.domain.ai.chatbot.conversation.AIConversationDTO;
import com.africinvest.erp.domain.ai.chatbot.conversation.AIConversationNamesDto;
import com.africinvest.erp.domain.ai.chatbot.message.AIMessage;
import com.africinvest.erp.domain.ai.chatbot.message.AIMessageDTO;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.ai.chat.messages.Message;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;

public interface IAIConversationService {

  AIConversationDTO createSelectModeConversation(Principal principal);
  AIConversationDTO createAllModeConversation(Principal principal);
  AIConversationDTO createUploadModeConversation(Principal principal, long documentId);

  AIConversationDTO createAgentModeConversation(Principal principal);

  AIConversationDTO editName(Principal principal, long conversationId, String newConversationName);

  @Transactional
  void deleteConversationById(Principal principal, long conversationId);

  AIConversationDTO getConversationDTOById(Principal principal, long conversationId);

  @Transactional
  void updateTimeStamps(Long id, LocalDateTime modifiedAtTimestamp, LocalDateTime lastSeenAtTimestamp);

  @Transactional
  List<AIConversationNamesDto> getSortedRagConversations(Principal principal);

  @Transactional
  List<AIConversationNamesDto> getSortedAgentConversations(Principal principal);

  Flux<String> sendMessage(Principal principal, List<Long> documentIds, AIMessageDTO messageDto);


  List<AIMessage> getUnSummarizedMessages(Long conversationId);

  int countToken(List<AIMessage> history);

  @Transactional(propagation = Propagation.REQUIRES_NEW)
  void saveBotMessageAsync(Long conversationId, String content);

  AIConversation saveConversation(AIConversation conversation);

  AIConversation verifyConversationOwnership(Principal principal, long conversationId);

  AIConversation getConversationById(long conversationId);

  List<Message> toSpringAiMessage(List<AIMessage> messagesToSummarize);

  void updateSummary(Long conversationId, String newSummary, LocalDateTime timestamp);

  String getSummary(Long conversationId);
}
