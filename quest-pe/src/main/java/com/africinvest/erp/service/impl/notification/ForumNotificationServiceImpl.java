package com.africinvest.erp.service.impl.notification;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.repository.task.MessageNotificationRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.service.notification.IForumNotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.security.Principal;

@Service
@RequiredArgsConstructor
public class ForumNotificationServiceImpl implements IForumNotificationService {
  private final MessageNotificationRepository messageNotificationRepository;

  private final AIUserRepository aiuserRepository;

  @Override
  public Long getCommentsForumCount(Principal principal) {
    AIUser user = aiuserRepository.findByLogin(principal.getName());
    return messageNotificationRepository.countAllBySeenFalseAndReceiverAndCommentNotNull(user);
  }

  @Override
  public Long getUserMentionsCount(Principal principal) {
    AIUser user = aiuserRepository.findByLogin(principal.getName());
    return messageNotificationRepository.countAllBySeenFalseAndReceiverAndCommentNotNull(user);
  }

}
