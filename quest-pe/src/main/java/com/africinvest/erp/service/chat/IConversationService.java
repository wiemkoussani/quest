package com.africinvest.erp.service.chat;

import com.africinvest.erp.dto.chat.ConversationDto;
import com.africinvest.erp.exception.MemberNotFoundException;
import com.africinvest.erp.exception.OperationNotAuthorizedException;
import com.fasterxml.jackson.core.JsonProcessingException;
import java.security.Principal;
import java.sql.SQLException;
import java.util.Set;

public interface IConversationService {


  Set<ConversationDto> getCurrentMemberConversations(Long currentMemberId, Principal principal, int pageNumber, int itemPerPage,
      String searchTerm)
      throws OperationNotAuthorizedException;

  ConversationDto createAndOrGetConversation(ConversationDto conversationDto, Long currentMember,
      Principal principal) throws OperationNotAuthorizedException, MemberNotFoundException, SQLException, JsonProcessingException;


  Integer getCountUnReadConversations(Long currentMemberId, Principal principal)
      throws OperationNotAuthorizedException;


  ConversationDto leaveGroupConversation(Long conversationId,
      Long memberId, Principal principal) throws OperationNotAuthorizedException;


  ConversationDto getConversationById(Long conversationId, Long currentMemberId, Principal principal);

  ConversationDto getConversationByInvestorId(Long investorId, String investorType);

  ConversationDto deleteConversation(Long conversationId, Long currentMemberId, Principal principal) throws OperationNotAuthorizedException;


  ConversationDto updateConversation(Long currentMemberId, ConversationDto conversationDto, Principal principal)
      throws OperationNotAuthorizedException;

  ConversationDto getChatBotConversation(Long currentMemberId, Principal principal) throws OperationNotAuthorizedException;
}
