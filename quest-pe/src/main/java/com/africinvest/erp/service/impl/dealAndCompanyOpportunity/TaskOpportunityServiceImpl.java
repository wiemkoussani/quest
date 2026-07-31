package com.africinvest.erp.service.impl.dealAndCompanyOpportunity;

import com.africinvest.erp.converters.mappers.CompanyMapper;
import com.africinvest.erp.converters.mappers.ParameterMapper;
import com.africinvest.erp.converters.mappers.TaskOpportunityMapper;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.MainTerm;
import com.africinvest.erp.domain.dealAndCompanyOpportunity.CompanyOpportunity;
import com.africinvest.erp.domain.dealAndCompanyOpportunity.DealOpportunity;
import com.africinvest.erp.domain.parameter.EntityConfiguration;
import com.africinvest.erp.domain.task.*;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.userManagement.CompanyPortalUser;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.company.CompanyDetailsDto;
import com.africinvest.erp.dto.task.EvaluationOrRejectionTaskOpportunityDto;
import com.africinvest.erp.dto.task.TaskOpportunityDto;
import com.africinvest.erp.dto.task.TaskOpportunityFactoryWrapper;
import com.africinvest.erp.dto.task.TaskValidationHistoryDto;
import com.africinvest.erp.enumerations.*;
import com.africinvest.erp.exception.*;
import com.africinvest.erp.exception.taskOpportunity.TaskOpportunityAlreadyValidatedException;
import com.africinvest.erp.exception.taskOpportunity.TaskOpportunityNotFoundException;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.deal.MainTermsRepository;
import com.africinvest.erp.repository.dealAndCompanyOpportunity.CompanyOpportunityRepository;
import com.africinvest.erp.repository.dealAndCompanyOpportunity.DealOpportunityRepository;
import com.africinvest.erp.repository.parameter.EntityConfigurationRepository;
import com.africinvest.erp.repository.task.*;
import com.africinvest.erp.repository.userManagement.CompanyPortalUserRepository;
import com.africinvest.erp.service.Commons.IPushNotificationService;
import com.africinvest.erp.service.dealAndCompany.ICompanyAndDealsService;
import com.africinvest.erp.service.dealAndCompanyOpportunity.ICompanyAndDealOpportunityService;
import com.africinvest.erp.service.dealAndCompanyOpportunity.ITaskOpportunityService;
import com.africinvest.erp.service.impl.Commons.TaskFactory;
import com.africinvest.erp.service.impl.Commons.TaskFactoryService;
import com.africinvest.utils.CollectionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class TaskOpportunityServiceImpl implements ITaskOpportunityService {

  private final CompanyOpportunityStatusHistoryRepository companyOpportunityStatusHistoryRepository;

  private final TaskOpportunityNotificationRepository taskOpportunityNotificationRepository;

  private final TaskOpportunityValidationRepository taskOpportunityValidationRepository;

  private final TaskOpportunityEvaluationRepository taskOpportunityEvaluationRepository;

  private final CompanyOpportunityRepository companyOpportunityRepository;

  private final CompanyPortalUserRepository companyPortalUserRepository;

  private final DealOpportunityRepository dealOpportunityRepository;

  private final IPushNotificationService pushNotificationService;

  private final ICompanyAndDealsService companyAndDealsService;

  private final CompanyRepository companyRepository;

  private final CompanyMapper companyMapper;

  private final EntityConfigurationRepository deleteConfigurationReferredUserRepository;

  private final TaskOpportunityDefinitionInstanceRepository taskOpportunityDefinitionInstanceRepository;

  private final TaskFactoryService taskFactoryService;

  private final NotificationRepository notificationRepository;

  private final ICompanyAndDealOpportunityService companyAndDealOpportunityService;

  private final TaskOpportunityMapper taskOpportunityMapper;

  private final ParameterMapper parameterMapper;

  private final MainTermsRepository mainTermsRepository;


  @Transactional
  public void updateCompanyDetailsFields(TaskOpportunityDto opportunity) {
    List<Company> validatedOpportunities = getValidatedOpportunities(opportunity.getCompanyDetails());

    if (validatedOpportunities.isEmpty())
      opportunity.getCompanyDetails().setId(null);
    else {
      opportunity.getCompanyDetails().setId(validatedOpportunities.get(0).getId());
      if (validatedOpportunities.get(0).isHasGrant()) {
        opportunity.getCompanyDetails().setShortName(validatedOpportunities.get(0).getShortName());
        opportunity.getCompanyDetails().setName(validatedOpportunities.get(0).getName());
        opportunity.getCompanyDetails().setAddress(validatedOpportunities.get(0).getAddress());
        opportunity.getCompanyDetails().setRib(validatedOpportunities.get(0).getRib());
        opportunity.getCompanyDetails().setUniqueIdentifier(validatedOpportunities.get(0).getUniqueIdentifier());
        opportunity.getCompanyDetails().setHasGrant(validatedOpportunities.get(0).isHasGrant());
        opportunity.getCompanyDetails().setLegalForm(parameterMapper.parameterToParameterDto(validatedOpportunities.get(0).getLegalForm()));
        opportunity.getCompanyDetails().setIssuanceDate(validatedOpportunities.get(0).getIssuanceDate());

      }
    }

  }

  @Transactional
  public void clearAddressId(TaskOpportunityDto opportunity) {
    if (opportunity.getCompanyDetails() != null && opportunity.getCompanyDetails().getFullAddress() != null)
      opportunity.getCompanyDetails().getFullAddress().setId(null);
  }


  @Transactional
  public void updateCompanyOpportunityAndSaveHistory(Long companyId, Company company) {
    CompanyOpportunity companyOpportunity = companyOpportunityRepository.findById(companyId).orElse(null);
    if (companyOpportunity != null) {

      companyOpportunity.setValidateCompany(company);
      company.getCompanyOpportunities().add(companyOpportunity);
      companyRepository.save(company);

      if (!companyOpportunity.getStatusOpportunity().equals(CompanyOpportunityStatusEnum.VALIDATED)) {
        saveCompanyOpportunityStatusHistory(companyOpportunity, TaskStatusEnum.VALIDATED, null);
      }
    }
  }

  @Transactional
  public List<Company> getValidatedOpportunities(CompanyDetailsDto companyDetailsDto) {
    Set<Company> validatedOpportunities = new HashSet<>();
    validatedOpportunities.addAll(companyRepository.findByShortName(companyDetailsDto.getShortName()));
    validatedOpportunities.addAll(companyRepository.findByName(companyDetailsDto.getName()));

    if (companyDetailsDto.getUniqueIdentifier() != null && !companyDetailsDto.getUniqueIdentifier().isEmpty()) {
      Optional<Company> validatedOpportunity = companyRepository.findByUniqueIdentifier(companyDetailsDto.getUniqueIdentifier());

      validatedOpportunity.ifPresent(validatedOpportunities::add);
    }

    return validatedOpportunities.stream().toList();
  }

  @Override
  @Transactional(propagation = Propagation.REQUIRES_NEW)
  public void validateOpportunity(TaskOpportunityDto opportunity, DealOpportunity dealOpportunity)
      throws WorkflowDefinitionIsNotComplete, GlobalFundException, IllegalStatementException, WorkflowDefinitionNotFoundException, FundNotFoundException {


    Long companyId = opportunity.getCompanyDetails().getId();

    updateCompanyDetailsFields(opportunity);
    clearAddressId(opportunity);
    opportunity.getDealDetails().setId(null);
    opportunity.getDealDetails().getFirstInvestmentEntity().setId(null);


    Deal deal = this.companyAndDealsService.saveCompanyAndDealAndReturnEntity(opportunity);


    deal.setName(opportunity.getDealDetails().getName());


    Company company = deal.getCompany();


    updateTaskOpportunityValidation(opportunity.getTaskId(), TaskStatusEnum.VALIDATED, null);

    updateCompanyOpportunityAndSaveHistory(companyId, company);


    setCompanyOpportunityStatus(companyId, CompanyOpportunityStatusEnum.VALIDATED);

    dealOpportunity.setStatusOpportunity(DealOpportunityStatusEnum.VALIDATED);

    associateValidatedDealToDealOpportunity(dealOpportunity, deal);

    updateDynamicMainTerms(dealOpportunity, deal);

    List<CompanyPortalUser> companyPortalUsers = companyPortalUserRepository.findAllByCompanyId(dealOpportunity.getSicarCompany().getId());

    notifyCompanyPortalUsers(companyPortalUsers, deal);
  }


  @Override
  public void updateDynamicMainTerms(DealOpportunity dealOpportunity, Deal deal) {
    if (dealOpportunity != null) {
      dealOpportunity.getMainTerms().clear();
      List<MainTerm> mainTerms = mainTermsRepository.findByDealId(deal.getId());

      mainTerms.forEach(mainTerm -> mainTerm.setDealOpportunity(dealOpportunity));
      dealOpportunity.getMainTerms().addAll(CollectionUtils.toList(mainTermsRepository.saveAll(mainTerms)));
    }
  }

  private void setCompanyOpportunityStatus(Long companyOpportunityId, CompanyOpportunityStatusEnum status) {
    CompanyOpportunity companyOpportunity = companyOpportunityRepository.findById(companyOpportunityId).orElse(null);
    if (companyOpportunity == null)
      return;

    companyOpportunity.setStatusOpportunity(status);

  }


  private void setDealOpportunityStatus(Long dealOpportunityId, DealOpportunityStatusEnum status) {
    DealOpportunity dealOpportunity = dealOpportunityRepository.findById(dealOpportunityId).orElse(null);
    if (dealOpportunity == null)
      return;

    dealOpportunity.setStatusOpportunity(status);
  }


  @Transactional
  public void updateTaskOpportunityValidation(Long taskId, TaskStatusEnum status, String comment) {
    TaskOpportunityValidation taskOpportunityValidation = taskOpportunityValidationRepository.findById(taskId).orElse(null);
    if (taskOpportunityValidation != null) {
      taskOpportunityValidation.setStatus(status);
      taskOpportunityValidation.getTaskOpportunityDefinitionInstance().getTaskOpportunityValidations().removeIf(opportunityValidation -> opportunityValidation.getStatus().equals(TaskStatusEnum.NOT_ANSWERED));
      taskOpportunityValidation.getTaskOpportunityDefinitionInstance().getTaskOpportunityEvaluations().removeIf(opportunityEvaluation -> opportunityEvaluation.getStatus().equals(TaskStatusEnum.NOT_ANSWERED));
      taskOpportunityValidation.getTaskOpportunityDefinitionInstance().setStatus(status);
      taskOpportunityValidation.getTaskOpportunityDefinitionInstance().getTaskOpportunityDefinition().setStatus(status);
      taskOpportunityValidation.setReasonOfRejection(comment);
      taskOpportunityValidation.setValidateDate(new Date());
      TaskOpportunityDefinitionStatusHistory taskOpportunityDefinitionStatusHistory = new TaskOpportunityDefinitionStatusHistory(taskOpportunityValidation.getTaskOpportunityDefinitionInstance().getTaskOpportunityDefinition(), status, comment);

      taskOpportunityValidation.getTaskOpportunityDefinitionInstance().getTaskOpportunityDefinition().getTaskOpportunityDefinitionStatusHistories().add(taskOpportunityDefinitionStatusHistory);
      taskOpportunityValidationRepository.save(taskOpportunityValidation);
    }
  }


  @Transactional
  public void associateValidatedDealToDealOpportunity(DealOpportunity dealOpportunity, Deal deal) {
    if (dealOpportunity != null)
      dealOpportunity.setValidateDeal(deal);
  }

  @Transactional
  public void notifyCompanyPortalUsers(List<CompanyPortalUser> companyPortalUsers, Deal deal) {

    List<TaskOpportunityNotification> taskOpportunityNotifications = createTaskOpportunityNotifications(
        companyPortalUsers,
        NotificationStatusEnum.INFORMATION,
        "FTI has accepted the submitted deal " + deal.getName() + " on " + new Date() + "."
    );

    companyPortalUsers.forEach(companyPortalUser -> pushNotificationToUser(companyPortalUser, deal));

    taskOpportunityNotificationRepository.saveAll(taskOpportunityNotifications);
  }


  @Transactional
  public void pushNotificationToUser(CompanyPortalUser companyPortalUser, Deal deal) {
    pushNotificationService.pushToUserAfterTransactionCommit(companyPortalUser.getId() + QuestAppTypeEnum.COMPANY.toString(),
        "validatedOpportunity", "FTI has accepted the submitted deal " + deal.getName());
  }

  @Transactional
  public void saveCompanyOpportunityStatusHistory(CompanyOpportunity companyOpportunity, TaskStatusEnum status, String comment) {
    CompanyOpportunityStatusHistory companyOpportunityStatusHistory = new CompanyOpportunityStatusHistory(companyOpportunity, status, comment);
    companyOpportunityStatusHistoryRepository.save(companyOpportunityStatusHistory);
  }

  @Transactional
  public void updateTaskAndCompanyOpportunityAndDealOpportunity(Long taskId, CompanyOpportunity companyOpportunity, Long dealId, TaskStatusEnum taskStatus, CompanyOpportunityStatusEnum companyStatus, DealOpportunityStatusEnum dealStatus, String comment) {
    updateTaskOpportunityValidation(taskId, taskStatus, comment);

    if (companyOpportunity != null && !companyOpportunity.getStatusOpportunity().equals(CompanyOpportunityStatusEnum.VALIDATED)) {
      setCompanyOpportunityStatus(companyOpportunity.getId(), companyStatus);

      saveCompanyOpportunityStatusHistory(companyOpportunity, taskStatus, comment);
    }

    setDealOpportunityStatus(dealId, dealStatus);
  }


  @Transactional
  public List<TaskOpportunityNotification> createTaskOpportunityNotifications(List<CompanyPortalUser> companyPortalUsers, NotificationStatusEnum status, String description) {
    List<TaskOpportunityNotification> taskOpportunityNotifications = new ArrayList<>();
    companyPortalUsers.forEach(
        companyPortalUser -> taskOpportunityNotifications.add(
            new TaskOpportunityNotification("Deal Validation status", status, companyPortalUser, description, new Date()
            )
        )
    );
    return taskOpportunityNotifications;
  }

  @Override
  @Transactional
  public void rejectOpportunity(EvaluationOrRejectionTaskOpportunityDto rejectionTaskOpportunityDto) {

    CompanyOpportunity opportunity = companyOpportunityRepository.findById(rejectionTaskOpportunityDto.getCompanyId()).orElse(null);

    if (Boolean.TRUE.equals(rejectionTaskOpportunityDto.getIsReSend()))
      updateTaskAndCompanyOpportunityAndDealOpportunity(rejectionTaskOpportunityDto.getTaskId(), opportunity, rejectionTaskOpportunityDto.getDealId(), TaskStatusEnum.REVALIDATION, CompanyOpportunityStatusEnum.REVALIDATION, DealOpportunityStatusEnum.REVALIDATION, rejectionTaskOpportunityDto.getComment());
    else
      updateTaskAndCompanyOpportunityAndDealOpportunity(rejectionTaskOpportunityDto.getTaskId(), opportunity, rejectionTaskOpportunityDto.getDealId(), TaskStatusEnum.REJECTED, CompanyOpportunityStatusEnum.REJECTED, DealOpportunityStatusEnum.REJECTED, rejectionTaskOpportunityDto.getComment());


    List<CompanyPortalUser> companyPortalUsers = companyPortalUserRepository.findAllByCompanyId(opportunity.getSicarCompany().getId());

    List<TaskOpportunityNotification> taskOpportunityNotifications = createTaskOpportunityNotifications(companyPortalUsers, NotificationStatusEnum.DANGER, "FTI has Rejected the  deal on " + new Date() + ".\n \n Reason of Rejection: " + rejectionTaskOpportunityDto.getComment());

    companyPortalUsers.forEach(companyPortalUser -> this.pushNotificationService.pushToUserAfterTransactionCommit(
        companyPortalUser.getId() + QuestAppTypeEnum.COMPANY.toString(), "rejectedOpportunity", "FTI has Rejected the deal"));

    taskOpportunityNotificationRepository.saveAll(taskOpportunityNotifications);
  }


  @Override
  @Transactional
  public void sendEvaluation(EvaluationOrRejectionTaskOpportunityDto evaluationTaskOpportunityDto) throws TaskOpportunityNotFoundException, TaskOpportunityAlreadyValidatedException {
    TaskOpportunityEvaluation taskOpportunityEvaluation = taskOpportunityEvaluationRepository
        .findById(evaluationTaskOpportunityDto.getTaskId())
        .orElseThrow(TaskOpportunityNotFoundException::new);

    if (taskOpportunityEvaluation.getStatus().equals(TaskStatusEnum.NOT_ANSWERED) && taskOpportunityEvaluation.getTaskOpportunityDefinitionInstance().getStatus().equals(TaskStatusEnum.NOT_ANSWERED)) {
      if (Boolean.TRUE.equals(evaluationTaskOpportunityDto.getValid()))
        taskOpportunityEvaluation.setStatus(TaskStatusEnum.VALIDATED);
      else
        taskOpportunityEvaluation.setStatus(TaskStatusEnum.REJECTED);
      taskOpportunityEvaluation.setComment(evaluationTaskOpportunityDto.getComment());
    } else
      throw new TaskOpportunityAlreadyValidatedException();
  }

  @Override
  @Transactional
  public void updateTasksOpportunities(EntityConfiguration dealEntityConfiguration) {
    if (dealEntityConfiguration != null) {
      EntityConfiguration oldDealEntityConfiguration = deleteConfigurationReferredUserRepository.findByRelatedEntityType(AfricinvestEntityEnumType.DEAL);

      List<AIUser> validationUsersToBeDeleted = new ArrayList<>(oldDealEntityConfiguration.getTopManagementUsers().stream().filter(aiUser -> !dealEntityConfiguration.getTopManagementUsers().contains(aiUser)).toList());

      List<AIUser> validationUsersToBeAdded = new ArrayList<>(dealEntityConfiguration.getTopManagementUsers().stream().filter(aiUser -> !oldDealEntityConfiguration.getTopManagementUsers().contains(aiUser)).toList());

      List<AIUser> evaluationUsersToBeDeleted = new ArrayList<>(oldDealEntityConfiguration.getPrimaryAssessmentUsers().stream().filter(aiUser -> !dealEntityConfiguration.getPrimaryAssessmentUsers().contains(aiUser)).toList());

      List<AIUser> evaluationUsersToBeAdded = new ArrayList<>(dealEntityConfiguration.getPrimaryAssessmentUsers().stream().filter(aiUser -> !oldDealEntityConfiguration.getPrimaryAssessmentUsers().contains(aiUser)).toList());

      List<TaskOpportunityDefinitionInstance> opportunityDefinitionInstances = taskOpportunityDefinitionInstanceRepository.findAllByStatus(TaskStatusEnum.NOT_ANSWERED);

      opportunityDefinitionInstances.forEach(taskOpportunityDefinitionInstance -> {
        updateValidationUsers(taskOpportunityDefinitionInstance.getTaskOpportunityDefinition(), dealEntityConfiguration.getTopManagementUsers());
        updateEvaluationUsers(taskOpportunityDefinitionInstance.getTaskOpportunityDefinition(), dealEntityConfiguration.getPrimaryAssessmentUsers());

        List<AIUser> users = getUserEvaluationAlreadyEvaluateTask(taskOpportunityDefinitionInstance);
        evaluationUsersToBeAdded.removeIf(users::contains);
        TaskFactory<TaskOpportunityFactoryWrapper> taskFactory = new TaskFactory<>(taskFactoryService);
        List<Notification> notifications = new ArrayList<>();

        List<TaskOpportunityValidation> tasksOpportunityValidation = createValidationTasks(validationUsersToBeAdded, taskOpportunityDefinitionInstance.getTaskOpportunityDefinition().getDealOpportunity(), taskFactory, notifications);
        List<TaskOpportunityEvaluation> tasksOpportunityEvaluation = createEvaluationTasks(evaluationUsersToBeAdded, taskOpportunityDefinitionInstance.getTaskOpportunityDefinition().getDealOpportunity(), taskFactory, notifications);
        taskOpportunityDefinitionInstance.addTaskOpportunityValidations(tasksOpportunityValidation);
        taskOpportunityDefinitionInstance.addTaskOpportunityEvaluations(tasksOpportunityEvaluation);

        deleteValidationTasks(validationUsersToBeDeleted, taskOpportunityDefinitionInstance);
        deleteEvaluationTasks(evaluationUsersToBeDeleted, taskOpportunityDefinitionInstance);
        notificationRepository.saveAll(notifications);

      });


    }
  }

  public List<AIUser> getUserEvaluationAlreadyEvaluateTask(TaskOpportunityDefinitionInstance opportunityDefinitionInstance) {
    List<AIUser> users = new ArrayList<>();
    opportunityDefinitionInstance.getTaskOpportunityEvaluations().forEach(taskOpportunityEvaluation -> {
      if (!taskOpportunityEvaluation.getStatus().equals(TaskStatusEnum.NOT_ANSWERED)) {
        users.add(taskOpportunityEvaluation.getConcernedUser());
      }
    });
    return users;
  }

  @Override
  public ResultListWrapper<TaskValidationHistoryDto> getTaskValidationHistory(int page, int itemPerPage) {

    List<TaskOpportunityDefinitionInstance> opportunityDefinitionInstances = taskOpportunityDefinitionInstanceRepository.findAllOrderByIdDesc(PageRequest.of(page - 1, itemPerPage)).getContent();
    List<TaskValidationHistoryDto> taskValidationHistoryDtos = new ArrayList<>();
    opportunityDefinitionInstances.forEach(opportunityDefinitionInstance -> {


      TaskValidationHistoryDto taskValidationHistoryDto = new TaskValidationHistoryDto();
      taskValidationHistoryDto.setSicarShortName(opportunityDefinitionInstance.getTaskOpportunityDefinition().getDealOpportunity().getSicarCompany().getShortName());
      taskValidationHistoryDto.setCompanyOpportunityShortName(opportunityDefinitionInstance.getCompanyName());
      taskValidationHistoryDto.setStatus(opportunityDefinitionInstance.getStatus().toString());
      taskValidationHistoryDto.setEvaluations(taskOpportunityMapper.getEvaluationsByUser(opportunityDefinitionInstance.getTaskOpportunityEvaluations()));
      taskValidationHistoryDto.setUserValidatorName(opportunityDefinitionInstance.getTaskOpportunityValidations().size() == 1 && !opportunityDefinitionInstance.getTaskOpportunityValidations().get(0).getStatus().equals(TaskStatusEnum.NOT_ANSWERED) ? opportunityDefinitionInstance.getTaskOpportunityValidations().get(0).getConcernedUser().getFullName() : null);
      taskValidationHistoryDto.setReceptionDate(opportunityDefinitionInstance.getCreationDate());
      taskValidationHistoryDto.setReasonOfRejection(opportunityDefinitionInstance.getTaskOpportunityValidations().size() == 1 && !opportunityDefinitionInstance.getTaskOpportunityValidations().get(0).getStatus().equals(TaskStatusEnum.NOT_ANSWERED) ? opportunityDefinitionInstance.getTaskOpportunityValidations().get(0).getReasonOfRejection() : null);
      taskValidationHistoryDto.setValidateDate(opportunityDefinitionInstance.getTaskOpportunityValidations().size() == 1 && !opportunityDefinitionInstance.getTaskOpportunityValidations().get(0).getStatus().equals(TaskStatusEnum.NOT_ANSWERED) ? opportunityDefinitionInstance.getTaskOpportunityValidations().get(0).getValidateDate() : null);
      taskValidationHistoryDto.setFundName(opportunityDefinitionInstance.getFundName());
      taskValidationHistoryDto.setUniqueIdentifier(opportunityDefinitionInstance.getUniqueIdentifier());
      taskValidationHistoryDtos.add(taskValidationHistoryDto);
    });
    return new ResultListWrapper<>(taskOpportunityDefinitionInstanceRepository.count(), taskValidationHistoryDtos);
  }

  @Transactional
  public List<TaskOpportunityValidation> createValidationTasks(List<AIUser> userValidators, DealOpportunity dealOpportunity, TaskFactory<TaskOpportunityFactoryWrapper> taskFactory, List<Notification> notifications) {
    return companyAndDealOpportunityService.createTasksAndNotifications(dealOpportunity, taskFactory, userValidators, SpecificTaskTypeEnum.DEAL_VALIDATION_TASK, "submitted a new deal to be validated.", notifications);
  }

  @Transactional
  public List<TaskOpportunityEvaluation> createEvaluationTasks(List<AIUser> evaluationUsers, DealOpportunity dealOpportunity, TaskFactory<TaskOpportunityFactoryWrapper> taskFactory, List<Notification> notifications) {
    return companyAndDealOpportunityService.createTasksAndNotifications(dealOpportunity, taskFactory, evaluationUsers, SpecificTaskTypeEnum.DEAL_EVALUATION_TASK, "submitted a new deal to be evaluated.", notifications);
  }

  @Transactional
  public void updateValidationUsers(TaskOpportunityDefinition taskOpportunityDefinition, List<AIUser> validationUsers) {
    taskOpportunityDefinition.setUserValidators(validationUsers);
  }

  @Transactional
  public void updateEvaluationUsers(TaskOpportunityDefinition taskOpportunityDefinition, List<AIUser> evaluationUsers) {
    taskOpportunityDefinition.setEvaluationUsers(evaluationUsers);
  }

  @Transactional
  public void deleteValidationTasks(List<AIUser> validationUsersToBeDeleted, TaskOpportunityDefinitionInstance opportunityDefinitionInstance) {
    opportunityDefinitionInstance.getTaskOpportunityValidations()
        .removeIf(taskOpportunityValidation -> taskOpportunityValidation
            .getStatus()
            .equals(TaskStatusEnum.NOT_ANSWERED) && validationUsersToBeDeleted.contains(taskOpportunityValidation.getConcernedUser()));
  }

  @Transactional
  public void deleteEvaluationTasks(List<AIUser> evaluationUsersToBeDeleted, TaskOpportunityDefinitionInstance opportunityDefinitionInstance) {
    opportunityDefinitionInstance.getTaskOpportunityEvaluations()
        .removeIf(taskOpportunityEvaluation -> taskOpportunityEvaluation
            .getStatus()
            .equals(TaskStatusEnum.NOT_ANSWERED) && evaluationUsersToBeDeleted.contains(taskOpportunityEvaluation.getConcernedUser()));
  }


}
