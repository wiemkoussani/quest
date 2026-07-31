package com.africinvest.erp.service.impl.complianceAlert;

import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.complianceAlert.AfricinvestEntityRuleAlertNotification;
import com.africinvest.erp.domain.complianceAlert.ComplianceAlert;
import com.africinvest.erp.domain.mailing.MailTemplate;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.enumerations.*;
import com.africinvest.erp.repository.commons.AfricinvestEntityRepository;
import com.africinvest.erp.repository.complianceAlert.AfricinvestEntityRuleAlertNotificationRepository;
import com.africinvest.erp.repository.complianceAlert.ComplianceAlertRepository;
import com.africinvest.erp.repository.mailing.MailTemplateRepository;
import com.africinvest.erp.service.Commons.IPushNotificationService;
import com.africinvest.erp.service.ComplianceAlert.IComplianceAlertNotificationReceiverService;
import com.africinvest.erp.service.ComplianceAlert.IComplianceAlertNotificationService;
import com.africinvest.erp.service.mailing.IMailingMergeTagsService;
import com.africinvest.utils.constants.TimeConstants;
import com.africinvest.utils.mailing.IMailSender;
import com.africinvest.utils.mailing.Mail;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
@RequiredArgsConstructor
public class AfricinvestEntityRuleAlertNotificationService implements
    IComplianceAlertNotificationService<AfricinvestEntity> {

  private final IComplianceAlertNotificationReceiverService alertNotificationReceiverService;
  private final AfricinvestEntityRuleAlertNotificationRepository notificationRepository;
  private final IMailSender mailSender;
  private final ComplianceAlertRepository complianceAlertRepository;
  private final MailTemplateRepository mailTemplateRepository;
  private final IMailingMergeTagsService mergeTagsService;
  private final IPushNotificationService pushNotificationService;
  private final AfricinvestEntityRepository africinvestEntityRepository;


  @Transactional
  public void addNotifications(ComplianceAlert complianceAlert, List<AfricinvestEntity> list,
      boolean add) {
    List<AfricinvestEntityRuleAlertNotification> notifications = new ArrayList<>();
    for (AfricinvestEntity entity : list) {
      AfricinvestEntity africinvestEntity = africinvestEntityRepository.findById(entity.getId()).orElse(null);
      if (africinvestEntity == null) {
        continue;
      }
      notifications.add(generateNotification(complianceAlert, entity, add));
    }
    notificationRepository.saveAll(notifications);
    Set<Long> ids = notifications.stream().map(AfricinvestEntityRuleAlertNotification::getReceiverIds).flatMap(Collection::stream)
        .collect(Collectors.toSet());
    for (Long id : ids) {
      this.pushNotificationService.pushToUserAfterTransactionCommit(id + QuestAppTypeEnum.ERP.toString(), "AlertNotification",
          "Alert Notification Received");
    }

  }

  @Override
  @Transactional
  public void notify(Long ComplianceAlertId, List<AfricinvestEntity> toBeAdded,
      List<AfricinvestEntity> toBeRemoved) {
    ComplianceAlert complianceAlert = complianceAlertRepository.findById(ComplianceAlertId).get();
    toBeAdded=toBeAdded.stream().map(africinvestEntity -> getManagedEntity(africinvestEntity.getId())).toList();
    toBeRemoved=toBeRemoved.stream().map(africinvestEntity -> getManagedEntity(africinvestEntity.getId())).toList();

    if (complianceAlert.getNotificationChannels().contains(ComplianceAlertAction.ALERT)) {
      addNotifications(complianceAlert, toBeAdded, true);
      addNotifications(complianceAlert, toBeRemoved, false);

    }
    if (complianceAlert.getNotificationChannels().contains(ComplianceAlertAction.EMAIL)) {
      if (inTimeRange(complianceAlert.getNotificationStartTime(),
          complianceAlert.getNotificationEndTime())) {
        System.out.println("INTIMERANGE");
        sendEmailNow(complianceAlert, toBeAdded, true);
        sendEmailNow(complianceAlert, toBeRemoved, false);

      } else {
        System.out.println("NOTINTIMERANGE");
        Long dayInMillis = TimeConstants.DAY;
        Long time = System.currentTimeMillis() % dayInMillis;
        Long timeStart = complianceAlert.getNotificationStartTime() % dayInMillis;
        Long delay = timeStart > time ? timeStart - time : timeStart + dayInMillis - time;
        sendEmailAfterDelay(complianceAlert, toBeAdded, true, delay);
        sendEmailAfterDelay(complianceAlert, toBeRemoved, false, delay);
      }
    }

  }

@Transactional
  public AfricinvestEntityRuleAlertNotification generateNotification(ComplianceAlert complianceAlert, AfricinvestEntity entity,
      boolean add) {
    complianceAlert = complianceAlertRepository.findById(complianceAlert.getId()).get();
    AfricinvestEntityRuleAlertNotification notification = new AfricinvestEntityRuleAlertNotification();
    notification.setAfricinvestEntity(entity);
    notification.setComplianceAlert(complianceAlert);
    notification.setAlertType(SpecificAlertTypeEnum.MANUAL);
    notification.setCreationDate(new Date());
    notification.setGenericType(GenericAlertTypeEnum.AFRICINVEST_RULE_ALERT);
    notification.setState(AlertStateEnum.UNREAD);
    notification.setStatus(AlertStatusEnum.UNSEEN);
    notification.setReceiverIds(
        alertNotificationReceiverService.getReceivers(
                complianceAlert.getAssignees(), complianceAlert.getAlertRoles(), entity)
            .stream().map(AIUser::getId).collect(Collectors.toSet()));

    String follows = add ? "verifies" : "no longer verifies";
    if (entity.getSummary() != null) {
      notification.setSubject("%s %s %s rule %s".formatted(entity.getSummary().getType(),
          entity.getSummary().getName(), follows, complianceAlert.getRule().getLabel()));
    }
    notification.setDescription("description");
    return notification;
  }

  @Transactional
  public AfricinvestEntity getManagedEntity(Long id) {
    return africinvestEntityRepository.findById(id)
            .orElseThrow();
  }
  @Override
  public void sendEmailNow(ComplianceAlert complianceAlert, List<AfricinvestEntity> list,
      boolean add) {
    for (AfricinvestEntity africinvestEntity : list) {
      sendEmailNow(complianceAlert, africinvestEntity, add);
    }

  }

  @Override
  public void removeNotificationsByEntityId(Long entityId) {
    notificationRepository.deleteAllByAfricinvestEntityId(entityId);
  }

  private void sendEmailNow(ComplianceAlert complianceAlert, AfricinvestEntity entity,
      boolean add) {
    MailTemplate template = mailTemplateRepository.findByRelatedToAndRelatedEvent(MailingTemplateRelatedToEnum.NOTIFICATION,
        MailTemplateRelatedEventEnum.COMPLIANCE_ALERT);
    String follows = add ? "verifies" : "no longer verifies";
    String message = "%s %s %s rule %s".formatted(entity.getSummary().getType(),
        entity.getSummary().getName(), follows, complianceAlert.getRule().getLabel());
    Map<String, String> extraParams = new HashMap<>();
    extraParams.put("message", message);
    String mailBody = template.getHtmlData();
    String mailBodyWithMergeTags = this.mergeTagsService.addMergeTagsWithExtraParams(mailBody, null, extraParams);
    Mail mail = new Mail();
    mail.setMailSubject("Compliance Alert");
    mail.setMailContent(mailBodyWithMergeTags);
    List<String> ownersEmails = alertNotificationReceiverService.getReceivers(
            complianceAlert.getAssignees(), complianceAlert.getAlertRoles(), entity)
        .stream().map(AIUser::getEmail).collect(Collectors.toList());
    mail.setMailCc(new String[]{});
    mailSender.sendMailFromClassToMany(ownersEmails.toArray(new String[ownersEmails.size()]), mail, this.getClass().getSimpleName());

  }

}
