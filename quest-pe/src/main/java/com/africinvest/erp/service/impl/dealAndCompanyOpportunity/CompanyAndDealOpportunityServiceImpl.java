package com.africinvest.erp.service.impl.dealAndCompanyOpportunity;

import com.africinvest.erp.beans.CompanyPortalSession;
import com.africinvest.erp.converters.mappers.*;
import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.commons.LocationParticipation;
import com.africinvest.erp.domain.company.CompanyKeyDate;
import com.africinvest.erp.domain.deal.IcApproval;
import com.africinvest.erp.domain.deal.MainTerm;
import com.africinvest.erp.domain.dealAndCompanyOpportunity.CompanyOpportunity;
import com.africinvest.erp.domain.dealAndCompanyOpportunity.DealOpportunity;
import com.africinvest.erp.domain.formBuilder.SubmittedForm;
import com.africinvest.erp.domain.task.*;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.userManagement.CompanyPortalUser;
import com.africinvest.erp.dto.company.CompanyDetailsDto;
import com.africinvest.erp.dto.company.CompanyKeyDateDto;
import com.africinvest.erp.dto.deal.DealDetailsDto;
import com.africinvest.erp.dto.deal.IcApprovalDto;
import com.africinvest.erp.dto.deal.MainTermDto;
import com.africinvest.erp.dto.loan.LocationParticipationDto;
import com.africinvest.erp.dto.task.TaskOpportunityFactoryWrapper;
import com.africinvest.erp.enumerations.*;
import com.africinvest.erp.repository.commons.LocationParticipationRepository;
import com.africinvest.erp.repository.company.CompanyKeyDateRepository;
import com.africinvest.erp.repository.deal.IcApprovalRepository;
import com.africinvest.erp.repository.deal.MainTermsRepository;
import com.africinvest.erp.repository.dealAndCompanyOpportunity.CompanyOpportunityRepository;
import com.africinvest.erp.repository.dealAndCompanyOpportunity.DealOpportunityRepository;
import com.africinvest.erp.repository.parameter.EntityConfigurationRepository;
import com.africinvest.erp.repository.task.CompanyOpportunityStatusHistoryRepository;
import com.africinvest.erp.repository.task.NotificationRepository;
import com.africinvest.erp.repository.task.TaskOpportunityDefinitionRepository;
import com.africinvest.erp.service.Commons.IPushNotificationService;
import com.africinvest.erp.service.dealAndCompanyOpportunity.ICompanyAndDealOpportunityService;
import com.africinvest.erp.service.formBuilder.ISubmittedFormService;
import com.africinvest.erp.service.impl.Commons.TaskFactory;
import com.africinvest.erp.service.impl.Commons.TaskFactoryService;
import com.africinvest.utils.CollectionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CompanyAndDealOpportunityServiceImpl implements ICompanyAndDealOpportunityService {

  private final CompanyOpportunityRepository companyOpportunityRepository;

  private final DealOpportunityRepository dealOpportunityRepository;

  private final CompanyPortalSession companyPortalSession;

  private final DealOpportunityMapper dealOpportunityMapper;

  private final CompanyOpportunityMapper companyOpportunityMapper;

  private final TaskFactoryService taskFactoryService;

  private final TaskOpportunityDefinitionRepository taskOpportunityDefinitionRepository;


  private final IPushNotificationService pushNotificationService;


  private final EntityConfigurationRepository deleteConfigurationReferredUserRepository;


  private final NotificationRepository notificationRepository;


  private final CompanyOpportunityStatusHistoryRepository companyOpportunityStatusHistoryRepository;

  private final ParameterMapper parameterMapper;

  private final ISubmittedFormService submittedFormService;

  private final LocationMapper locationMapper;

  private final LocationParticipationRepository locationParticipationRepository;

  private final ICApprovalMapper icApprovalMapper;

  private final IcApprovalRepository icApprovalRepository;

  private final CompanyKeyDateRepository companyKeyDateRepository;

  private final DealCompanyParametersMapper dealCompanyParametersMapper;

  private final MainTermsRepository mainTermsRepository;

  @Transactional
  public DealOpportunity saveNewDealOpportunity(DealDetailsDto dealDetailsDto) {

    DealOpportunity dealOpportunity = dealOpportunityMapper.dealDetailsDtoToDealOpportunity(dealDetailsDto);


    dealOpportunity.setAllctCrit(dealDetailsDto.getAllocationCriteria());
    if (dealDetailsDto.getInvestmentRange() != null) {
      dealOpportunity.setInvestmentRange(parameterMapper.parameterDtoToParameter(dealDetailsDto.getInvestmentRange()));
    }
    dealOpportunity.setSingleCountryInvest(dealDetailsDto.getSingleCountryInvest());
    dealOpportunity.setTicketSizeLCY(dealDetailsDto.getFirstInvestmentEntity().getInvestmentSizeLcy());


    if (dealDetailsDto.getCustomDealOverview() != null) {
      SubmittedForm submittedForm = submittedFormService
          .saveSubmittedFormWithoutConversion(dealDetailsDto.getCustomDealOverview());
      dealOpportunity.setSubmittedForm(submittedForm);
    }
    if (dealDetailsDto.getCustomKeyFigures() != null) {
      SubmittedForm submittedForm = submittedFormService
          .saveSubmittedFormWithoutConversion(dealDetailsDto.getCustomKeyFigures());
      dealOpportunity.setCustomKeyFigures(submittedForm);
    }
    if (dealDetailsDto.getCustomValuationAtEntry() != null) {
      SubmittedForm submittedForm = submittedFormService
          .saveSubmittedFormWithoutConversion(dealDetailsDto.getCustomValuationAtEntry());
      dealOpportunity.setCustomValuationAtEntry(submittedForm);
    }
    if (dealDetailsDto.getCustomDealInfo() != null) {
      SubmittedForm submittedForm = submittedFormService
          .saveSubmittedFormWithoutConversion(dealDetailsDto.getCustomDealInfo());
      dealOpportunity.setCustomDealInfo(submittedForm);
    }
    if (dealOpportunity.getStatusOpportunity() != null && dealOpportunity.getStatusOpportunity().equals(DealOpportunityStatusEnum.REVALIDATION))
      updateDealOppertunityIcApprovals(dealOpportunity, dealDetailsDto.getIcApprovals());
    dealOpportunity.setStatusOpportunity(DealOpportunityStatusEnum.NOT_ANSWERED);
    dealOpportunity.setSicarCompany(companyPortalSession.getUser().getCompany());

    CompanyOpportunity company = getCompanyOpportunityFromDeal(dealDetailsDto);

    if (dealDetailsDto.getCompanyDetails().getCountriesOfOperations() != null && !dealDetailsDto.getCompanyDetails().getCountriesOfOperations().isEmpty()) {
      updateCompanyCountriesParticipation(company, dealDetailsDto.getCompanyDetails().getCountriesOfOperations());
    }

    if (company.getStatusOpportunity().equals(CompanyOpportunityStatusEnum.REVALIDATION)) {
      company.setStatusOpportunity(CompanyOpportunityStatusEnum.NOT_ANSWERED);
    }

    if (dealDetailsDto.getCompanyDetails().getSubmittedForm() != null && !company.getStatusOpportunity().equals(CompanyOpportunityStatusEnum.VALIDATED)) {
      SubmittedForm submittedForm = submittedFormService
          .saveSubmittedFormWithoutConversion(dealDetailsDto.getCompanyDetails().getSubmittedForm());
      company.setSubmittedForm(submittedForm);
    }
    companyOpportunityRepository.save(company);
    dealOpportunity.setCompany(company);

    dealOpportunityRepository.save(dealOpportunity);

    saveMainTerms(dealOpportunity, dealDetailsDto);

    if (dealDetailsDto.getStatusOpportunity() == null)
      saveDynamicIcApprovals(dealOpportunity, dealDetailsDto.getIcApprovals());
    saveCompanyKeyDates(dealDetailsDto, company);
    return dealOpportunity;
  }

  @Transactional
  public void saveMainTerms(DealOpportunity dealOpportunity, DealDetailsDto dealDetailsDto) {
    if (dealDetailsDto.getOverviewMainTerms() != null && dealDetailsDto.getOverviewMainTerms().getMainTerms() != null
        && !dealDetailsDto.getOverviewMainTerms().getMainTerms().isEmpty()) {
      List<MainTerm> mainTerms = new ArrayList<>();
      for (MainTermDto mainTerm1 : dealDetailsDto.getOverviewMainTerms().getMainTerms()) {
        MainTerm mainTerm = dealCompanyParametersMapper.mainTermDtoToMainTerm(mainTerm1);
        mainTerm.setDealOpportunity(dealOpportunity);
        mainTerms.add(mainTerm);
      }
      dealOpportunity.getMainTerms().clear();
      dealOpportunity.getMainTerms()
          .addAll(CollectionUtils.toList(mainTermsRepository.saveAll(mainTerms)));

    }
  }

  @Transactional
  public void saveDynamicIcApprovals(DealOpportunity deal, Set<IcApprovalDto> icApprovalDtos) {
    deal.getIcApprovals().clear();
    List<IcApproval> approvals = icApprovalDtos.stream().map(icApprovalMapper::icApprovalDtoToIcApproval)
        .collect(Collectors.toList());
    approvals.forEach(icApproval -> icApproval.setDealOpportunity(deal));
    deal.setIcApprovals((List<IcApproval>) icApprovalRepository.saveAll(approvals));
  }

  @Transactional
  public void updateDealOppertunityIcApprovals(DealOpportunity deal, Set<IcApprovalDto> icApprovalDtos) {
    List<IcApproval> existingIcApprovals = icApprovalRepository.findAllByDealOpportunity(deal.getId());
    List<IcApproval> icApprovals = icApprovalDtos.stream().map(icApprovalMapper::icApprovalDtoToIcApproval)
        .collect(Collectors.toList());
    List<Long> extingIcApprovalsIds = existingIcApprovals.stream().map(ic -> ic.getId()).toList();
    icApprovals.forEach(icApproval -> {
      if (extingIcApprovalsIds.contains(icApproval.getId())) {
        IcApproval approvalToUpdate = getIcApprovalById(existingIcApprovals, icApproval.getId());
        IcApproval approv = getIcApprovalById(icApprovals, icApproval.getId());
        icApprovalMapper.updateExistingIcApproval(approvalToUpdate, approv);
      }
    });
  }

  public void saveCompanyKeyDates(DealDetailsDto dealDetailsDto, CompanyOpportunity company) {
    List<CompanyKeyDate> companyKeyDates = new ArrayList<>();
    for (CompanyKeyDateDto keyDateDto : dealDetailsDto.getCompanyDetails().getCompanyKeys()) {
      CompanyKeyDate keyDate = dealCompanyParametersMapper.companyKeyDateDtoToCompanyKeyDate(keyDateDto);
      keyDate.setCompanyOpportunity(company);
      companyKeyDates.add(keyDate);
    }
    company.getCompanyKeyDates()
        .addAll(CollectionUtils.toList(companyKeyDateRepository.saveAll(companyKeyDates)));
  }

  public IcApproval getIcApprovalById(List<IcApproval> list, Long id) {
    for (IcApproval element : list) {
      if (element.getId().equals(id))
        return element;
    }
    return null;
  }

  public void updateCompanyCountriesParticipation(CompanyOpportunity company,
                                                  List<LocationParticipationDto> locationParticipationDtos) {
    if (company.getCountriesParticipationOfOperations() != null) {
      List<LocationParticipation> locationsParticipation = new ArrayList<>();
      List<Location> locations = new ArrayList<>();
      Location location;
      LocationParticipation locationParticipation;
      for (LocationParticipationDto locationParticipationDto : locationParticipationDtos) {
        locationParticipation = locationMapper.locationParticipationDtoToLocationParticipation(
            locationParticipationDto);
        location = locationMapper.locationDtoToLocation(locationParticipationDto.getLocationDto());
        locationsParticipation.add(locationParticipationRepository.save(locationParticipation));
        locations.add(location);
      }
      company.getCountriesParticipationOfOperations().clear();
      company.getCountriesOfOperations().clear();
      company.getCountriesParticipationOfOperations().addAll(locationsParticipation);
      company.getCountriesOfOperations().addAll(locations);

    }
  }

  @Transactional
  public List<TaskOpportunityValidation> createValidationTasks(DealOpportunity dealOpportunity, TaskFactory<TaskOpportunityFactoryWrapper> taskFactory, List<Notification> notifications) {
    List<AIUser> userValidators = getUsersByEntityType(AfricinvestEntityEnumType.DEAL, true);
    return createTasksAndNotifications(dealOpportunity, taskFactory, userValidators, SpecificTaskTypeEnum.DEAL_VALIDATION_TASK, "submitted a new deal to be validated.", notifications);
  }

  @Transactional
  public List<TaskOpportunityEvaluation> createEvaluationTasks(DealOpportunity dealOpportunity, TaskFactory<TaskOpportunityFactoryWrapper> taskFactory, List<Notification> notifications) {
    List<AIUser> evaluationUsers = getUsersByEntityType(AfricinvestEntityEnumType.DEAL, false);
    return createTasksAndNotifications(dealOpportunity, taskFactory, evaluationUsers, SpecificTaskTypeEnum.DEAL_EVALUATION_TASK, "submitted a new deal to be evaluated.", notifications);
  }

  @Transactional
  public List<AIUser> getUsersByEntityType(AfricinvestEntityEnumType entityType, boolean isValidation) {
    return isValidation ?
        deleteConfigurationReferredUserRepository.findByRelatedEntityType(entityType).getTopManagementUsers() :
        deleteConfigurationReferredUserRepository.findByRelatedEntityType(entityType).getPrimaryAssessmentUsers();
  }

  @Transactional
  @Override
  public <T> List<T> createTasksAndNotifications(DealOpportunity dealOpportunity, TaskFactory<TaskOpportunityFactoryWrapper> taskFactory, List<AIUser> users, SpecificTaskTypeEnum taskType, String notificationMessage, List<Notification> notifications) {
    List<T> tasks = new ArrayList<>();

    users.forEach(aiUser -> {
      TaskOpportunityFactoryWrapper opportunityTaskFactoryWrapper = new TaskOpportunityFactoryWrapper(aiUser, dealOpportunity);
      T opportunityTask = (T) taskFactory.createTask(taskType, opportunityTaskFactoryWrapper);
      tasks.add(opportunityTask);

      notifications.add(new Notification("Deal Validation", NotificationStatusEnum.INFORMATION, aiUser,
          "The SICAR " + dealOpportunity.getCompanyOpportunity().getSicarCompany().getShortName() + " " + notificationMessage));

      this.pushNotificationService.pushToUserAfterTransactionCommit(aiUser.getId() + QuestAppTypeEnum.ERP.toString(),
          "NewTaskNotification", "The SICAR " + dealOpportunity.getCompanyOpportunity().getSicarCompany().getShortName() + " " + notificationMessage);
    });

    return tasks;
  }

  @Transactional
  public void createOrUpdateTaskOpportunityDefinition(DealDetailsDto dealDetailsDto, DealOpportunity dealOpportunity,
                                                      List<TaskOpportunityValidation> tasksOpportunityValidation, List<TaskOpportunityEvaluation> tasksOpportunityEvaluation) {

    TaskOpportunityDefinition taskOpportunityDefinition;
    if (dealDetailsDto.getId() == null) {
      List<AIUser> userValidators = getUsersByEntityType(AfricinvestEntityEnumType.DEAL, true);
      List<AIUser> evaluationUsers = getUsersByEntityType(AfricinvestEntityEnumType.DEAL, false);

      taskOpportunityDefinition = new TaskOpportunityDefinition(dealOpportunity, userValidators, evaluationUsers);
    } else {
      taskOpportunityDefinition = taskOpportunityDefinitionRepository.findByDealOpportunityId(dealDetailsDto.getId());
      taskOpportunityDefinition.setStatus(TaskStatusEnum.NOT_ANSWERED);
    }

    TaskOpportunityDefinitionInstance opportunityDefinitionInstance = new TaskOpportunityDefinitionInstance();
    opportunityDefinitionInstance.addTaskOpportunityValidations(tasksOpportunityValidation);
    opportunityDefinitionInstance.addTaskOpportunityEvaluations(tasksOpportunityEvaluation);

    opportunityDefinitionInstance.setCompanyName(taskOpportunityDefinition.getDealOpportunity().getCompanyOpportunity().getShortName());


    String fundName = "";

    if (taskOpportunityDefinition.getDealOpportunity().getFirstInvestment() != null) {
      fundName = fundName
          .concat(taskOpportunityDefinition.getDealOpportunity().getFirstInvestment().getInvestmentEntity() != null
              ? taskOpportunityDefinition.getDealOpportunity().getFirstInvestment().getInvestmentEntity().getShortName()
              : "(Unspecified_Fund)");
    }

    opportunityDefinitionInstance.setFundName(fundName);

    opportunityDefinitionInstance.setUniqueIdentifier(taskOpportunityDefinition.getDealOpportunity().getCompanyOpportunity().getUniqueIdentifier());

    taskOpportunityDefinition.addOpportunityDefinitionInstance(opportunityDefinitionInstance);

    TaskOpportunityDefinitionStatusHistory taskOpportunityDefinitionStatusHistory = new TaskOpportunityDefinitionStatusHistory(
        taskOpportunityDefinition, TaskStatusEnum.NOT_ANSWERED, null);
    taskOpportunityDefinition.getTaskOpportunityDefinitionStatusHistories().add(taskOpportunityDefinitionStatusHistory);

    taskOpportunityDefinitionRepository.save(taskOpportunityDefinition);

  }

  @Transactional
  public void saveCompanyOpportunityStatusHistory(DealOpportunity dealOpportunity) {
    CompanyOpportunityStatusEnum status = dealOpportunity.getCompanyOpportunity().getStatusOpportunity();
    if (!status.equals(CompanyOpportunityStatusEnum.VALIDATED)) {
      CompanyOpportunityStatusHistory companyOpportunityStatusHistory = new CompanyOpportunityStatusHistory(
          dealOpportunity.getCompanyOpportunity(), TaskStatusEnum.NOT_ANSWERED, null);
      companyOpportunityStatusHistoryRepository.save(companyOpportunityStatusHistory);
    }
  }

  @Override
  @Transactional
  public void saveCompanyAndDealOpportunity(DealDetailsDto dealDetailsDto) {
    DealOpportunity dealOpportunity = saveNewDealOpportunity(dealDetailsDto);

    TaskFactory<TaskOpportunityFactoryWrapper> taskFactory = new TaskFactory<>(taskFactoryService);
    List<Notification> notifications = new ArrayList<>();

    List<TaskOpportunityValidation> tasksOpportunityValidation = createValidationTasks(dealOpportunity, taskFactory, notifications);
    List<TaskOpportunityEvaluation> tasksOpportunityEvaluation = createEvaluationTasks(dealOpportunity, taskFactory, notifications);

    createOrUpdateTaskOpportunityDefinition(dealDetailsDto, dealOpportunity, tasksOpportunityValidation, tasksOpportunityEvaluation);

    notificationRepository.saveAll(notifications);

    saveCompanyOpportunityStatusHistory(dealOpportunity);


  }


  public CompanyOpportunity getCompanyOpportunityFromDeal(DealDetailsDto dealDetailsDto) {
    CompanyDetailsDto companyDetailsDto = dealDetailsDto.getCompanyDetails();
    if (companyDetailsDto.getId() == null) return saveCompanyOpportunityFromDeal(
        companyOpportunityMapper.companyOpportunityDtoToCompanyOpportunity(companyDetailsDto));
    else {
      CompanyOpportunity companyOpportunity = companyOpportunityMapper.companyOpportunityDtoToCompanyOpportunity(companyDetailsDto);
      companyOpportunity.setId(companyDetailsDto.getId());
      return companyOpportunity;
    }

  }

  public CompanyOpportunity saveCompanyOpportunityFromDeal(CompanyOpportunity companyToSave) {
    companyToSave.setStatusOpportunity(CompanyOpportunityStatusEnum.NOT_ANSWERED);
    CompanyPortalUser userSession = companyPortalSession.getUser();
    companyToSave.setSicarCompany(userSession.getCompany());
    companyOpportunityRepository.save(companyToSave);
    return companyToSave;
  }


}
