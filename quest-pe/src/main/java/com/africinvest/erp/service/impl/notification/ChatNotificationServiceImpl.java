package com.africinvest.erp.service.impl.notification;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.repository.task.MessageNotificationRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.service.notification.IChatNotificationService;
import java.security.Principal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ChatNotificationServiceImpl implements IChatNotificationService {

  private final MessageNotificationRepository messageNotificationRepository;

  private final AIUserRepository aiuserRepository;

  @Override
  public Long getUnseenChatMessagesCount(Principal principal) {
    return messageNotificationRepository.countUnseenChatMessagesByUserLogin(principal.getName());
  }

  @Override
  @Transactional
  public void markChatMessagesAsSeen(Principal principal) {
    AIUser user = aiuserRepository.findByLogin(principal.getName());
    messageNotificationRepository.markChatMessagesSeenByUser(user);
  }
}
