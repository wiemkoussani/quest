package com.africinvest.erp.controller.chat;

import com.africinvest.erp.dto.chat.ConversationDto;
import com.africinvest.erp.exception.MemberNotFoundException;
import com.africinvest.erp.exception.OperationNotAuthorizedException;
import com.africinvest.erp.service.chat.IConversationService;
import com.fasterxml.jackson.core.JsonProcessingException;
import java.security.Principal;
import java.sql.SQLException;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/erp/conversations")
@RequiredArgsConstructor
public class ConversationController {

  private final IConversationService conversationService;

  @GetMapping(value = "/current/{currentMemberId}")
  public Set<ConversationDto> getCurrentMemberConversations(@PathVariable Long currentMemberId,
                                                            @RequestParam(name = "page", required = false, defaultValue = "1") int pageNumber,
                                                            @RequestParam(name = "size", required = false, defaultValue = "10") int itemPerPage,
                                                            @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
                                                            Principal principal) throws OperationNotAuthorizedException {
    return conversationService.getCurrentMemberConversations(currentMemberId, principal, pageNumber, itemPerPage, searchTerm);
  }

  @GetMapping(value = "/count-unread/{currentMemberId}")
  public Integer getCountUnreadConversations(@PathVariable Long currentMemberId, Principal principal)
      throws OperationNotAuthorizedException {
    return conversationService.getCountUnReadConversations(currentMemberId, principal);
  }

  @PostMapping(value = "/{currentMemberId}")
  public ConversationDto saveConversation(@PathVariable Long currentMemberId,
      @RequestBody ConversationDto conversationDto, Principal principal)
      throws OperationNotAuthorizedException, MemberNotFoundException, SQLException, JsonProcessingException {
    return conversationService.createAndOrGetConversation(conversationDto, currentMemberId,
        principal);
  }


  @GetMapping(value = "/leave-group/{conversationId}/{memberId}")
  public ConversationDto leaveGroupConversation(
      @PathVariable Long conversationId,
      @PathVariable Long memberId,
      Principal principal) throws OperationNotAuthorizedException {
    return conversationService.leaveGroupConversation(conversationId, memberId, principal);
  }


  @GetMapping(value = "/{conversationId}/{currentMemberId}")
  public ConversationDto getConversationById(@PathVariable Long conversationId,
      @PathVariable Long currentMemberId, Principal principal) {
    return conversationService.getConversationById(conversationId, currentMemberId, principal);
  }

  @GetMapping(value = "/{investorId}")
  public ConversationDto getConversationByInvestorId(@PathVariable Long investorId,
                                                     @RequestParam(name = "investorType") String investorType
  ) {
    return conversationService.getConversationByInvestorId(investorId, investorType);
  }

  @DeleteMapping(value = "/{conversationId}/{currentMemberId}")
  public ConversationDto deleteConversation(@PathVariable Long conversationId,
      @PathVariable Long currentMemberId, Principal principal) throws OperationNotAuthorizedException {
    return conversationService.deleteConversation(conversationId, currentMemberId, principal);
  }


  @PutMapping(value = "/{currentMemberId}")
  public ConversationDto updateConversation(@PathVariable Long currentMemberId,
      @RequestBody ConversationDto conversationDto, Principal principal) throws OperationNotAuthorizedException {
    return conversationService.updateConversation(currentMemberId, conversationDto, principal);
  }

  @GetMapping(value = "/chat-bot-conversation/{memberId}")
  public ConversationDto getChatBotConversationByMemberId(@PathVariable Long memberId, Principal principal)
      throws OperationNotAuthorizedException {
    return conversationService.getChatBotConversation(memberId, principal);
  }
}
