package com.africinvest.erp.service.notification;

import jakarta.transaction.Transactional;
import java.security.Principal;

public interface IChatNotificationService {

  Long getUnseenChatMessagesCount(Principal principal);

  @Transactional
  void markChatMessagesAsSeen(Principal principal);
}
