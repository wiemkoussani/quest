package com.africinvest.erp.service.impl.Commons;

import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.company.Alert;
import com.africinvest.erp.domain.company.AlertNotification;
import com.africinvest.erp.domain.company.ManualAlertNotification;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.DynamicDealTeam;
import com.africinvest.erp.domain.fund.DynamicFundTeam;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.receivable.ManualReceivableNotification;
import com.africinvest.erp.domain.receivable.Receivable;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.TeamMemberInstance;
import com.africinvest.erp.enumerations.*;
import com.africinvest.erp.repository.company.AlertRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.deal.DynamicDealTeamRepository;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@SuppressWarnings("unused")
@Service
@RequiredArgsConstructor
public class AlertNotificationService {

  private final DealRepository dealRepository;

  private final AlertRepository alertRepository;

  private final DynamicDealTeamRepository dynamicDealTeamRepository;

  private final FundRepository fundRepository;

  private final AIUserRepository aiUserRepository;

  @Transactional
  public List<AlertNotification> toManualAlertNotification(Alert alert) {
    List<AlertNotification> notifications = new ArrayList<>();
    List<AIUser> validators = new ArrayList<>(extractUsersFromAlertAssignees(alert));
    validators.forEach(validator -> {
      ManualAlertNotification notif = extractManualAlertNotification(alert);
      notif.setValidator(validator);
      notifications.add(notif);
    });

    return notifications;
  }

  private ManualAlertNotification extractManualAlertNotification(Alert alert) {
    ManualAlertNotification notif = new ManualAlertNotification();
    Alert alertDom = alertRepository.findAlertById(alert.getId());
    String subject = "Reminder for " + alert.getType().getValue() + " in relation with "
        + this.getAENames(alertDom.getRelatedTo());
    notif.setSubject(subject);
    notif.setStatus(AlertStatusEnum.UNSEEN);
    notif.setState(AlertStateEnum.UNREAD);
    notif.setDescription(alert.getDescription());
    notif.setCreationDate(new Date());
    notif.setAlertType(SpecificAlertTypeEnum.MANUAL);
    notif.setGenericType(GenericAlertTypeEnum.ALERT);
    notif.setAlert(alert);
    return notif;
  }

  private String getAENames(Set<AfricinvestEntity> entities) {
    List<String> names = entities.stream().map(ae -> ae.getSummary().getName())
        .collect(Collectors.toList());
    String result = names.stream()
        .reduce("", (partialString, element) -> partialString + ", " + element);
    return result.substring(1, result.length());
  }

  private Set<AIUser> extractUsersFromDealTeam(DynamicDealTeam dealTeam) {
    return dealTeam.getTeamMembers().stream().map(TeamMemberInstance::getConcreteUser)
        .collect(Collectors.toSet());
  }

  private Set<AIUser> extractUsersFromFundTeam(DynamicFundTeam fundTeam) {
    return fundTeam.getTeamMembers().stream().map(TeamMemberInstance::getConcreteUser)
        .collect(Collectors.toSet());
  }

  private Set<AIUser> extractUsersFromAlertAssignees(Alert alert) {
    Alert alertdom = alertRepository.findAlertById(alert.getId());
    Set<AIUser> result = new HashSet<>();
    result.addAll(alertdom.getAssignees().stream()
        .filter(assignee -> assignee.getType().equals(AssigneeTypeEnum.DEAL_TEAM))
            .filter(assignee -> assignee.getAssignee() != null)
            .filter(assignee -> assignee.getAssignee().getId() != null)
        .map(assignee -> {
          Deal deal = dealRepository.findById(assignee.getDeal().getId()).orElse(null);
          DynamicDealTeam dealTeam = dynamicDealTeamRepository.findByDealId(deal.getId());
          Set<AIUser> dealTeams = extractUsersFromDealTeam(dealTeam);
          dealTeams.addAll(deal.getDealOwners());
          return dealTeams;
        })
        .flatMap(Set::stream)
        .collect(Collectors.toSet()));
    result.addAll(alertdom.getAssignees().stream()
        .filter(assignee -> assignee.getType().equals(AssigneeTypeEnum.FUND_TEAM))
        .map(assignee -> {
          Fund fund = fundRepository.findById(assignee.getAssignee().getId()).orElse(null);
          Set<AIUser> fundTeams = extractUsersFromFundTeam(fund.getDynamicTeam());
          fundTeams.addAll(fund.getFundOwners());
          return fundTeams;
        })
        .flatMap(Set::stream)
        .collect(Collectors.toSet()));
    alertdom.getAssignees().stream()
        .filter(assignee -> assignee.getType().equals(AssigneeTypeEnum.USER))
            .filter(assignee -> assignee.getAssignee() != null)
            .filter(assignee -> assignee.getAssignee().getId() != null)
        .forEach(assignee -> {
          result.add(aiUserRepository.findById(assignee.getAssignee().getId()).orElse(null));
        });
    return result;

  }

  @Transactional
  public List<AlertNotification> toManualReceivableNotification(Receivable receivable) {
    List<AlertNotification> notifications = new ArrayList<>();

    Deal deal = getRelatedDeal(receivable);
    if (deal != null && deal.getDynamicDealTeam() != null) {
      DynamicDealTeam team = deal.getDynamicDealTeam();
      List<AIUser> validators = new ArrayList<>(extractUsersFromDealTeam(team));
      validators.forEach(validator -> {
        ManualReceivableNotification notif = extractManualReceivableNotification(receivable);
        notif.setValidator(validator);
        notifications.add(notif);
      });
    } else {
      Fund fund = null;
      if (receivable.isPayable()) {
        fund = fundRepository.getById(receivable.getPayer().getId());
      } else {
        fund = fundRepository.getById(receivable.getBeneficiary().getId());
      }
      if (fund != null && fund.getDynamicTeam() != null) {
        DynamicFundTeam team = fund.getDynamicTeam();
        List<AIUser> validators = new ArrayList<>(extractUsersFromFundTeam(team));
        validators.forEach(validator -> {
          ManualReceivableNotification notif = extractManualReceivableNotification(receivable);
          notif.setValidator(validator);
          notifications.add(notif);
        });
      }
    }
    return notifications;
  }

  private Deal getRelatedDeal(Receivable receivable) {
    Deal deal;
    if (receivable.isPayable()) {
      deal = dealRepository.findDealByFundIdAndCompanyId(receivable.getPayer().getId(),
          receivable.getBeneficiary().getId());
    } else {
      deal = dealRepository.findDealByFundIdAndCompanyId(receivable.getBeneficiary().getId(),
          receivable.getPayer().getId());
    }
    return deal;
  }

  @Transactional
  public ManualReceivableNotification extractManualReceivableNotification(Receivable receivable) {
    String receivableReceiver = "";
    String receivableSender = "";

    if (receivable.isPayable()) {
      receivableReceiver = receivable.getBeneficiary().getSummary().getName();
      receivableSender = receivable.getPayer().getSummary().getName();
    } else {
      receivableSender = receivable.getBeneficiary().getSummary().getName();
      receivableReceiver = receivable.getPayer().getSummary().getName();
    }
    ManualReceivableNotification notif = new ManualReceivableNotification();
    String subject = "Reminder on " + receivable.getType().getValue() + " receivable from "
        + receivableSender + "  " + receivableReceiver;
    notif.setSubject(subject);
    notif.setStatus(AlertStatusEnum.UNSEEN);
    notif.setState(AlertStateEnum.UNREAD);
    notif.setDescription(receivable.getDescription());
    notif.setCreationDate(new Date());
    notif.setAlertType(SpecificAlertTypeEnum.MANUAL);
    notif.setGenericType(GenericAlertTypeEnum.RECEIVABLE);
    notif.setReceivable(receivable);
    return notif;
  }

}
