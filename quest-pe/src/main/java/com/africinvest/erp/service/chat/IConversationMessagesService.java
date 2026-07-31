package com.africinvest.erp.service.chat;

import com.africinvest.erp.dto.chat.ConversationStatusDto;
import com.africinvest.erp.dto.chat.MessageDto;
import com.africinvest.erp.dto.chat.MessageReactionDto;
import com.africinvest.erp.exception.OperationNotAuthorizedException;
import com.fasterxml.jackson.core.JsonProcessingException;
import java.security.Principal;
import java.sql.SQLException;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;

public interface IConversationMessagesService {

  void handleOpenConversation(long conversation, ConversationStatusDto dto);

  @Transactional
  void sendMessage(long conversation, MessageDto dto, Principal principal)
      throws OperationNotAuthorizedException, SQLException, JsonProcessingException;


  List<MessageDto> getMessages(Long conversationId, Long currentUserId, Principal principal,
      int... limitRows)
      throws OperationNotAuthorizedException;

  MessageDto saveReaction(MessageReactionDto messageReactionDto, Long messageId,
      Principal principal) throws OperationNotAuthorizedException;

  List<MessageDto> getMessageDocumentsByConversationId(Long conversationId, Long currentUserId,
      Principal principal) throws OperationNotAuthorizedException;

  List<MessageDto> loadMessages(int first, int rows, Long currentConversationId,
      Long currentUserId, Principal principal) throws OperationNotAuthorizedException;

  MessageDto deleteReaction(MessageReactionDto messageReactionDto, Long messageId,
      Principal principal) throws OperationNotAuthorizedException;

}
