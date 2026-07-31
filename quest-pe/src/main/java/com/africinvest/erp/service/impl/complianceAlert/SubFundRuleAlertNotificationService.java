package com.africinvest.erp.service.impl.complianceAlert;

import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.complianceAlert.ComplianceAlert;
import com.africinvest.erp.domain.complianceAlert.SubFundRuleAlertNotification;
import com.africinvest.erp.domain.fund.SubFund;
import com.africinvest.erp.domain.mailing.MailTemplate;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.enumerations.*;
import com.africinvest.erp.repository.complianceAlert.ComplianceAlertRepository;
import com.africinvest.erp.repository.complianceAlert.SubFundRuleAlertNotificationRepository;
import com.africinvest.erp.repository.fund.SubFundRepository;
import com.africinvest.erp.repository.mailing.MailTemplateRepository;
import com.africinvest.erp.service.Commons.IPushNotificationService;
import com.africinvest.erp.service.ComplianceAlert.IComplianceAlertNotificationReceiverService;
import com.africinvest.erp.service.ComplianceAlert.IComplianceAlertNotificationService;
import com.africinvest.erp.service.mailing.IMailingMergeTagsService;
import com.africinvest.utils.constants.TimeConstants;
import com.africinvest.utils.mailing.IMailSender;
import com.africinvest.utils.mailing.Mail;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SubFundRuleAlertNotificationService implements IComplianceAlertNotificationService<SubFund> {

    private final SubFundRuleAlertNotificationRepository notificationRepository;
    private final IComplianceAlertNotificationReceiverService alertNotificationReceiverService;
    private final SubFundRepository subFundRepository;
    private final ComplianceAlertRepository complianceAlertRepository;
    private final IMailSender mailSender;
    private final MailTemplateRepository mailTemplateRepository;
    private final IMailingMergeTagsService mergeTagsService;
    private final IPushNotificationService pushNotificationService;


    @Override
    @Transactional
    public void notify(Long complianceAlertId, List<SubFund> toBeAdded, List<SubFund> toBeRemoved) {
        ComplianceAlert complianceAlert = complianceAlertRepository.findById(complianceAlertId).get();
        toBeAdded=toBeAdded.stream().map(subFund -> getManagedEntity(subFund.getId())).toList();
        toBeRemoved=toBeRemoved.stream().map(subFund -> getManagedEntity(subFund.getId())).toList();
        if (complianceAlert.getNotificationChannels().contains(ComplianceAlertAction.ALERT)) {
            addNotifications(complianceAlert, toBeAdded, true);
            addNotifications(complianceAlert, toBeRemoved, false);

        }
        if (complianceAlert.getNotificationChannels().contains(ComplianceAlertAction.EMAIL)) {
            if (inTimeRange(complianceAlert.getNotificationStartTime(),
                    complianceAlert.getNotificationEndTime())) {
                sendEmailNow(complianceAlert, toBeAdded, true);
                sendEmailNow(complianceAlert, toBeRemoved, false);

            } else {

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
    public void addNotifications(ComplianceAlert complianceAlert, List<SubFund> list, boolean add) {

        List<SubFundRuleAlertNotification> notifications = new ArrayList<>();
        for (SubFund entity : list) {
            notifications.add(generateNotification(complianceAlert, entity, add));
        }
        notificationRepository.saveAll(notifications);
        Set<Long> ids = notifications.stream().map(SubFundRuleAlertNotification::getReceiverIds).flatMap(Collection::stream)
                .collect(Collectors.toSet());
        for (Long id : ids) {
            this.pushNotificationService.pushToUserAfterTransactionCommit(id + QuestAppTypeEnum.ERP.toString(), "AlertNotification",
                    "Alert Notification Received");
        }

    }

    private SubFundRuleAlertNotification generateNotification(ComplianceAlert complianceAlert, SubFund subFund, boolean add) {
        complianceAlert = complianceAlertRepository.findById(complianceAlert.getId()).get();
        subFund = subFundRepository.findById(subFund.getId()).get();
        SubFundRuleAlertNotification notification = new SubFundRuleAlertNotification();
        notification.setSubFund(subFund);
        notification.setComplianceAlert(complianceAlert);
        notification.setAlertType(SpecificAlertTypeEnum.MANUAL);
        notification.setCreationDate(new Date());
        notification.setGenericType(GenericAlertTypeEnum.SUBFUND_RULE_ALERT);
        notification.setState(AlertStateEnum.UNREAD);
        notification.setStatus(AlertStatusEnum.UNSEEN);
        String subFundName=subFund.getFund().getShortName()+"_"+ subFund.getReleaseYear();
        notification.setSubFundName(subFundName);
        notification.setReceiverIds(
                alertNotificationReceiverService.getReceivers(
                                complianceAlert.getAssignees(), complianceAlert.getAlertRoles(), subFund)
                        .stream().map(AIUser::getId).collect(Collectors.toSet()));

        System.out.println(complianceAlert.getRule());
        String follows = add ? "verifies" : "no longer verifies";
        notification.setSubject("SUBFUND %s %s rule %s".formatted(subFundName, follows,
                complianceAlert.getRule().getLabel()));
        notification.setDescription("description");
        return notification;
    }
    @Transactional
    public SubFund getManagedEntity(Long id) {
        return subFundRepository.findById(id)
                .orElseThrow();
    }


    @Override
    public void sendEmailNow(ComplianceAlert complianceAlert, List<SubFund> list,
                             boolean add) {
        for (SubFund subFund : list) {
            sendEmailNow(complianceAlert, subFund, add);
        }

    }

    @Override
    public void removeNotificationsByEntityId(Long entityId) {
        notificationRepository.deleteBySubFundId(entityId);
    }

    private void sendEmailNow(ComplianceAlert complianceAlert, SubFund entity,
                              boolean add) {
        MailTemplate template = mailTemplateRepository.findByRelatedToAndRelatedEvent(MailingTemplateRelatedToEnum.NOTIFICATION,
                MailTemplateRelatedEventEnum.COMPLIANCE_ALERT);
        Map<String, String> extraParams = new HashMap<>();
        String subFundName=entity.getFund().getShortName()+"_"+ entity.getReleaseYear();
        String follows = add ? "verifies" : "no longer verifies";
        String message = "SUFUND %s %s rule %s".formatted(
                subFundName, follows, complianceAlert.getRule().getLabel());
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
