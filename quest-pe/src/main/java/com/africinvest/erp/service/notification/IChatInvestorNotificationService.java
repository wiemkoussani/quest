package com.africinvest.erp.service.notification;

import jakarta.transaction.Transactional;
import java.security.Principal;

public interface IChatInvestorNotificationService {

  Long getUnseenChatMessagesCount(Principal principal);

  @Transactional
  void markChatMessagesAsSeen(Principal principal);
}
