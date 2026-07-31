package com.africinvest.erp.service.impl.complianceAlert;

import com.africinvest.erp.domain.complianceAlert.ComplianceAlert;
import com.africinvest.erp.domain.complianceAlert.DealRuleAlertNotification;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.fund.SubFund;
import com.africinvest.erp.domain.mailing.MailTemplate;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.enumerations.*;
import com.africinvest.erp.repository.complianceAlert.ComplianceAlertRepository;
import com.africinvest.erp.repository.complianceAlert.DealRuleAlertNotificationRepository;
import com.africinvest.erp.repository.deal.DealRepository;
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
public class DealRuleAlertNotificationService implements IComplianceAlertNotificationService<Deal> {

  private final DealRuleAlertNotificationRepository notificationRepository;
  private final IComplianceAlertNotificationReceiverService alertNotificationReceiverService;
  private final DealRepository dealRepository;
  private final ComplianceAlertRepository complianceAlertRepository;
  private final IMailSender mailSender;
  private final MailTemplateRepository mailTemplateRepository;
  private final IMailingMergeTagsService mergeTagsService;
  private final IPushNotificationService pushNotificationService;


  @Override
  @Transactional
  public void notify(Long ComplianceAlertId, List<Deal> toBeAdded, List<Deal> toBeRemoved) {
    ComplianceAlert complianceAlert = complianceAlertRepository.findById(ComplianceAlertId).get();
    toBeAdded=toBeAdded.stream().map(deal -> getManagedEntity(deal.getId())).toList();
    toBeRemoved=toBeRemoved.stream().map(deal -> getManagedEntity(deal.getId())).toList();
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
  public Deal getManagedEntity(Long id) {
    return dealRepository.findById(id)
            .orElseThrow();
  }

  @Transactional
  public void addNotifications(ComplianceAlert complianceAlert, List<Deal> list, boolean add) {

    List<DealRuleAlertNotification> notifications = new ArrayList<>();
    for (Deal entity : list) {
      notifications.add(generateNotification(complianceAlert, entity, add));
    }
    notificationRepository.saveAll(notifications);
    Set<Long> ids = notifications.stream().map(DealRuleAlertNotification::getReceiverIds).flatMap(Collection::stream)
        .collect(Collectors.toSet());
    for (Long id : ids) {
      this.pushNotificationService.pushToUserAfterTransactionCommit(id + QuestAppTypeEnum.ERP.toString(), "AlertNotification",
          "Alert Notification Received");
    }

  }

  private DealRuleAlertNotification generateNotification(ComplianceAlert complianceAlert, Deal deal, boolean add) {
    complianceAlert = complianceAlertRepository.findById(complianceAlert.getId()).get();
    deal = dealRepository.findById(deal.getId()).get();
    DealRuleAlertNotification notification = new DealRuleAlertNotification();
    notification.setDeal(deal);
    notification.setComplianceAlert(complianceAlert);
    notification.setAlertType(SpecificAlertTypeEnum.MANUAL);
    notification.setCreationDate(new Date());
    notification.setGenericType(GenericAlertTypeEnum.DEAL_RULE_ALERT);
    notification.setState(AlertStateEnum.UNREAD);
    notification.setStatus(AlertStatusEnum.UNSEEN);
    notification.setDealName(deal.getName());
    notification.setReceiverIds(
        alertNotificationReceiverService.getReceivers(
                complianceAlert.getAssignees(), complianceAlert.getAlertRoles(), deal)
            .stream().map(AIUser::getId).collect(Collectors.toSet()));

    System.out.println(complianceAlert.getRule());
    String follows = add ? "verifies" : "no longer verifies";
    notification.setSubject("DEAL %s %s rule %s".formatted(deal.getName(), follows,
        complianceAlert.getRule().getLabel()));
    notification.setDescription("description");
    return notification;
  }


  @Override
  public void sendEmailNow(ComplianceAlert complianceAlert, List<Deal> list,
      boolean add) {
    for (Deal deal : list) {
      sendEmailNow(complianceAlert, deal, add);
    }

  }

  @Override
  public void removeNotificationsByEntityId(Long entityId) {
    notificationRepository.deleteByDealId(entityId);
  }

  private void sendEmailNow(ComplianceAlert complianceAlert, Deal entity,
      boolean add) {
    MailTemplate template = mailTemplateRepository.findByRelatedToAndRelatedEvent(MailingTemplateRelatedToEnum.NOTIFICATION,
        MailTemplateRelatedEventEnum.COMPLIANCE_ALERT);
    Map<String, String> extraParams = new HashMap<>();
    String follows = add ? "verifies" : "no longer verifies";
    String message = "DEAL %s %s rule %s".formatted(
        entity.getName(), follows, complianceAlert.getRule().getLabel());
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
    System.out.println("SENDING EMAIL");
  }

}
