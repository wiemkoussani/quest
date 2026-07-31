package com.africinvest.erp.controller.chat;

import com.africinvest.erp.dto.chat.ConversationStatusDto;
import com.africinvest.erp.dto.chat.MessageDto;
import com.africinvest.erp.dto.chat.MessageReactionDto;
import com.africinvest.erp.dto.chat.MessageSeenDto;
import com.africinvest.erp.dto.chat.TypingMessageDto;
import com.africinvest.erp.exception.OperationNotAuthorizedException;
import com.africinvest.erp.service.chat.IChatSearchService;
import com.africinvest.erp.service.chat.IConversationMembersService;
import com.africinvest.erp.service.chat.IConversationMessagesService;
import com.africinvest.erp.service.document.IDocumentService;
import java.security.Principal;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;
import com.fasterxml.jackson.core.JsonProcessingException;
import java.sql.SQLException;
@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/conversations/messages")
public class ConversationMessagesController {

  final IConversationMessagesService conversationMessagesService;
  final IConversationMembersService conversationMembersService;
  final IChatSearchService chatSearchService;
  final IDocumentService documentService;
  final SimpMessagingTemplate simpMessagingTemplate;

  @MessageMapping("/ws/typing/{conversationId}")
  public TypingMessageDto handleTypingEvent(@DestinationVariable Long conversationId, TypingMessageDto typingMessage) {
    simpMessagingTemplate.convertAndSend("/topic/messages/" + conversationId,
        typingMessage);
    return typingMessage;
  }

  @MessageMapping("/ws/seen/{conversationId}")
  public MessageSeenDto handleTypingEvent(@DestinationVariable Long conversationId, MessageSeenDto seenDto, Principal principal)
      throws OperationNotAuthorizedException {
    conversationMembersService.setConversationSeen(conversationId, seenDto, principal);
    return seenDto;
  }

  @MessageMapping("/ws/opened-conversation/{conversationId}")
  public ConversationStatusDto handleOpenConversationEvent(@DestinationVariable Long conversationId, ConversationStatusDto message) {
    conversationMessagesService.handleOpenConversation(conversationId, message);
    return message;
  }

  @MessageMapping("/ws/{conversation}")
  public void sendMessage(@DestinationVariable long conversation, MessageDto dto,
      Principal principal) throws OperationNotAuthorizedException, SQLException, JsonProcessingException {
    conversationMessagesService.sendMessage(conversation, dto, principal);
  }

  @PostMapping(value = "/reaction/{msgId}")
  public MessageDto saveReaction(@RequestBody MessageReactionDto messageReactionDto,
      @PathVariable Long msgId, Principal principal) throws OperationNotAuthorizedException {
    return conversationMessagesService.saveReaction(messageReactionDto, msgId, principal);
  }

  @DeleteMapping(value = "/reaction/{msgId}")
  public MessageDto deleteReaction(@RequestBody MessageReactionDto messageReactionDto,
      @PathVariable Long msgId, Principal principal) throws OperationNotAuthorizedException {
    return conversationMessagesService.deleteReaction(messageReactionDto, msgId, principal);
  }

  @PostMapping(value = "/{conversationId}/{currentMemberId}")
  public Set<MessageDto> searchMessagesByWord(@RequestBody String word,
      @PathVariable Long conversationId,
      @PathVariable Long currentMemberId,
      Principal principal) throws OperationNotAuthorizedException {
    return chatSearchService.searchMessagesByWord(word, conversationId, currentMemberId, principal);
  }

  @PostMapping(value = "/search-arrows/{conversationId}/{currentMemberId}")
  public List<MessageDto> loadMessagesBySearchArrows(@RequestBody Long messageId,
      @PathVariable Long conversationId,
      @PathVariable Long currentMemberId,
      Principal principal) throws OperationNotAuthorizedException {
    return chatSearchService.loadMessagesBySearchArrows(messageId, conversationId, currentMemberId, principal);
  }

  @PostMapping(value = "/documents/{currentMemberId}")
  public List<MessageDto> getMessageDocumentsByConversationId(
      @RequestBody Long conversationId,
      @PathVariable Long currentMemberId, Principal principal)
      throws OperationNotAuthorizedException {
    return conversationMessagesService.getMessageDocumentsByConversationId(conversationId, currentMemberId,
        principal);
  }

  @PostMapping(value = "/{endIndex}/{rows}/{currentConversationId}/{currentMemberId}")
  public List<MessageDto> getMessagesPerBlock(
      @PathVariable int endIndex,
      @PathVariable int rows,
      @PathVariable Long currentConversationId,
      @PathVariable Long currentMemberId,
      Principal principal) throws OperationNotAuthorizedException {
    return conversationMessagesService.loadMessages(endIndex, rows, currentConversationId, currentMemberId,
        principal);

  }


}
