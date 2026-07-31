package com.africinvest.erp.service.impl.Commons;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.AIUserMapper;
import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.converters.mappers.followUp.FollowUpMapper;
import com.africinvest.erp.domain.commons.GICS;
import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.DynamicDealTeam;
import com.africinvest.erp.domain.task.*;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.userManagement.UserProfile;
import com.africinvest.erp.domain.workflow.*;
import com.africinvest.erp.dto.task.*;
import com.africinvest.erp.enumerations.DeliverableTaskValidationTypeEnum;
import com.africinvest.erp.enumerations.QuestAppTypeEnum;
import com.africinvest.erp.enumerations.SpecificTaskTypeEnum;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.service.Commons.IPushNotificationService;
import com.africinvest.erp.service.Deliverables.IDelivrableTaskService;
import java.lang.reflect.InvocationTargetException;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TaskFactoryService {

  private final IPushNotificationService pushNotificationService;

  @Lazy
  private final IDelivrableTaskService deliverableTaskService;

  private final AIUserRepository aiUserRepository;

  private final CompanyRepository companyRepository;

  private final SessionBean sessionBean;

  private final DocumentMapper documentMapper;

  private final AIUserMapper aiUserMapper;
  private final FollowUpMapper followUpMapper;


  public Task toManualTask(ManualTaskDto dto) {
    ManualTask task = new ManualTask();
    if (dto.getId() != null) {
      task.setId(dto.getId());
    }
    if (dto.getSubject() != null) {
      task.setSubject(dto.getSubject());
    }
    if (dto.getDescription() != null) {
      task.setDescription(dto.getDescription());
    }
    if (dto.getDeadlineDate() != null) {
      task.setDeadline(dto.getDeadlineDate());
    }
    task.setCreatedBy(
        (dto.getCreatedBy() != null) ? aiUserMapper.aiUserDtoToSimpleAIUser(dto.getCreatedBy()) : sessionBean.getUser());
    if (dto.getStatus() != null) {
      task.setStatus(dto.getStatus());
    }
    task.setCreationDate(dto.getCreationDate() == null ? new Date() : dto.getCreationDate());
    task.setDelegated(dto.isDelegated());
    task.setArchived(dto.isArchived());
    task.setAssignees(
        dto.getAssignees().stream().map(assignee -> aiUserMapper.aiUserDtoToSimpleAIUser(assignee))
            .collect(Collectors.toList()));
    if (dto.getDocuments() != null) {
      task.setDocuments(
          dto.getDocuments().stream().map(docDto -> documentMapper.documentDtoToDocument(
                  docDto))
              .collect(Collectors.toList()));
    }
    task.setFollowUp(followUpMapper.followUpDtoToFollowUp(dto.getFollowUp()));
    return task;
  }

  public Task toManualTask(ManualTaskFactoryWrapper wrapper) {
    ManualTask task = new ManualTask();
    if (wrapper.getSubject() != null) {
      task.setSubject(wrapper.getSubject());
    }
    if (wrapper.getCreatedBy() != null) {
      task.setCreatedBy(wrapper.getCreatedBy());
    }
    if (wrapper.getDescription() != null) {
      task.setDescription(wrapper.getDescription());
    }
    if (wrapper.getAssignees() != null) {
      task.setAssignees(wrapper.getAssignees());
    }
    task.setCreationDate(new Date());
    return task;
  }

  public Task toDynamicValidationRequest(DynamicValidationRequestFactoryWrapper taskDto)
      throws NullPointerException,
      NoSuchMethodException, IllegalAccessException, InvocationTargetException, InstantiationException {
    DynamicValidationRequest validationRequest = (DynamicValidationRequest) pushNotificationService
        .createSeeable(DynamicValidationRequest.class, taskDto.getValidator());
    validationRequest.setValidator(taskDto.getValidator());
    validationRequest.setCreationDate(new Date());
    validationRequest.setRequestedStatus(taskDto.getRequestedStatus());
    validationRequest.setCreatedBy(taskDto.getCreatedBy());
    validationRequest.setWorkflowInstance(
        taskDto.getDeal().getDynamicLifeCycle().getWorkflowInstance());
    validationRequest.setDynamicStatusModificationRequest(taskDto.getRequest());
    validationRequest.setSubject(
        "Status transition regarding the deal " + taskDto.getDeal()
            .getDealShortName());
    return validationRequest;
  }

  public Task toDynamicMoreInformationRequest(DynamicMoreInformationRequestFactoryWrapper wrapper)
      throws NullPointerException, NoSuchMethodException, IllegalAccessException, InvocationTargetException,
      InstantiationException {
    DynamicMoreInformationRequest infoRequest = (DynamicMoreInformationRequest) pushNotificationService
        .createSeeable(DynamicMoreInformationRequest.class,
            wrapper.getDynamicValidationRequest().getCreatedBy());
    infoRequest.setCreationDate(new Date());
    infoRequest.setDynamicValidationRequest(wrapper.getDynamicValidationRequest());
    infoRequest.setCreatedBy(wrapper.getCreatedBy());
    infoRequest.setConcerned(wrapper.getDynamicValidationRequest().getCreatedBy());
    infoRequest.setRequestText(wrapper.getRequestText());
    infoRequest.setSubject(
        "Status transition regarding the deal " + wrapper
            .getDynamicValidationRequest().getDynamicStatusModificationRequest().getDeal()
            .getDealShortName());
    return infoRequest;
  }

  @Transactional
  public Task toDeliverableTaskDispatch(DeliverableTaskRequest taskRequest) {
    DeliverableTaskDispatch dispatchTask = deliverableTaskService.saveTaskDispatchFromFactory(
        taskRequest);
    new HashSet<>(dispatchTask.getTaskOwners()).forEach(aiUser ->
        this.pushNotificationService.pushToUserAfterTransactionCommit(
            aiUser.getId() + QuestAppTypeEnum.ERP.toString(), "newTask", "New Task Received"));
    dispatchTask.setSubject("Deliverable task : " + taskRequest.getName());
    return dispatchTask;
  }

  public Task toDeliverableTaskInstance(DeliverableTaskRequest taskRequest) {
    DeliverableTaskInstance periodicTask = new DeliverableTaskInstance();
    List<Long> locationIds = taskRequest.getSentToCompanies().stream()
        .flatMap(profile -> profile.getCountries().stream()).mapToLong(Location::getId)
        .boxed()
        .collect(Collectors.toList());
    List<Long> officeIds = taskRequest.getSentToCompanies().stream()
        .filter(profile -> profile.getOffice() != null)
        .mapToLong(profile -> profile.getOffice().getId()).boxed().collect(Collectors.toList());
    List<Long> sectorIds = taskRequest.getSentToCompanies().stream()
        .flatMap(profile -> profile.getSectors().stream()).mapToLong(GICS::getId)
        .boxed()
        .collect(Collectors.toList());
    List<Long> primarySectorIds = taskRequest.getSentToCompanies().stream()
        .flatMap(profile -> profile.getCompanySector().stream()).mapToLong(GICS::getId)
        .boxed()
        .collect(Collectors.toList());
    List<Long> secondarySectorIds = taskRequest.getSentToCompanies().stream()
        .flatMap(profile -> profile.getCompanyGroupIndustry().stream()).mapToLong(GICS::getId)
        .boxed()
        .collect(Collectors.toList());
    List<Long> fundsIds = taskRequest.getSentToCompanies().stream()
        .flatMap(profile -> profile.getFunds().stream())
        .mapToLong(fund -> fund.getId()).boxed().collect(Collectors.toList());
    List<Long> excludedCompanies = taskRequest.getExcludedCompanies().stream()
        .mapToLong(company -> company.getId())
        .boxed().collect(Collectors.toList());
    List<Company> companies = new ArrayList<>();
    if (!locationIds.isEmpty() || !officeIds.isEmpty() || !sectorIds.isEmpty()
        || !excludedCompanies.isEmpty()
        || !fundsIds.isEmpty()) {
      companies = (List<Company>) companyRepository
          .findCompanyByProfile(locationIds, officeIds, sectorIds, primarySectorIds, secondarySectorIds, excludedCompanies, fundsIds)
          .getResults();
    }
    companies.addAll(taskRequest.getIncludedCompanies());
    List<AIUser> validators = new ArrayList<>();
    companies.stream().flatMap(company -> company.getDeals().stream())
        .filter(deal -> deal.getDynamicDealTeam() != null).forEach(deal ->
            validators.addAll(extractValidatorsByUserProfile(deal.getDynamicDealTeam(),
                taskRequest.getBeforeValidators())));

    if (taskRequest.getExcludedUsers() != null) {
      validators.removeAll(taskRequest.getExcludedUsers());
    }
    if (taskRequest.getIncludedUsers() != null) {
      validators.addAll(taskRequest.getIncludedUsers());
    }
    Set<AIUser> usersSet = new LinkedHashSet<>();
    usersSet.addAll(validators);
    validators.clear();
    validators.addAll(usersSet);
    periodicTask.setUserValidators(validators);
    periodicTask.setCreationDate(new Date());
    periodicTask.setValidationType(DeliverableTaskValidationTypeEnum.BEFORE_VALIDATION);
    new HashSet<>(periodicTask.getUserValidators()).forEach(aiUser ->
        this.pushNotificationService.pushToUserAfterTransactionCommit(
            aiUser.getId() + QuestAppTypeEnum.ERP.toString(), "newTask", "New Task Received"));

    return periodicTask;
  }

  private List<AIUser> extractValidatorsByUserProfile(DynamicDealTeam team,
      List<UserProfile> userProfiles) {
    List<AIUser> validators = new ArrayList<>();
    List<String> roleTitles = new ArrayList<>();
    for (UserProfile userProfile : userProfiles) {
      for (TeamMember teamMember : userProfile.getRoles()) {
        roleTitles.add(teamMember.getLabel());
      }
    }
    for (TeamMemberInstance teamMemberInstance : team.getTeamMembers()) {
      if (roleTitles.contains(teamMemberInstance.getTeamMember().getLabel())) {
        validators.add(teamMemberInstance.getConcreteUser());
      }
    }
    return validators;
  }

  public Task toDeliverableTaskInstance(TaskInstanceFactoryWrapper wrapper) {
    DeliverableTaskInstance deliverableTaskInstance = new DeliverableTaskInstance();
    if (wrapper.getTaskDispatch() != null) {
      deliverableTaskInstance.setTaskDispatch(wrapper.getTaskDispatch());
    }
    if (wrapper.getCompanyValidator() != null) {
      deliverableTaskInstance.setCompanyValidator(wrapper.getCompanyValidator());
      deliverableTaskInstance.setSicarCompany(wrapper.getSicar());
    }
    if (wrapper.getValidationType() != null) {
      deliverableTaskInstance.setValidationType(wrapper.getValidationType());
    }
    deliverableTaskInstance.setCreationDate(new Date());
    deliverableTaskInstance.setSubject("For deliverable task "
        + wrapper.getTaskDispatch().getDeliverableTaskRequest().getName());
    return deliverableTaskInstance;

  }

  public Task toDeliverableTaskInstanceValidation(TaskInstanceValidationFactoryWrapper taskInstanceValidationFactoryWrapper) {
    Boolean isIncludedUsersAfterSending = taskInstanceValidationFactoryWrapper
        .getTaskInstance()
        .getTaskDispatch()
        .getDeliverableTaskRequest()
        .getIncludedUsersAfterSending()
        .contains(taskInstanceValidationFactoryWrapper.getConcernedUser());

    DeliverableTaskInstanceValidation task = new DeliverableTaskInstanceValidation(
        taskInstanceValidationFactoryWrapper.getConcernedUser(),
        taskInstanceValidationFactoryWrapper.getTaskInstance(),
        taskInstanceValidationFactoryWrapper.getCategoriesToValidate(),
        isIncludedUsersAfterSending
    );

    this.pushNotificationService.pushToUserAfterTransactionCommit(
        taskInstanceValidationFactoryWrapper.getConcernedUser().getId() + QuestAppTypeEnum.ERP.toString(), "newTask", "New Task Received");
    task.setSubject("Deliverable task "
        + task.getDeliverableTaskInstance().getTaskDispatch().getDeliverableTaskRequest().getName());
    return task;
  }


  public Task toUploadArtifactTask(UploadArtifactTaskFactoryWrapper wrapper) {
    UploadArtifactTask uploadArtifactTask = new UploadArtifactTask();
    uploadArtifactTask.setConcernedUser(wrapper.getConcernedUser());
    uploadArtifactTask.setProcessInstanceReachedArtifact(wrapper.getReachedArtifact());
    uploadArtifactTask.setCreationDate(new Date());
    uploadArtifactTask.setSubject("Process "
        + wrapper.getReachedArtifact().getProcessArtifactDefinition().getProcessStepDefinition()
        .getProcessDefinition().getName()
        + " of deal " + wrapper.getReachedArtifact().getProcessInstanceReachedStep()
        .getProcessInstance()
        .getDeal().getDealShortName() + "( Step :" + wrapper.getReachedArtifact()
        .getProcessInstanceReachedStep().getProcessStepDefinition().getLabel() + " )");
    uploadArtifactTask.setDelegated(false);
    return uploadArtifactTask;
  }

  public Task toValidationArtifactTask(ValidationArtifactTaskFactoryWrapper wrapper) {
    ValidationArtifactTask validationArtifactTask = new ValidationArtifactTask();
    validationArtifactTask.setConcernedUser(wrapper.getConcernedUser());
    this.pushNotificationService.pushToUserAfterTransactionCommit(
        wrapper.getConcernedUser().getConcreteUser().getId() + QuestAppTypeEnum.ERP.toString(), "newTask", "New Task Received");
    validationArtifactTask.setUploadArtifactTask(wrapper.getUploadArtifactTask());
    validationArtifactTask.setCreationDate(new Date());
    validationArtifactTask.setSubject("Process "
        + wrapper.getUploadArtifactTask().getProcessInstanceReachedArtifact()
        .getProcessArtifactDefinition()
        .getProcessStepDefinition().getProcessDefinition().getName()
        + " of deal " + wrapper.getUploadArtifactTask().getProcessInstanceReachedArtifact()
        .getProcessInstanceReachedStep().getProcessInstance().getDeal().getDealShortName()
        + "( Step :" + wrapper.getUploadArtifactTask().getProcessInstanceReachedArtifact()
        .getProcessInstanceReachedStep().getProcessStepDefinition().getLabel() + " )");
    return validationArtifactTask;
  }

  public Task toValidationFormTask(ValidationFieldsFormTaskFactoryWrapper wrapper) {
    ValidationFieldsFormTask validationFieldsFormTask = new ValidationFieldsFormTask();
    validationFieldsFormTask.setConcernedUser(wrapper.getConcernedUser());
    this.pushNotificationService.pushToUserAfterTransactionCommit(
        wrapper.getConcernedUser().getConcreteUser().getId() + QuestAppTypeEnum.ERP.toString(), "newTask", "New Task Received");
    validationFieldsFormTask.setFieldsFormTask(wrapper.getFillFieldsFormTask());
    validationFieldsFormTask.setCreationDate(new Date());
    validationFieldsFormTask.setSubject("Process "
        + wrapper.getFillFieldsFormTask().getProcessInstanceFieldsForm()
        .getProcessMandatoryFieldsDefinition()
        .getProcessStepDefinition().getProcessDefinition().getName()
        + " of deal " + wrapper.getFillFieldsFormTask().getProcessInstanceFieldsForm()
        .getProcessInstanceReachedStep().getProcessInstance().getDeal().getDealShortName()
        + "( Step :" + wrapper.getFillFieldsFormTask().getProcessInstanceFieldsForm()
        .getProcessInstanceReachedStep().getProcessStepDefinition().getLabel() + " )");
    return validationFieldsFormTask;
  }

  public Task toMissionTask(MissionTaskWrapper wrapper) {
    MissionTask missionTask = new MissionTask();
    missionTask.setConcernedUser(wrapper.getConcernedUser());
    missionTask.setMissionRequest(wrapper.getMissionTask().getMissionRequest());
    missionTask.setMission(wrapper.getMissionTask().getMission());
    missionTask.setCreatedBy(
        (wrapper.getMissionTask().getCreatedBy() != null) ? wrapper.getMissionTask().getCreatedBy()
            : sessionBean.getUser());
    this.pushNotificationService.pushToUserAfterTransactionCommit(
        wrapper.getConcernedUser().getId() + QuestAppTypeEnum.ERP.toString(), "newTask", "New Task Received");

    missionTask.setCreationDate(new Date());
    if (wrapper.getMissionTask().getMissionRequest() != null) {
      missionTask.setSubject("Task of Mission Request "
          + wrapper.getMissionTask().getMissionRequest().getLabel());
    } else {
      missionTask.setSubject("Task of Mission "
          + wrapper.getMissionTask().getMission().getLabel());
    }

    missionTask.setCreatedBy(sessionBean.getUser());
    return missionTask;
  }

  public Task toExpenseTask(ExpenseTaskWrapper wrapper) {
    ExpenseTask expenseTask = new ExpenseTask();
    expenseTask.setConcernedUser(wrapper.getConcernedUser());
    expenseTask.setExpense(wrapper.getExpenseTask().getExpense());
    expenseTask.setCreatedBy(
        (wrapper.getExpenseTask().getCreatedBy() != null) ? wrapper.getExpenseTask().getCreatedBy()
            : sessionBean.getUser());
    this.pushNotificationService.pushToUserAfterTransactionCommit(
        wrapper.getConcernedUser().getId() + QuestAppTypeEnum.ERP.toString(), "newTask", "New Task Received");

    expenseTask.setCreationDate(new Date());
    expenseTask.setSubject("Task of Expense "
        + wrapper.getExpenseTask().getExpense().getLabel());
    expenseTask.setCreatedBy(sessionBean.getUser());
    return expenseTask;
  }

  public Task toValidationChecklistTask(ValidationChecklistTaskFactoryWrapper wrapper) {
    ValidationChecklistTask validationChecklistTask = new ValidationChecklistTask();
    validationChecklistTask.setConcernedUser(wrapper.getConcernedUser());
    this.pushNotificationService.pushToUserAfterTransactionCommit(
        wrapper.getConcernedUser().getConcreteUser().getId() + QuestAppTypeEnum.ERP.toString(), "newTask", "New Task Received");
    validationChecklistTask.setChecklistTask(wrapper.getChecklistTask());
    validationChecklistTask.setCreationDate(new Date());
    validationChecklistTask.setSubject("Process "
        + wrapper.getChecklistTask().getProcessInstanceReachedCheckList()
        .getProcessChecklistDefinition()
        .getProcessStepDefinition().getProcessDefinition().getName()
        + " of deal " + wrapper.getChecklistTask().getProcessInstanceReachedCheckList()
        .getProcessInstanceReachedStep().getProcessInstance().getDeal().getDealShortName()
        + "( Step :" + wrapper.getChecklistTask().getProcessInstanceReachedCheckList()
        .getProcessChecklistDefinition().getProcessStepDefinition().getLabel() + " )");
    return validationChecklistTask;
  }

  public Task toValidationStepTask(ValidationStepTaskFactoryWrapper wrapper) {
    ValidationStepTask validationStepTask = new ValidationStepTask();
    validationStepTask.setValidator(wrapper.getConcernedUser());
    this.pushNotificationService.pushToUserAfterTransactionCommit(
        wrapper.getConcernedUser().getConcreteUser().getId() + QuestAppTypeEnum.ERP.toString(), "newTask", "New Task Received");
    validationStepTask.setProcessInstanceReachedStep(wrapper.getReachedStep());
    validationStepTask.setCreationDate(new Date());
    validationStepTask.setSubject("Process "
        + wrapper.getReachedStep().getProcessStepDefinition().getProcessDefinition().getName()
        + " of deal "
        + wrapper.getReachedStep().getProcessInstance().getDeal().getDealShortName() + "( Step :"
        + wrapper.getReachedStep().getProcessStepDefinition().getLabel() + " )");
    return validationStepTask;
  }

  public Task toFillMandatoryFieldsFormTask(FillFieldsFormTaskFactoryWrapper wrapper) {
    FillFieldsFormTask fieldsFormTask = new FillFieldsFormTask();
    fieldsFormTask.setConcernedUser(wrapper.getConcernedUser());
    this.pushNotificationService.pushToUserAfterTransactionCommit(
        wrapper.getConcernedUser().getConcreteUser().getId() + QuestAppTypeEnum.ERP.toString(), "newTask", "New Task Received");
    fieldsFormTask.setProcessInstanceFieldsForm(
        wrapper.getReachedStep().getProcessInstanceReachedFieldsForm());
    fieldsFormTask.setCreationDate(new Date());
    fieldsFormTask.setSubject(wrapper.getReachedStep()
        .getProcessInstanceReachedFieldsForm().getProcessMandatoryFieldsDefinition().getLabel()
        + " : Process "
        + wrapper.getReachedStep().getProcessStepDefinition().getProcessDefinition().getName()
        + " of deal "
        + wrapper.getReachedStep().getProcessInstance().getDeal().getDealShortName() + "( Step :"
        + wrapper.getReachedStep().getProcessStepDefinition().getLabel() + " )");
    return fieldsFormTask;
  }

  public Task toChecklistTask(ChecklistTaskFactoryWrapper wrapper) {
    ChecklistTask checklistTask = new ChecklistTask();
    checklistTask.setConcernedUser(wrapper.getConcernedUser());
    this.pushNotificationService.pushToUserAfterTransactionCommit(
        wrapper.getConcernedUser().getConcreteUser().getId() + QuestAppTypeEnum.ERP.toString(), "newTask", "New Task Received");
    checklistTask.setProcessInstanceReachedCheckList(
        wrapper.getReachedStep().getProcessInstanceReachedCheckList());
    checklistTask.setCreationDate(new Date());
    checklistTask.setSubject(wrapper.getReachedStep().getProcessInstanceReachedCheckList()
        .getProcessChecklistDefinition().getLabel() + " : Process "
        + wrapper.getReachedStep().getProcessStepDefinition().getProcessDefinition().getName()
        + " of deal "
        + wrapper.getReachedStep().getProcessInstance().getDeal().getDealShortName()
        + "( Step :" + wrapper.getReachedStep().getProcessStepDefinition().getLabel() + " )");

    return checklistTask;
  }

  public Task toUpdateDocumentRequest(UpdateDocumentRequestFactoryWrapper wrapper) {
    UpdateDocumentRequest updateDocumentRequest = new UpdateDocumentRequest(new Date());
    updateDocumentRequest.setConcernedUsers(new HashSet<>());
    updateDocumentRequest.setToBeObsolete(wrapper.getReplacedDocument());
    updateDocumentRequest.setRecentVersionList(new HashSet<>(wrapper.getRecentList()));
    updateDocumentRequest.setRequestedBy(wrapper.getRequestedBy());
    wrapper.getReachedArtifact().addUpdateDocumentRequest(updateDocumentRequest);
    Deal deal = wrapper.getReachedArtifact().getProcessInstanceReachedStep().getProcessInstance()
        .getDeal();
    deal.getDynamicDealTeam().getTeamMembers().stream()
        .filter(member -> wrapper.getReachedArtifact()
            .getProcessArtifactDefinition().getValidators().contains(member.getTeamMember()))
        .forEach(member -> {
          AIUser aReceiver = member.getConcreteUser();
          updateDocumentRequest.addConcernedUser(aReceiver);
        });
    if (wrapper.getReachedArtifact().getProcessArtifactDefinition()
        .isSuperAdminsIncludedAsValidators()) {
      List<AIUser> superAdminUserList = aiUserRepository.findBySuperAdminTrueAndDisabledFalse();
      for (AIUser aReceiver : superAdminUserList) {
        updateDocumentRequest.addConcernedUser(aReceiver);
      }
    }
    updateDocumentRequest.getConcernedUsers()
        .forEach(aValidator -> sendEditFileNotification(wrapper.getRequestedBy(), aValidator));
    updateDocumentRequest.setSubject("Process "
        + wrapper.getReachedArtifact().getProcessArtifactDefinition().getProcessStepDefinition()
        .getProcessDefinition().getName()
        + " of deal " + wrapper.getReachedArtifact().getProcessInstanceReachedStep()
        .getProcessInstance()
        .getDeal().getDealName());
    return updateDocumentRequest;
  }

  private void sendEditFileNotification(AIUser requestedBy, AIUser aReceiver) {
    this.pushNotificationService.pushToUserAfterTransactionCommit(aReceiver.getId() + QuestAppTypeEnum.ERP.toString(), "newTask",
        "Edit document request received from ".concat(requestedBy.getFullName()));
  }

  public Task toValidationTaskOpportunity(TaskOpportunityFactoryWrapper wrapper) {
    TaskOpportunityValidation opportunityTask = new TaskOpportunityValidation();
    opportunityTask.setCreationDate(new Date());
    opportunityTask.setSubject(
        "Task opportunity  Validation for Company: " + wrapper.getDealOpportunity().getCompanyOpportunity().getName());
    opportunityTask.setConcernedUser(wrapper.getConcernedUser());

    opportunityTask.setSpecificType(SpecificTaskTypeEnum.DEAL_VALIDATION_TASK);
    return opportunityTask;
  }

  public Task toEvaluationTaskOpportunity(TaskOpportunityFactoryWrapper wrapper) {
    TaskOpportunityEvaluation opportunityTask = new TaskOpportunityEvaluation();
    opportunityTask.setCreationDate(new Date());
    opportunityTask.setSubject(
        "Task opportunity  Validation for Company: " + wrapper.getDealOpportunity().getCompanyOpportunity().getName());
    opportunityTask.setConcernedUser(wrapper.getConcernedUser());
    opportunityTask.setSpecificType(SpecificTaskTypeEnum.DEAL_EVALUATION_TASK);

    return opportunityTask;
  }


}
