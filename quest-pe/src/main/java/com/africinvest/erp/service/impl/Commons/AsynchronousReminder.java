package com.africinvest.erp.service.impl.Commons;

import com.africinvest.erp.domain.committee.ActionFollowUp;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.commons.AlertAssignee;
import com.africinvest.erp.domain.commons.DynamicTeam;
import com.africinvest.erp.domain.company.Alert;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.DynamicDealTeam;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.mailing.MailTemplate;
import com.africinvest.erp.domain.quartzMail.MailTask;
import com.africinvest.erp.domain.receivable.Receivable;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.TeamMemberInstance;
import com.africinvest.erp.dto.commons.ICalItems;
import com.africinvest.erp.enumerations.AssigneeTypeEnum;
import com.africinvest.erp.enumerations.MailReceiverType;
import com.africinvest.erp.enumerations.MailTemplateRelatedEventEnum;
import com.africinvest.erp.enumerations.MailingTemplateRelatedToEnum;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.deal.DynamicDealTeamRepository;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.mailing.MailTemplateRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.service.Commons.IAsynchronousReminderService;
import com.africinvest.erp.service.mailing.IMailingMergeTagsService;
import com.africinvest.erp.service.quartzMail.IMailObjectAssociatorService;
import com.africinvest.utils.mailing.IMailSender;
import com.africinvest.utils.mailing.Mail;
import java.io.File;
import java.util.*;
import java.util.stream.Collectors;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AsynchronousReminder implements IAsynchronousReminderService {

  private static final long HALF_HOUR_MILLS = 30 * 60 * 1000;

  private final IMailSender mailSender;

  private final AIUserRepository aiuserRepository;

  private final DealRepository dealRepository;

  private final DynamicDealTeamRepository dynamicDealTeamRepository;

  private final FundRepository fundRepository;

  private final IMailObjectAssociatorService mailObjectAssociator;
  private final MailTemplateRepository mailTemplateRepository;
  private final IMailingMergeTagsService mergeTagsService;

  @Value("${application.eventLocation}")
  private String eventLocation;

  @Transactional
  @Override
  public void sendReceivableReminderMail(
      String senderName, String lenderName, Set<String> teamEmails, String combinationName, AIUser organizer, Receivable receivable,
      boolean... isCancelEmail) {
    MailTemplate template = mailTemplateRepository.findByRelatedToAndRelatedEvent(MailingTemplateRelatedToEnum.NOTIFICATION,
        MailTemplateRelatedEventEnum.RECEIVABLE_REMINDER);
    String invoiceType = receivable.isPayable() ? "Payable" : "Receivable";
    String subject =
        "Alert on "
            + receivable.getType().getValue()
            + " " + invoiceType + " from "
            + senderName
            + "  "
            + lenderName;
    List<String> dealTeamMembersEmails = new ArrayList<>(teamEmails);
    List<AIUser> backOfficeUsers = aiuserRepository.findByBackOfficeTrue();
    String[] backOfficeMails = new String[backOfficeUsers.size()];
    for (int i = 0; i < backOfficeUsers.size(); i++) {
      backOfficeMails[i] = backOfficeUsers.get(i).getEmail();
    }
    Map<String, String> extraParams = new HashMap<>();
    extraParams.put("name", combinationName);
    String mailBody = template.getHtmlData();
    String mailBodyWithMergeTags = this.mergeTagsService.addMergeTagsWithExtraParams(mailBody, receivable, extraParams);
    Mail mail = new Mail();
    mail.setContentType("text/calendar; charset=\"utf-8\"; method=REQUEST");

    mail.setMailSubject(subject);
    mail.setMailContent(mailBodyWithMergeTags);
    mail.setMailCc(backOfficeMails);
    ICalItems item = new ICalItems();
    if (receivable.getPaymentDate() != null) {
      item.setStartDate(new Date(receivable.getPaymentDate().getTime()));
      item.setEndDate(new Date(receivable.getPaymentDate().getTime() + HALF_HOUR_MILLS));
    }
    item.setOrganizer(organizer.getEmail());
    item.setLocation(eventLocation);
    item.setSubject(subject);
    item.setDescription(mailBodyWithMergeTags);
    if (receivable.getDescription() != null) {
      item.setDescription(receivable.getDescription());
    } else {
      item.setDescription("This is a receivable reminder!");
    }
    for (String attendee : dealTeamMembersEmails) {
      item.getAttendees().add(attendee);
    }
    if (receivable.getCalendarEventUID() != null) {
      item.setUid(receivable.getCalendarEventUID());
    }
    if (receivable.getCalendarEventSequence() != null) {
      item.setSequence(receivable.getCalendarEventSequence());
    }
    if (isCancelEmail.length > 0 && isCancelEmail[0]) {
      item.setCancelled(true);
    }
    File file = mailSender.constructICalFile(item);
    mail.setAttachementFile(file);
    mailSender.sendMailFromClassToMany(
        dealTeamMembersEmails.toArray(new String[dealTeamMembersEmails.size()]),
        mail,
        this.getClass().getSimpleName());
  }

  @Transactional
  @Override
  public void sendAlertReminderMail(AIUser organizer, Alert alert, boolean... isCancelEmail) {
    String subject =
        "Alert for "
            + alert.getType().getValue()
            + " in relation with "
            + getAENames(alert.getRelatedTo());
    MailTemplate template = mailTemplateRepository.findByRelatedToAndRelatedEvent(MailingTemplateRelatedToEnum.NOTIFICATION,
        MailTemplateRelatedEventEnum.ALERT_REMINDER);
    List<String> teamMembersEmails =
        new ArrayList<>(extractEmailsFromAssignees(alert.getAssignees()));
    String mailBody = template.getHtmlData();
    String mailBodyWithMergeTags = this.mergeTagsService.addMergeTags(mailBody, alert);
    Mail mail = new Mail();
    mail.setContentType("application/ics; charset=\"utf-8\"; method=REQUEST");
    mail.setMailSubject(subject);
    mail.setMailContent(mailBodyWithMergeTags);
    ICalItems item = new ICalItems();
    item.setStartDate(alert.getStartDate());
    if (alert.getStartDate() != null) {
      item.setEndDate(new Date(alert.getStartDate().getTime() + HALF_HOUR_MILLS));
    }

    item.setOrganizer(organizer.getEmail());
    item.setLocation(eventLocation);
    item.setSubject(subject);
    item.setDescription(mailBodyWithMergeTags);
    if (alert.getReminderBefore() != null) {
      item.setReminderAfter(alert.getReminderBefore() * -1);
    } else {
      item.setReminderAfter(0);
    }
    if (alert.getDescription() != null) {
      item.setDescription(alert.getDescription());
    } else {
      item.setDescription("This is an alert reminder!");
    }
    for (String attendee : teamMembersEmails) {
      item.getAttendees().add(attendee);
    }
    if (alert.getCalendarEventUID() != null) {
      item.setUid(alert.getCalendarEventUID());
    }
    if (alert.getCalendarEventSequence() != null) {
      item.setSequence(alert.getCalendarEventSequence());
    }
    if (isCancelEmail.length > 0 && isCancelEmail[0]) {
      item.setCancelled(true);
    }
    File file = mailSender.constructICalFile(item);
    mail.setAttachementFile(file);
    mailSender.sendMailFromClassToMany(
        teamMembersEmails.toArray(new String[teamMembersEmails.size()]),
        mail,
        this.getClass().getSimpleName());
  }

  @Transactional
  @Override
  public void sendFollowUpDecisionReminderMail(
      ActionFollowUp actionFollowUp, AIUser organizer, List<AIUser> owners) {
    MailTemplate template = mailTemplateRepository.findByRelatedToAndRelatedEvent(MailingTemplateRelatedToEnum.NOTIFICATION,
        MailTemplateRelatedEventEnum.FOLLOW_UP_ALERT);
    // find from repo
    List<Long> userIds = owners.stream().map(AfricinvestEntity::getId).collect(Collectors.toList());
    List<AIUser> ownersDom = aiuserRepository.findByIdIn(userIds);
    List<String> ownersEmails;
    ownersEmails = ownersDom.stream().map(AIUser::getEmail).collect(Collectors.toList());
    String mailBody = template.getHtmlData();
    String mailBodyWithMergeTags = this.mergeTagsService.addMergeTags(mailBody, actionFollowUp);
    Mail mail = new Mail();
    mail.setMailSubject("Decision Alert");
    mail.setMailContent(mailBodyWithMergeTags);
    mail.setMailCc(new String[]{});
    ICalItems item = new ICalItems();
    Date date =
        actionFollowUp.getUpdatedDeadline() != null
            ? actionFollowUp.getUpdatedDeadline()
            : actionFollowUp.getInitialDeadline();
    item.setStartDate(date);
    if (date != null) {
      item.setEndDate(new Date(date.getTime() + HALF_HOUR_MILLS));
    }
    item.setOrganizer(organizer.getEmail());
    item.setSubject("Follow Up Alert");
    item.setDescription(mailBodyWithMergeTags);
    if (actionFollowUp.getReminderBefore() != null) {
      item.setReminderAfter(actionFollowUp.getReminderBefore() * -1);
    } else {
      item.setReminderAfter(0);
    }
    item.setDescription("This is an alert reminder!");
    ownersEmails.stream().map(attendee -> item.getAttendees().add(attendee));
    List<MailTask> mailTasks =
        mailSender.sendMailFromClassToMany(
            ownersEmails.toArray(new String[ownersEmails.size()]),
            mail,
            this.getClass().getSimpleName());
    mailObjectAssociator.associateMailObjectToMailReceiverList(
        mailTasks, organizer.getId(), MailReceiverType.AI_USER.getValue());
  }

  @Override
  public Set<String> extractEmailsListFromTeam(DynamicTeam team) {
    Set<String> result = new HashSet<>();
    if (team != null) {
      for (TeamMemberInstance instance : team.getTeamMembers()) {
        result.add(instance.getConcreteUser().getEmail());
      }
    }
    return result;
  }

  private Set<String> extractEmailsFromAssignees(List<AlertAssignee> assignees) {
    Set<String> result = new HashSet<>();
    result.addAll(
        assignees.stream()
            .filter(assignee -> assignee.getType().equals(AssigneeTypeEnum.DEAL_TEAM))
            .map(
                assignee -> {
                  Deal deal = dealRepository.findById(assignee.getDeal().getId()).orElse(null);
                  DynamicDealTeam dealTeam = dynamicDealTeamRepository.findByDealId(deal.getId());
                  Set<String> dealTeams = extractEmailsListFromTeam(dealTeam);
                  dealTeams.addAll(deal.getDealOwners().stream().map(AIUser::getEmail).toList());
                  return dealTeams;
                })
            .flatMap(Set::stream)
            .collect(Collectors.toSet()));
    result.addAll(
        assignees.stream()
            .filter(assignee -> assignee.getType().equals(AssigneeTypeEnum.FUND_TEAM))
            .map(
                assignee -> {
                  Fund fund = fundRepository.findById(assignee.getAssignee().getId()).orElse(null);
                  Set<String> fundTeams = extractEmailsListFromTeam(fund.getDynamicTeam());
                  fundTeams.addAll(fund.getFundOwners().stream().map(AIUser::getEmail).collect(Collectors.toSet()));
                  return fundTeams;
                })
            .flatMap(Set::stream)
            .collect(Collectors.toSet()));
    result.addAll(
        assignees.stream()
            .filter(assignee -> assignee.getType().equals(AssigneeTypeEnum.USER))
            .map(
                assignee -> {
                  AIUser user =
                      aiuserRepository.findById(assignee.getAssignee().getId()).orElse(null);
                  return user.getEmail();
                })
            .collect(Collectors.toSet()));
    return result;
  }

  private String getAENames(Set<AfricinvestEntity> entities) {
    List<String> names =
        entities.stream().map(ae -> ae.getSummary().getName()).collect(Collectors.toList());
    String result =
        names.stream().reduce("", (partialString, element) -> partialString + ", " + element);
    return result.substring(1, result.length());
  }
}
