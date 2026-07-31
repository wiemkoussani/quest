package com.africinvest.erp.service.impl.complianceAlert;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.agentic.model.alert.ComplianceAlertModelDTO;
import com.africinvest.erp.agentic.model.compliance.ComplianceAlertEventModelDTO;
import com.africinvest.erp.agentic.model.compliance.ComplianceRuleEventModelDTO;
import com.africinvest.erp.agentic.model.investor.AlertModelDTO;
import com.africinvest.erp.converters.mappers.ComplianceAlertMapper;
import com.africinvest.erp.converters.mappers.ComplianceRuleMapper;
import com.africinvest.erp.converters.mappers.InvestorMapper;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.complianceAlert.ComplianceAlert;
import com.africinvest.erp.domain.complianceRule.ComplianceRule;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.fund.SubFund;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.customRule.ComplianceAlertDto;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.FrequencyUnitEnum;
import com.africinvest.erp.repository.complianceAlert.AfricinvestEntityRuleAlertNotificationRepository;
import com.africinvest.erp.repository.complianceAlert.ComplianceAlertRepository;
import com.africinvest.erp.repository.complianceAlert.DealRuleAlertNotificationRepository;
import com.africinvest.erp.repository.complianceRule.ComplianceRuleRepository;
import com.africinvest.erp.repository.specification.ComplianceAlertSpecification;
import com.africinvest.erp.repository.specification.ComplianceRuleSpecification;
import com.africinvest.erp.service.ComplianceAlert.IComplianceAlertNotificationService;
import com.africinvest.erp.service.ComplianceAlert.IComplianceAlertService;
import com.africinvest.erp.service.ComplianceRule.IComplianceRuleService;
import com.africinvest.erp.service.impl.ComplianceRule.AfricaInvestReflectionService;

import java.util.HashMap;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ComplianceAlertServiceImpl implements IComplianceAlertService {


  public static final long SECONDS_IN_MINUTE = 60L;
  public static final long ZERO_SECONDS = 0L;
  private final ComplianceAlertRepository complianceAlertRepository;
  private final AfricinvestEntityRuleAlertNotificationService africinvestEntityRuleAlertNotificationService;
  private final DealRuleAlertNotificationService dealRuleAlertNotificationService;
  private final SubFundRuleAlertNotificationService subFundRuleAlertNotificationService;
  private final IComplianceRuleService ruleService;
  private final ComplianceAlertMapper complianceAlertMapper;
  private final DealRuleAlertNotificationRepository dealRuleAlertNotificationRepository;
  private final AfricinvestEntityRuleAlertNotificationRepository africinvestEntityRuleAlertNotificationRepository;
  private final IComplianceAlertNotificationService<Deal> complianceAlertNotificationService;
  private final ComplianceRuleRepository complianceRuleRepository ;
  private final ComplianceRuleMapper complianceRuleMapper ;
  private final InvestorMapper mapper ;
  private final boolean generateTableNamingFiles = Boolean.parseBoolean(
      System.getProperty("database.generateTableNamingFiles.enabled", String.valueOf(false)));
  private HashMap<Long, AlertTasks> alertRunnableMap = new HashMap<>();
  private ScheduledExecutorService executor;

  @PostConstruct
  @Transactional
  public void Init() {

    if (generateTableNamingFiles) {
      return;
    }

    executor = Executors.newSingleThreadScheduledExecutor();
    List<ComplianceAlert> complianceAlerts = complianceAlertRepository.findByActive(true);
    complianceAlerts.forEach(this::startRuleChecking);
  }

  private RuleVerificationTask createRuleVerificationTask(ComplianceAlert alert) {
    IComplianceAlertNotificationService notificationService = null;
    if (AfricinvestEntity.class.isAssignableFrom(alert.getRule().getScope().getEntityClass())) {
      notificationService = africinvestEntityRuleAlertNotificationService;
    } else if (alert.getRule().getScope().getClassPath().equals(Deal.class.getCanonicalName())) {
      notificationService = dealRuleAlertNotificationService;
    }
    else if (alert.getRule().getScope().getClassPath().equals(SubFund.class.getCanonicalName())) {
      notificationService = subFundRuleAlertNotificationService;
    }
    return new RuleVerificationTask(alert, ruleService, notificationService);
  }
  private ReminderTask createReminderTask(ComplianceAlert alert) {
    IComplianceAlertNotificationService notificationService = null;
    if (AfricinvestEntity.class.isAssignableFrom(alert.getRule().getScope().getEntityClass())) {
      notificationService = africinvestEntityRuleAlertNotificationService;
    } else if (alert.getRule().getScope().getClassPath().equals(Deal.class.getCanonicalName())) {
      notificationService = dealRuleAlertNotificationService;
    }
    else if (alert.getRule().getScope().getClassPath().equals(SubFund.class.getCanonicalName())) {
      notificationService = subFundRuleAlertNotificationService;
    }
    return new ReminderTask(alert, ruleService, notificationService);
  }

  @Transactional
  @Override
  public ComplianceAlertDto saveComplianceAlert(ComplianceAlertDto complianceAlertDto) {
    ComplianceAlert complianceAlert = saveComplianceAlertTransactional(complianceAlertDto);
    if (complianceAlert.isActive()) {
      startRuleChecking(complianceAlert);
    } else {
      stopRuleChecking(complianceAlert.getId());
    }
    return complianceAlertMapper.complianceAlertDtoToComplianceAlertDto(complianceAlert);
  }

  private ComplianceAlert saveComplianceAlertTransactional(ComplianceAlertDto complianceAlertDto) {
    ComplianceAlert complianceAlert =
        complianceAlertMapper.complianceAlertDtoToComplianceAlert(complianceAlertDto);
    complianceAlert = complianceAlertRepository.save(complianceAlert);
    return complianceAlert;
  }


  @Transactional
  @Override
  public ComplianceAlertDto saveComplianceAlertModel(ComplianceAlertDto complianceAlertDto) {
    ComplianceAlert complianceAlert = saveComplianceAlertTransactionalModel(complianceAlertDto);
    if (complianceAlert.isActive()) {
      startRuleChecking(complianceAlert);
    } else {
      stopRuleChecking(complianceAlert.getId());
    }
    return complianceAlertMapper.complianceAlertDtoToComplianceAlertDto(complianceAlert);
  }
  private ComplianceAlert saveComplianceAlertTransactionalModel(ComplianceAlertDto complianceAlertDto) {
    ComplianceAlert complianceAlert;

    if (complianceAlertDto.getId() != null) {
      complianceAlert = complianceAlertRepository.findById(complianceAlertDto.getId())
              .orElseThrow(() -> new RuntimeException("Alert not found: " + complianceAlertDto.getId()));
      complianceAlertMapper.updateComplianceAlertFromDto(complianceAlertDto, complianceAlert);
    } else {
      complianceAlert = complianceAlertMapper.complianceAlertDtoToComplianceAlert(complianceAlertDto);
    }

    complianceAlert = complianceAlertRepository.save(complianceAlert);
    return complianceAlert;
  }

  @Override
  public void deleteComplianceAlert(Long id) {
    stopRuleChecking(id);
    dealRuleAlertNotificationRepository.deleteByComplianceAlertId(id);
    africinvestEntityRuleAlertNotificationRepository.deleteByComplianceAlertId(id);
    complianceAlertRepository.deleteById(id);
  }

  @Override
  public void deleteComplianceAlertByDealId(Long dealId) {
    String classPath = AfricaInvestReflectionService.enumToClass(AfricinvestEntityEnumType.DEAL).getCanonicalName();
    List<Long> complianceAlertIds = complianceAlertRepository.findByMonitoringTargetsAndRuleScopeClassPath(dealId, classPath);
    if (!complianceAlertIds.isEmpty()) {
      complianceAlertRepository.deleteByMonitoringIdAndComplianceAlertIds(dealId, complianceAlertIds);

      List<Long> orphanedComplianceAlertIds = complianceAlertRepository.findByMonitoringTargetsIsEmptyAndIdIn(complianceAlertIds);

      orphanedComplianceAlertIds.forEach(this::deleteComplianceAlert);
    }
    complianceAlertNotificationService.removeNotificationsByEntityId(dealId);
  }


  @Override
  public ResultListWrapper<ComplianceAlertDto> getComplianceAlertPage(int page, SpecificationConfig specificationConfig,
                                                                      int itemPerPage, AfricinvestEntityEnumType scope, List<Long> monitoringTargets) {

    Specification<ComplianceAlert> specification = buildComplianceSpecification(scope, monitoringTargets, specificationConfig);

    List<ComplianceAlertDto> dtos = fetchComplianceAlerts(specification, page, itemPerPage).stream()
            .map(complianceAlertMapper::complianceAlertDtoToComplianceAlertDto)
            .collect(Collectors.toList());

    return new ResultListWrapper<>(complianceAlertRepository.count(specification), dtos);
  }


  @Override
  public List<AlertModelDTO> getComplianceAlertPageModel(Long investorid) {
    SpecificationConfig specificationConfig = new SpecificationConfig("id", "ASC");
    List<Long> id = List.of(investorid);
    Specification<ComplianceAlert> specification = buildComplianceSpecification(AfricinvestEntityEnumType.INVESTOR, id, specificationConfig);
    return fetchComplianceAlerts(specification, 1, Integer.MAX_VALUE)
            .stream()
            .map(mapper::complianceAlertToAlertModelDTO)
            .toList();


  }
  @Override
  public List<ComplianceAlertEventModelDTO> getComplianceAlertsModel() {
    Specification<ComplianceAlert> specification = buildComplianceSpecification(null, null, new SpecificationConfig("id", "ASC"));
    return complianceAlertRepository.findAll(specification)
            .stream()
            .map(complianceAlertMapper::complianceAlertToComplianceAlertEventModelDTO)
            .collect(Collectors.toList());
  }

  @Override
  public List<ComplianceRuleEventModelDTO> getComplianceRuleModel() {
    SpecificationConfig specificationConfig = new SpecificationConfig("id", "DESC", "", "");
    Specification<ComplianceRule> specification = Specification
            .where(new EntitySpecification<>(new ComplianceRuleSpecification(false), specificationConfig));
    return complianceRuleRepository.findAll(specification)
            .stream()
            .map(complianceRuleMapper::complianceRuleToComplianceRuleEventModelDTO)
            .collect(Collectors.toList());
  }

  @Override
  public ComplianceAlertDto getComplianceAlertByName(String name) {
    return complianceAlertRepository.findAll().stream()
            .filter(a -> a.getName().equalsIgnoreCase(name))
            .findFirst()
            .map(complianceAlertMapper::complianceAlertDtoToComplianceAlertDto)
            .orElseThrow(() -> new RuntimeException("Alert not found: " + name));
  }

  @Override
  public List<ComplianceAlertModelDTO> getComplianceAlertForModel(AfricinvestEntityEnumType scope, List<Long> monitoringTargets) {
    SpecificationConfig specificationConfig = new SpecificationConfig("id", "DESC", "", "");
    Specification<ComplianceAlert> specification = buildComplianceSpecification(scope, monitoringTargets, specificationConfig);

    return fetchComplianceAlerts(specification, 1, Integer.MAX_VALUE).stream()
            .map(complianceAlertMapper::complianceAlertToComplianceAlertModelDTO)
            .collect(Collectors.toList());
  }

  private Specification<ComplianceAlert> buildComplianceSpecification(AfricinvestEntityEnumType scope,
                                                                      List<Long> monitoringTargets, SpecificationConfig specificationConfig) {

    String classPath = scope != null
            ? AfricaInvestReflectionService.enumToClass(scope).getCanonicalName()
            : null;

    return Specification.where(
            new EntitySpecification<>(new ComplianceAlertSpecification(classPath, monitoringTargets), specificationConfig));
  }

  private Page<ComplianceAlert> fetchComplianceAlerts(Specification<ComplianceAlert> specification, int page, int itemPerPage) {
    return complianceAlertRepository.findAll(specification, PageRequest.of(page - 1, itemPerPage));
  }

  private void enableComplianceAlert(Long id) {
    ComplianceAlert alert = complianceAlertRepository.getReferenceById(id);
    alert.setActive(true);
    alert = complianceAlertRepository.save(alert);
    startRuleChecking(alert);
  }

  private void disableComplianceAlert(Long id) {
    ComplianceAlert alert = complianceAlertRepository.getReferenceById(id);
    alert.setActive(false);
    alert = complianceAlertRepository.save(alert);
    stopRuleChecking(alert.getId());
  }


  @Override
  public void activateComplianceAlert(Long alertId, boolean active) {
    if (active) {
      enableComplianceAlert(alertId);
    } else {
      disableComplianceAlert(alertId);
    }
  }

  private void stopRuleChecking(Long alertId) {
    AlertTasks tasks  = alertRunnableMap.remove(alertId);
    if (tasks != null) {
      if (tasks.getCheckingFuture() != null)
      {
        tasks.getCheckingFuture().cancel(true);
      }
      if ( tasks.getReminderFuture() != null)
      {
        tasks.getReminderFuture().cancel(true);
      }
      if ( tasks.getRuleVerificationTask() != null)
      {
        tasks.getRuleVerificationTask().cleanUp();
      }



    }

  }

  @Override
  public void startRuleChecking(ComplianceAlert alert) {
      stopRuleChecking(alert.getId());

    RuleVerificationTask task = createRuleVerificationTask(alert);
    ScheduledFuture scheduledFuture = executor.scheduleAtFixedRate(
        task,
        0,
        getFrequencyInSeconds(alert.getCheckFrequency(), alert.getCheckFrequencyUnit()),
        TimeUnit.SECONDS
    );

    ReminderTask reminderTask = createReminderTask(alert);

    ScheduledFuture reminderFuture = null;

    if(alert.getReminderFrequency()!=null && alert.getReminderFrequencyUnit()!=null)
    {
      reminderFuture = executor.scheduleAtFixedRate(
              reminderTask,
              getFrequencyInSeconds(alert.getReminderFrequency(), alert.getReminderFrequencyUnit()),
              getFrequencyInSeconds(alert.getReminderFrequency(), alert.getReminderFrequencyUnit()),
              TimeUnit.SECONDS
      );
    }

    alertRunnableMap.put(alert.getId(), new AlertTasks(scheduledFuture, reminderFuture, task, reminderTask));
  }

  private long getFrequencyInSeconds(Float checkFrequency,
      FrequencyUnitEnum checkFrequencyUnit) {
    Long minute = SECONDS_IN_MINUTE;
    Long convertingValue = ZERO_SECONDS;

    switch (checkFrequencyUnit) {
      case MINUTE -> convertingValue = minute;
      case HOUR -> convertingValue = minute * 60;
      case DAY -> convertingValue = minute * 60 * 24;
      case WEEK -> convertingValue = minute * 60 * 24 * 7;
      case MONTH -> convertingValue = minute * 60 * 24 * 30;
    }
    return (long) (convertingValue * checkFrequency);
  }

  @Override
  public void deleteComplianceAlert(Long africinvestEntityId, AfricinvestEntityEnumType scope) {
    String classPath = AfricaInvestReflectionService.enumToClass(scope).getCanonicalName();
    List<Long> complianceAlertIds = complianceAlertRepository.findByMonitoringTargetsAndRuleScopeClassPath(africinvestEntityId, classPath);
    if (!complianceAlertIds.isEmpty()) {
      complianceAlertRepository.deleteByMonitoringIdAndComplianceAlertIds(africinvestEntityId, complianceAlertIds);

      List<Long> orphanedComplianceAlertIds = complianceAlertRepository.findByMonitoringTargetsIsEmptyAndIdIn(complianceAlertIds);

      orphanedComplianceAlertIds.forEach(this::deleteComplianceAlert);
    }
    complianceAlertNotificationService.removeNotificationsByEntityId(africinvestEntityId);
  }


}
