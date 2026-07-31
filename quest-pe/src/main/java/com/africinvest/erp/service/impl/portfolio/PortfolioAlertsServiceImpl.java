package com.africinvest.erp.service.impl.portfolio;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.AfricinvestEntityMapper;
import com.africinvest.erp.converters.mappers.AlertMapper;
import com.africinvest.erp.converters.mappers.CompanyMapper;
import com.africinvest.erp.domain.commons.*;
import com.africinvest.erp.domain.company.Alert;
import com.africinvest.erp.domain.company.AlertEmailParams;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.company.AlertCalendarEventDto;
import com.africinvest.erp.dto.company.AlertDto;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.enumerations.EmailSendingStrategyEnum;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.repository.commons.AlertAssigneeRepository;
import com.africinvest.erp.repository.commons.EmailEmissionRepository;
import com.africinvest.erp.repository.commons.LocationRepository;
import com.africinvest.erp.repository.company.AlertEmailParamsRepository;
import com.africinvest.erp.repository.company.AlertRepository;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.company.ManualAlertNotificationRepository;
import com.africinvest.erp.service.Commons.IAsynchronousReminderService;
import com.africinvest.erp.service.Commons.IEmailService;
import com.africinvest.erp.service.Parameter.IParameterService;
import com.africinvest.erp.service.portfolio.IPortfolioAlertsService;
import com.africinvest.utils.audit.AuditUtils;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import net.fortuna.ical4j.util.RandomUidGenerator;
import net.fortuna.ical4j.util.UidGenerator;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PortfolioAlertsServiceImpl implements IPortfolioAlertsService {


  final AlertRepository alertRepository;
  final IParameterService parameterService;
  final CompanyRepository companyRepository;
  final LocationRepository locationRepository;
  final AuditUtils auditUtils;
  private final SessionBean sessionBean;
  private final IAsynchronousReminderService asynchronousReminderService;
  private final IEmailService emailService;
  private final EmailEmissionRepository emailEmissionRepository;
  private final ManualAlertNotificationRepository manualAlertNotificationRepository;
  private final AlertEmailParamsRepository alertEmailParamsRepository;
  private final AfricinvestEntityMapper africinvestEntityMapper;
  private final CompanyMapper companyMapper;
  private final AlertMapper alertMapper;
  private final AlertAssigneeRepository alertAssigneeRepository;


  @Override
  @Transactional
  public ResultListWrapper<AlertDto> getAlerts(int pageNumber, int itemPerPage,
      String displayAlertsParam) {
    List<Alert> alerts;
    Long count;
    if (displayAlertsParam.equals("previous")) {
      alerts = alertRepository.findPreviousAlerts(new Date(),
          PageRequest.of(pageNumber - 1, itemPerPage));
      count = alertRepository.countPreviousAlerts(new Date());
    } else if (displayAlertsParam.equals("upComing")) {
      alerts = alertRepository.findUpComingAlerts(new Date(),
          PageRequest.of(pageNumber - 1, itemPerPage));
      count = alertRepository.countUpcomingAlerts(new Date());

    } else {
      alerts = alertRepository.findAlerts(PageRequest.of(pageNumber - 1, itemPerPage)).getContent();
      count = alertRepository.countAlerts();
    }

    List<AlertDto> alertDto = new ArrayList<>();
    for (Alert alert : alerts) {
      alertDto.add(companyMapper.alertToAlertDto(alert));
    }
    return new ResultListWrapper<>(count, alertDto);
  }

  @Override
  @Transactional
  public AlertDto savePortfolioAlertAndNotifyDealTeam(AlertDto alert) throws DealNotFoundException {
    AlertDto dto;
    dto = saveAlertAndNotifyDealTeam(alert);

    return dto;
  }

  @Override
  @Transactional
  public void deleteAlert(Long id) {
    //Audit Related
    Alert alert = alertRepository.findAlertById(id);
    List<AfricinvestEntityDto> africinvestEntityDtos = new ArrayList<>();
    Set<AfricinvestEntity> africinvestEntities = alert.getRelatedTo();
    for (AfricinvestEntity africinvestEntity : africinvestEntities) {
      africinvestEntityDtos.add(africinvestEntityMapper.africinvestEntityToAfricinvestEntityDto(africinvestEntity));
    }
    auditUtils.activateAudit(africinvestEntityDtos, null, false);
    //end audit
    cancelAlertCalendarEvent(id);
    manualAlertNotificationRepository.disjointByAlertId(id);
    emailEmissionRepository.dissociateEmailEmissionByAlert(id);
    alertEmailParamsRepository.disjointByAlertId(id);
    alertRepository.dissociateCompanyAndFundByAlertId(id);
    alertRepository.deleteById(id);
  }

  private void cancelAlertCalendarEvent(Long alertId) {
    Alert toBeDeletedAlert = alertRepository.findAlertById(alertId);
    AIUser organizer = sessionBean.getUser();
    emailService.sendNow("Receivable",
        () -> asynchronousReminderService.sendAlertReminderMail(organizer, toBeDeletedAlert, true));


  }

  @Override
  @Transactional
  public AlertDto saveAlertAndNotifyDealTeam(AlertDto alert) throws DealNotFoundException {
    auditUtils.activateAudit(alert.getRelatedTo(), null, false);
    Alert savedAlert = saveAlert(alert);
    AIUser organizer = sessionBean.getUser();
    if (alert.isReminderDateChanged()) {
      emailService.sendNow("Alert",
          () -> asynchronousReminderService.sendAlertReminderMail(organizer, savedAlert));
      Calendar dueDate = Calendar.getInstance();
      dueDate.setTime(savedAlert.getStartDate());
      if (savedAlert.getReminderBefore() != null) {
        dueDate.add(Calendar.DAY_OF_MONTH, -savedAlert.getReminderBefore());
      }
      if (alert.getId() != null) {
        manualAlertNotificationRepository.disjointByAlertId(alert.getId());
      }
      List<EmailEmission> existingEmailEmissions = emailEmissionRepository.fetchPendingEmailEmissionByAlert(
          savedAlert.getId());
      if (alert.getId() != null && !existingEmailEmissions.isEmpty()) {
        existingEmailEmissions.forEach(emailEmission -> {
          emailEmission.setScheduledDate(dueDate.getTime());
          EmailParams params = emailEmission.getDependencies().getParams();
          ((AlertEmailParams) params).setAlert(savedAlert);
        });
        emailEmissionRepository.saveAll(existingEmailEmissions);
      } else {
        EmailDependencies dependencies = new EmailDependencies(
            new AlertEmailParams(sessionBean.getUser(), savedAlert),
            EmailSendingStrategyEnum.Alert);
        emailService.addScheduledEmail(dependencies, dueDate.getTime());
      }
      emailService.scheduledEmailAndNotificationRoutine();
    }
    return companyMapper.alertToAlertDto(savedAlert);
  }

  @Transactional
  public Alert saveAlert(AlertDto alert) throws DealNotFoundException {
    Alert alertToSave = companyMapper.alertDtoToAlert(alert);
    manageAlertCalendarEvent(alertToSave);
    Alert savedAlert = alertRepository.save(alertToSave);
    savedAlert.getRelatedTo().clear();
    savedAlert.setRelatedTo(
        alert.getRelatedTo().stream().map(africinvestEntityMapper::africinvestEntityDtoToAfricinvestEntity)
            .collect(Collectors.toSet()));
    savedAlert.getAssignees().clear();
    if (alert.getAssignees() != null) {
      List<AlertAssignee> assignees;
      assignees = alert.getAssignees().stream().map(alertMapper::alertAssigneeDtoToAlertAssignee)
          .collect(Collectors.toList());

      savedAlert.setAssignees((List<AlertAssignee>) alertAssigneeRepository.saveAll(assignees));
    }
    return alertRepository.save(savedAlert);
  }

  private void manageAlertCalendarEvent(Alert alert) {
    if (alert.getId() != null) {
      AlertCalendarEventDto deps = alertRepository.findCalendarUidAndSequenceById(alert.getId());
      alert.setCalendarEventUID(deps.getUid());
      alert.setCalendarEventSequence(deps.getSequence() + 1);
    } else {
      UidGenerator ug = new RandomUidGenerator();
      alert.setCalendarEventUID(ug.generateUid().getValue());
    }
  }
}
