package com.africinvest.erp.service.impl.notification;

import com.africinvest.erp.converters.mappers.NotificationMapper;
import com.africinvest.erp.domain.chat.Member;
import com.africinvest.erp.domain.chat.Message;
import com.africinvest.erp.domain.forum.Comment;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.task.MessageNotification;
import com.africinvest.erp.domain.task.Notification;
import com.africinvest.erp.domain.task.TaskOpportunityNotification;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.userManagement.CompanyPortalUser;
import com.africinvest.erp.domain.userManagement.InvestorPortalUser;
import com.africinvest.erp.dto.commons.NotificationDto;
import com.africinvest.erp.dto.task.TaskOpportunityNotificationDto;
import com.africinvest.erp.enumerations.NotificationTaskTypeEnum;
import com.africinvest.erp.enumerations.QuestAppTypeEnum;
import com.africinvest.erp.exception.UserNotFoundException;
import com.africinvest.erp.repository.task.MessageNotificationRepository;
import com.africinvest.erp.repository.task.NotificationRepository;
import com.africinvest.erp.repository.task.TaskOpportunityNotificationRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.repository.userManagement.CompanyPortalUserRepository;
import com.africinvest.erp.repository.userManagement.InvestorPortalUserRepository;
import com.africinvest.erp.service.Commons.IPushNotificationService;
import com.africinvest.erp.service.notification.INotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.security.Principal;
import java.util.*;


@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements INotificationService {

  private static final int pageSize = 4;

  private final NotificationRepository notificationRepo;

  private final NotificationMapper notificationMapper;

  private final AIUserRepository aiuserRepository;

  private final InvestorPortalUserRepository investorPortalUserRepository;

  private final IPushNotificationService pushNotificationService;

  private final MessageNotificationRepository messageNotificationRepository;

  private final CompanyPortalUserRepository companyPortalUserRepository;

  private final TaskOpportunityNotificationRepository taskOpportunityNotificationRepository;

  @Override
  @Transactional
  public List<NotificationDto> getNotificationByUser(Principal principal)
      throws UserNotFoundException {
    List<NotificationDto> result = new ArrayList<>();
    List<Long> ids = new ArrayList<>();
    if (principal != null) {
      AIUser user = aiuserRepository.findByLogin(principal.getName());
      for (Notification notif : notificationRepo.findByUser(user)) {
        result.add(notificationMapper.notificationToNotificationDto(notif));
      }
      for (NotificationDto notif : result) {
        if (!notif.isOpened()) {
          ids.add(notif.getId());
        }
      }
      if (!ids.isEmpty()) {
        notificationRepo.updateNotification(ids);
      }
    } else {
      throw new UserNotFoundException();
    }
    return result;
  }

  @Override
  @Transactional
  public List<TaskOpportunityNotificationDto> getNotificationByUserPortal(Principal principal)
      throws UserNotFoundException {
    List<TaskOpportunityNotificationDto> notificationDtos;

    if (principal != null) {
      CompanyPortalUser user = companyPortalUserRepository.findByLogin(principal.getName());
      List<TaskOpportunityNotification> taskOpportunityNotifications = taskOpportunityNotificationRepository.findByUser(user);
      notificationDtos = taskOpportunityNotifications.stream()
          .map(notificationMapper::taskOpportunityNotificationToTaskOpportunityNotificationDto).toList();
      taskOpportunityNotifications.forEach(
          taskOpportunityNotification -> taskOpportunityNotificationRepository.updateStatus(taskOpportunityNotification.getId()));
    } else {
      throw new UserNotFoundException();
    }

    return notificationDtos;
  }

  @Override
  @Transactional
  public List<NotificationDto> getPartialNotificationByUser(Principal principal)
      throws UserNotFoundException {
    List<NotificationDto> result = new ArrayList<>();
    List<Long> ids = new ArrayList<>();
    if (principal != null) {
      AIUser user = aiuserRepository.findByLogin(principal.getName());
      for (Notification notif : notificationRepo.findByUserOrderByDateDesc(user,
          PageRequest.of(0, pageSize))) {
        result.add(notificationMapper.notificationToNotificationDto(notif));
      }
      for (NotificationDto notif : result) {
        if (!notif.isOpened()) {
          ids.add(notif.getId());
        }
      }
      if (!ids.isEmpty()) {
        notificationRepo.updateNotification(ids);
      }
    } else {
      throw new UserNotFoundException();
    }
    return result;
  }

  @Override
  public Map<String, Long> getNotificationByUserNumber(Principal principal)
      throws UserNotFoundException {
    HashMap<String, Long> notificationsSize = new HashMap<>();
    if (principal != null) {
      AIUser user = aiuserRepository.findByLogin(principal.getName());
      notificationsSize.put("size", notificationRepo.countByUser(user));
    } else {
      throw new UserNotFoundException();
    }
    return notificationsSize;
  }

  @Override
  public Long getNotificationByUserPortalNumber(Principal principal)
      throws UserNotFoundException {
    Long notificationsSize;
    if (principal != null) {
      CompanyPortalUser user = companyPortalUserRepository.findByLogin(principal.getName());
      notificationsSize = taskOpportunityNotificationRepository.countAllBySeenFalseAndUser(user);
    } else {
      throw new UserNotFoundException();
    }
    return notificationsSize;
  }

  @Override
  public void deleteNotification(Long id) {
    notificationRepo.deleteById(id);
  }

  @Override
  public void deleteNotificationByCompanyPortal(Long id) {
    taskOpportunityNotificationRepository.deleteById(id);
  }

  @Override
  public Long getUnseenNotificationsCount(Principal principal) {
    AIUser user = aiuserRepository.findByLogin(principal.getName());
    return notificationRepo.countAllBySeenFalseAndUser(user);
  }

  @Override
  @Transactional
  public void markAsSeen(Principal principal) {
    AIUser user = aiuserRepository.findByLogin(principal.getName());
    notificationRepo.markSeenByUser(user);
  }

  @Override
  public Long getUnseenMessagesCount(Principal principal) {
    AIUser user = aiuserRepository.findByLogin(principal.getName());
    return messageNotificationRepository.countAllBySeenFalseAndReceiverAndMessageNotNull(user);
  }


  @Override
  @Transactional
  public void markMessagesAsSeen(Principal principal) {
    AIUser user = aiuserRepository.findByLogin(principal.getName());
    messageNotificationRepository.markMessagesSeenByUser(user);
  }

  @Override
  @Transactional
  public List<NotificationDto> getPartialUnseenNotificationByUser(Principal principal)
      throws UserNotFoundException {
    List<NotificationDto> result = new ArrayList<>();
    List<Long> ids = new ArrayList<>();
    if (principal != null) {
      AIUser user = aiuserRepository.findByLogin(principal.getName());
      for (Notification notif : notificationRepo.findByUserAndSeenFalseOrderByDateDesc(user,
          PageRequest.of(0, pageSize))) {
        result.add(notificationMapper.notificationToNotificationDto(notif));
      }
      for (NotificationDto notif : result) {
        if (!notif.isOpened()) {
          ids.add(notif.getId());
        }
      }
      if (!ids.isEmpty()) {
        notificationRepo.updateNotification(ids);
      }
    } else {
      throw new UserNotFoundException();
    }
    return result;
  }

  @Override
  @Transactional(propagation = Propagation.REQUIRES_NEW)
  public void persistThenPush(Notification notification, String eventType) {
    this.notificationRepo.save(notification);
    this.pushNotificationService.pushToUserAfterTransactionCommit(notification.getUser().getId() + QuestAppTypeEnum.ERP.toString(),
        eventType,
        notification.getDescription());
  }


  @Override
  public void sendCommentNotification(Set<AIUser> receivers, Comment savedComment, String eventType,
      String message) {
    sendBlogCommentNotification(receivers, savedComment, eventType, message);

  }

  @Override
  public void sendMessageNotification(List<Member> receivers, Message savedMessage, String eventType,
      String message) {
    sendNotification(receivers, savedMessage, eventType, message);
  }

  private void sendNotification(List<Member> receivers, Message savedMessage, String eventType, String message) {
    List<MessageNotification> msgNotifications = new ArrayList<>();
    Set<AIUser> users = new HashSet<>();
    Investor investorMember = null;
    Set<InvestorPortalUser> investorPortalUsers = new HashSet<>();
    for (Member member : receivers) {
      if (member.getMember() instanceof AIUser aiUser) {
        users.add(aiUser);
      }
      if (member.getMember() instanceof Investor investor) {
        investorMember = investor;
        investorPortalUsers = investorPortalUserRepository.findAllByInvestor_id(investor.getId());
      }
    }
    for (AIUser aiUser : users) {
      msgNotifications.add(
          new MessageNotification(aiUser, NotificationTaskTypeEnum.CHAT_MESSAGE_NOTIFICATION,
              savedMessage));
      this.pushNotificationService.pushToUserAfterTransactionCommit(aiUser.getId() + QuestAppTypeEnum.ERP.toString(), eventType,
          message);
    }
    for (InvestorPortalUser investorPortalUser : investorPortalUsers) {
      msgNotifications.add(
          new MessageNotification(investorPortalUser, NotificationTaskTypeEnum.CHAT_MESSAGE_NOTIFICATION,
              savedMessage, investorMember));
      this.pushNotificationService.pushToUserAfterTransactionCommit(investorPortalUser.getId() + QuestAppTypeEnum.INVESTOR.toString(),
          eventType,
          message);
    }
    messageNotificationRepository.saveAll(msgNotifications);
  }


  private void sendBlogCommentNotification(Set<AIUser> receivers, Comment savedComment, String eventType, String message) {
    List<MessageNotification> msgNotifications = new ArrayList<>();
    for (AIUser receiver : receivers) {
      msgNotifications.add(
          new MessageNotification(receiver, NotificationTaskTypeEnum.COMMENT_FORUM_NOTIFICATION,
              savedComment));
      this.pushNotificationService.pushToUserAfterTransactionCommit(receiver.getId() + QuestAppTypeEnum.ERP.toString(), eventType,
          message);
    }
    messageNotificationRepository.saveAll(msgNotifications);
  }
}
