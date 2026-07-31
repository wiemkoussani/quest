package com.africinvest.erp.service.chat;

import com.africinvest.erp.dto.chat.MessageDto;
import com.africinvest.erp.exception.OperationNotAuthorizedException;

import java.security.Principal;
import java.util.List;
import java.util.Set;

public interface IChatSearchService {

  public List<MessageDto> loadMessagesBySearchArrows(Long messageId, Long conversationId, Long currentUserId, Principal principal) throws OperationNotAuthorizedException;

  Set<MessageDto> searchMessagesByWord(String word, Long conversationId, Long currentUserId,
                                       Principal principal)
      throws OperationNotAuthorizedException;

}
