package com.africinvest.erp.service.notification;

import com.africinvest.erp.domain.chat.Member;
import com.africinvest.erp.domain.chat.Message;
import com.africinvest.erp.domain.forum.Comment;
import com.africinvest.erp.domain.task.Notification;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.commons.NotificationDto;
import com.africinvest.erp.dto.task.TaskOpportunityNotificationDto;
import com.africinvest.erp.exception.UserNotFoundException;

import jakarta.transaction.Transactional;
import java.security.Principal;
import java.util.List;
import java.util.Map;
import java.util.Set;

public interface INotificationService {

  public List<NotificationDto> getNotificationByUser(Principal principal)
      throws UserNotFoundException;

  List<TaskOpportunityNotificationDto> getNotificationByUserPortal(Principal principal)
      throws UserNotFoundException;

  public List<NotificationDto> getPartialNotificationByUser(Principal principal)
      throws UserNotFoundException;

  public Map<String, Long> getNotificationByUserNumber(Principal principal)
      throws UserNotFoundException;

  Long getNotificationByUserPortalNumber(Principal principal)
      throws UserNotFoundException;

  public void deleteNotification(Long id);

  void deleteNotificationByCompanyPortal(Long id);

  public Long getUnseenNotificationsCount(Principal principal);

  public void markAsSeen(Principal principal);

  Long getUnseenMessagesCount(Principal principal);

  @Transactional
  void markMessagesAsSeen(Principal principal);

  public List<NotificationDto> getPartialUnseenNotificationByUser(Principal principal)
      throws UserNotFoundException;

  void persistThenPush(Notification notification, String eventType);


  void sendCommentNotification(Set<AIUser> receivers, Comment savedComment, String eventType,
      String message);

  void sendMessageNotification(List<Member> receivers, Message savedMessage, String eventType,
      String message);
}
