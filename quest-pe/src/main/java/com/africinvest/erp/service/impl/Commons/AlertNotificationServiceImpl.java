package com.africinvest.erp.service.impl.Commons;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.AfricinvestEntityMapper;
import com.africinvest.erp.converters.mappers.AlertNotificationMapper;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.company.Alert;
import com.africinvest.erp.domain.company.AlertNotification;
import com.africinvest.erp.domain.company.ManualAlertNotification;
import com.africinvest.erp.domain.complianceAlert.AfricinvestEntityRuleAlertNotification;
import com.africinvest.erp.domain.complianceAlert.DealRuleAlertNotification;
import com.africinvest.erp.domain.complianceAlert.SubFundRuleAlertNotification;
import com.africinvest.erp.domain.receivable.ManualReceivableNotification;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.commons.AlertNotificationRetrievalDependencies;
import com.africinvest.erp.dto.company.AlertNotificationDto;
import com.africinvest.erp.dto.task.TaskRelatedEntityDto;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.AlertStateEnum;
import com.africinvest.erp.enumerations.AlertStatusEnum;
import com.africinvest.erp.enumerations.GenericAlertTypeEnum;
import com.africinvest.erp.repository.commons.AfricinvestEntityRepository;
import com.africinvest.erp.repository.company.AlertNotificationRepository;
import com.africinvest.erp.repository.company.AlertRepository;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.company.ManualAlertNotificationRepository;
import com.africinvest.erp.repository.complianceAlert.AfricinvestEntityRuleAlertNotificationRepository;
import com.africinvest.erp.repository.complianceAlert.DealRuleAlertNotificationRepository;
import com.africinvest.erp.repository.complianceAlert.SubFundRuleAlertNotificationRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.receivable.ManualReceivableNotificationRepository;
import com.africinvest.erp.service.Commons.IAlertNotificationService;
import com.africinvest.erp.service.Commons.IEmailService;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ForkJoinPool;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Comparator;

@Service
@RequiredArgsConstructor
public class AlertNotificationServiceImpl implements IAlertNotificationService {

  private static final int PAGE_SIZE = 5;
  private final SessionBean sessionBean;
  private final ManualAlertNotificationRepository manualAlertNotificationRepository;
  private final AlertNotificationRepository alertNotificationRepository;
  private final AlertRepository alertRepository;
  private final IEmailService emailService;
  private final DealRepository dealRepository;
  private final ManualReceivableNotificationRepository manualReceivableNotificationRepository;
  private final CompanyRepository companyRepository;
  private final AfricinvestEntityRuleAlertNotificationRepository africinvestEntityRuleAlertNotificationRepository;
  private final SubFundRuleAlertNotificationRepository subFundRuleAlertNotificationRepository;
  private final DealRuleAlertNotificationRepository dealRuleAlertNotificationRepository;
  private final AlertNotificationMapper alertNotificationMapper;
  private final AfricinvestEntityMapper africinvestEntityMapper;
  private final AfricinvestEntityRepository africinvestEntityRepository;

  @Override
  @Transactional
  public List<AlertNotificationDto> getAllNotifications(AlertStateEnum state, int page) {
    AIUser currentUser = sessionBean.getUser();

    List<AlertNotification> retrievedNotifications =getAllNotificationsByUser(
            new AlertNotificationRetrievalDependencies(
                    GenericAlertTypeEnum.ALL,
                    currentUser,
                    state,
                    page
            )
    );
    return retrievedNotifications
        .stream()
        .map(this::toAlertNotificationDto)
        .collect(Collectors.toList());
  }


  @Override
  @Transactional
  public List<AlertNotification> getAllNotificationsByUser(
          AlertNotificationRetrievalDependencies dependencies) {
    if(AlertStateEnum.ALL.equals(dependencies.getState()))
    {
      return alertNotificationRepository.findAllNotificationsForUser(
              dependencies.getCurrentUser().getId(),PageRequest.of(dependencies.getPage() - 1, PAGE_SIZE)).getContent();
    }
    else
    {
      return alertNotificationRepository.findAllNotificationsForUserByState(
              dependencies.getCurrentUser().getId(),dependencies.getState(),PageRequest.of(dependencies.getPage() - 1, PAGE_SIZE)).getContent();
    }

  }

  @Override
  @Transactional
  public AlertNotificationDto getNotificationDetails(Long alertId, GenericAlertTypeEnum alertType) {
    AlertNotificationDto detailsDto = new AlertNotificationDto();
    switch (alertType) {
      case ALERT:
        ManualAlertNotification notification = manualAlertNotificationRepository.findByNotifId(
            alertId);
        detailsDto = alertNotificationMapper.manualAlertNotificationToManualAlertNotificationDto(
            notification);
        break;
      case RECEIVABLE:
        ManualReceivableNotification receivableNotif = manualReceivableNotificationRepository.findByNotifId(
            alertId);
        detailsDto = alertNotificationMapper.manualReceivableNotificationToManualReceivableNotificationDto(
            receivableNotif);
        break;
      case AFRICINVEST_RULE_ALERT:
        AfricinvestEntityRuleAlertNotification ruleAlertNotif = africinvestEntityRuleAlertNotificationRepository.findByNotifId(
            alertId);
        detailsDto = alertNotificationMapper.alertNotificationToAfricinvestEntityRuleAlertNotificationDto(
            ruleAlertNotif);

        break;
      case SUBFUND_RULE_ALERT:
        SubFundRuleAlertNotification subFundRuleAlertNotif = subFundRuleAlertNotificationRepository.findByNotifId(
                alertId);
        detailsDto = alertNotificationMapper.alertNotificationToSubFundRuleAlertNotificationDto(
                subFundRuleAlertNotif);
        break;
      default:
        break;
    }
    return detailsDto;
  }

  @Override
  @Transactional
  public void markAsReadAndSeen(Long notificationId) {
    AlertNotification notification = alertNotificationRepository.findById(notificationId)
        .orElse(null);
    if (notification != null) {
      notification.setStatus(AlertStatusEnum.SEEN);
      notification.setState(AlertStateEnum.READ);
      alertNotificationRepository.save(notification);
    }
  }

  @Override
  public void changeNotificationState(Long notificationId, AlertStateEnum alertState) {
    AlertNotification notification = alertNotificationRepository.findById(notificationId)
        .orElse(null);
    if (notification != null) {
      notification.setState(alertState);
      alertNotificationRepository.save(notification);
    }
  }

  @Override
  public void changeNotificationStatus(Long notificationId, AlertStatusEnum alertStatus) {
    AlertNotification notification = alertNotificationRepository.findById(notificationId)
        .orElse(null);
    if (notification != null) {
      notification.setStatus(alertStatus);
      alertNotificationRepository.save(notification);
    }
  }


  @Transactional
  public AlertNotificationDto toAlertNotificationDto(AlertNotification notification) {
    AlertNotificationDto dto = new AlertNotificationDto();
    if (notification.getId() != null) {
      dto.setId(notification.getId());
    }
    if (notification.getSubject() != null) {
      dto.setSubject(notification.getSubject());
    }
    if (notification.getDescription() != null) {
      dto.setDescription(notification.getDescription());
    }
    if (notification.getCreationDate() != null) {
      dto.setCreationDate(notification.getCreationDate());
    }
    if (notification.getAlertType() != null) {
      dto.setAlertType(notification.getAlertType());
    }
    if (notification.getStatus() != null) {
      dto.setStatus(notification.getStatus());
    }
    if (notification.getState() != null) {
      dto.setState(notification.getState());
    }
    if (notification.getGenericType() != null) {
      dto.setGenericType(notification.getGenericType());
    }
    dto.setRelatedTo(getRelatedToByNotificationType(notification));
    dto.setDueDate(getDueDateByNotificationType(notification));
    dto.setTitle(getTitleByNotificationType(notification));
    return dto;
  }

  private Date getDueDateByNotificationType(AlertNotification notification) {
    if (notification instanceof ManualAlertNotification manualAlertNotification) {
      return manualAlertNotification.getAlert().getStartDate();
    } else if (notification instanceof ManualReceivableNotification manualReceivableNotification) {
      return manualReceivableNotification.getReceivable().getPaymentDate();
    } else {
      return null;
    }
  }

  private String getTitleByNotificationType(AlertNotification notification) {
    if (notification instanceof ManualReceivableNotification manualReceivableNotification) {
      return manualReceivableNotification.getReceivable().isPayable() ? "Payable" : "Receivable";
    } else {
      return null;
    }
  }

  @Transactional
  public List<TaskRelatedEntityDto> getRelatedToByNotificationType(
      AlertNotification notification) {
    List<TaskRelatedEntityDto> relatedTo = new ArrayList<>();
    if (notification instanceof ManualAlertNotification manualAlertNotification) {
      Alert alert = alertRepository.findAlertById(manualAlertNotification.getAlert().getId());
      relatedTo.addAll(alert.getRelatedTo().stream()
          .map(ae -> new TaskRelatedEntityDto(
              africinvestEntityMapper.africinvestEntityToAfricinvestEntityDtowithNoExtraDetails(
                  ae)))
          .collect(Collectors.toList()));
    }
    if (notification instanceof ManualReceivableNotification manualReceivableNotification) {
      AfricinvestEntity receiver = null;
      AfricinvestEntity payer = null;
      if (manualReceivableNotification.getReceivable().isPayable()) {
        receiver = manualReceivableNotification.getReceivable().getBeneficiary();
        payer = manualReceivableNotification.getReceivable().getPayer();
      } else {
        payer = manualReceivableNotification.getReceivable().getBeneficiary();
        receiver = manualReceivableNotification.getReceivable().getPayer();
      }

      relatedTo.add(new TaskRelatedEntityDto(
          africinvestEntityMapper.africinvestEntityToAfricinvestEntityDtowithNoExtraDetails(
              africinvestEntityRepository.findById(receiver.getId()).orElse(null))));
      relatedTo.add(new TaskRelatedEntityDto(
          africinvestEntityMapper.africinvestEntityToAfricinvestEntityDtowithNoExtraDetails(
              africinvestEntityRepository.findById(payer.getId()).orElse(null))));
    }
    if (notification instanceof AfricinvestEntityRuleAlertNotification africinvestEntityRuleAlertNotification) {
      relatedTo.add(new TaskRelatedEntityDto(
          africinvestEntityMapper.africinvestEntityToAfricinvestEntityDtowithNoExtraDetails(
              africinvestEntityRuleAlertNotification.getAfricinvestEntity())));
      TaskRelatedEntityDto rule = new TaskRelatedEntityDto();
      rule.setType(AfricinvestEntityEnumType.OTHER);
      rule.setName(
          africinvestEntityRuleAlertNotification.getComplianceAlert().getRule().getLabel());
      relatedTo.add(rule);
    }
    if (notification instanceof DealRuleAlertNotification dealRuleAlertNotification) {
      TaskRelatedEntityDto deal = new TaskRelatedEntityDto();
      deal.setName(dealRuleAlertNotification.getDealName());
      deal.setType(AfricinvestEntityEnumType.DEAL);
      relatedTo.add(deal);
      TaskRelatedEntityDto rule = new TaskRelatedEntityDto();
      rule.setType(AfricinvestEntityEnumType.OTHER);
      rule.setName(dealRuleAlertNotification.getComplianceAlert().getRule().getLabel());
      relatedTo.add(rule);
    }
    if (notification instanceof SubFundRuleAlertNotification subFundRuleAlertNotification) {
      String subfundName = String.valueOf(subFundRuleAlertNotification.getSubFundName());
      relatedTo.add(new TaskRelatedEntityDto(subfundName,AfricinvestEntityEnumType.FUND_SUBFUND));
      TaskRelatedEntityDto rule = new TaskRelatedEntityDto();
      rule.setType(AfricinvestEntityEnumType.OTHER);
      if(subFundRuleAlertNotification.getComplianceAlert()!=null && subFundRuleAlertNotification.getComplianceAlert().getRule()!=null ) {
        rule.setName(
                subFundRuleAlertNotification.getComplianceAlert().getRule().getLabel());
      }
      relatedTo.add(rule);
    }

    return relatedTo;
  }
}
