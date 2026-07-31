package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.converters.mappers.followUp.FollowUpMapper;
import com.africinvest.erp.converters.mappers.mission.ExpenseMapper;
import com.africinvest.erp.converters.mappers.mission.MissionMapper;
import com.africinvest.erp.converters.mappers.mission.MissionRequestMapper;
import com.africinvest.erp.domain.grantManagement.GrantTask;
import com.africinvest.erp.domain.task.*;
import com.africinvest.erp.domain.workflow.*;
import com.africinvest.erp.dto.configuration.DynamicRoleBasedAccessConfigurationDto;
import com.africinvest.erp.dto.fundRaising.EventCalendarDto;
import com.africinvest.erp.dto.task.*;
import com.africinvest.erp.enumerations.EventCalendarCategoryEnum;
import com.africinvest.erp.enumerations.grantmanagement.GrantStatusEnum;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.repository.company.CompanyKeyDateParameterRepository;
import com.africinvest.erp.repository.deal.ICApprovalInstrumentTypeRepository;
import com.africinvest.erp.repository.grantmanagement.GrantRepository;
import com.africinvest.erp.repository.grantmanagement.IUnlockRequestRepository;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import com.africinvest.erp.repository.task.DeliverableTaskDispatchRepository;
import com.africinvest.erp.repository.task.DeliverableTaskInstanceRepository;
import com.africinvest.erp.repository.task.DeliverableTaskInstanceValidationRepository;
import com.africinvest.erp.repository.workflow.ProcessArtifactInstanceVersionRepository;
import com.africinvest.erp.service.Deal.IDealService;
import com.africinvest.erp.service.formBuilder.FormBuilderService;
import com.africinvest.erp.service.process.IProcessInstanceService;
import com.africinvest.erp.service.process.IProcessUploadTasksService;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import org.jsoup.Jsoup;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

@Mapper(config = GlobalMapperConfig.class, uses = {AIUserMapper.class, DocumentMapper.class, FundDocumentMapper.class,
    RoleBasedAccessConfigurationMapper.class, MissionMapper.class, ExpenseMapper.class, MissionRequestMapper.class, DealCompanyMapper.class,
    FollowUpMapper.class, DealOverviewMapper.class, CustomChecklistMapper.class, TaskFormFieldsMapper.class, ProcessMapper.class
})
public abstract class TaskMapper {

  @Autowired
  public AIUserMapper aiUserMapper;
  @Autowired
  public AfricinvestEntityMapper africinvestEntityMapper;
  @Autowired
  public FundDocumentMapper fundDocumentMapper;
  @Autowired
  public DocumentMapper documentMapper;
  @Autowired
  public IProcessInstanceService processInstanceService;
  @Autowired
  public FormBuilderService formBuilderService;
  @Autowired
  public ProcessArtifactInstanceVersionRepository processArtifactInstanceVersionRepository;
  @Autowired
  public DealOverviewMapper dealOverviewMapper;
  @Autowired
  public CompanyMapper companyMapper;
  @Autowired
  public WorkflowDefinitionMapper workflowDefinitionMapper;
  @Autowired
  public SessionBean sessionBean;
  @Autowired
  public ICApprovalInstrumentTypeRepository icApprovalInstrumentTypeRepository;
  @Autowired
  public ParameterRepository parameterRepository;
  @Autowired
  public CompanyKeyDateParameterRepository companyKeyDateParameterRepository;
  @Autowired
  public CustomChecklistMapper customChecklistMapper;
  @Autowired
  public ParameterMapper parameterMapper;
  @Autowired
  public DealCompanyParametersMapper dealCompanyParametersMapper;
  @Autowired
  public IProcessUploadTasksService processUploadTasksService;
  @Autowired
  protected RoleBasedAccessConfigurationMapper roleBasedAccessConfigurationMapper;
  @Autowired
  protected IDealService dealService;
  @Autowired
  protected DeliverableTaskDispatchRepository deliverableTaskDispatchRepository;
  @Autowired
  protected DeliverableTaskInstanceRepository deliverableTaskInstanceRepository;
  @Autowired
  protected DeliverableTaskInstanceValidationRepository deliverableTaskInstanceValidationRepository;
  @Autowired
  protected GrantRepository grantRepository;
  @Autowired
  protected IUnlockRequestRepository iUnlockRequestRepository;

  @Mapping(target = "deadline", source = "deadlineDate")
  public abstract ManualTask manualTaskDtoToManualTask(ManualTaskDto manualTaskDto);


  @Mapping(target = "deadlineDate", source = "deadline")
  @Mapping(target = "type", source = "specificType")
  @Mapping(target = "fundDocumentAccessConfigDto", source = "documentAccessConfig")
  @Mapping(target = "description", source = "description", qualifiedByName = "parseDescription")
  @Mapping(target = "currentAccessRightConfiguration", source = "manualTask", qualifiedByName = "setCurrentAccessRightConfigurationFromRelatedDeal")
  public abstract ManualTaskDto manualTaskToManualTaskDto(ManualTask manualTask);

  @Named("setCurrentAccessRightConfigurationFromRelatedDeal")
  public DynamicRoleBasedAccessConfigurationDto setCurrentAccessRightConfigurationFromRelatedDeal(ManualTask manualTask) {
    if (manualTask.getRelatedDeal() != null && manualTask.getRelatedDeal().getDynamicRoleBasedAccessConfiguration() != null) {
      return roleBasedAccessConfigurationMapper.dynamicRoleBasedAccessConfigurationToDynamicRoleBasedAccessConfigurationDto(
          manualTask.getRelatedDeal().getDynamicRoleBasedAccessConfiguration());
    } else if (manualTask.getRelatedEntity() != null && manualTask.getRelatedEntity().getDynamicRoleBasedAccessConfiguration() != null) {
      return roleBasedAccessConfigurationMapper.dynamicRoleBasedAccessConfigurationToDynamicRoleBasedAccessConfigurationDto(
          manualTask.getRelatedEntity().getDynamicRoleBasedAccessConfiguration());
    } else {
      return null;
    }
  }

  @Named("parseDescription")
  public String parseDescription(String description) {
    return description == null ? null : Jsoup.parse(description).text();
  }

  public List<EventCalendarDto> manualTaskToEventCalendarDtoList(ManualTask manualTask) {
    List<EventCalendarDto> dtos = new ArrayList<>();
    EventCalendarDto dtoStart = new EventCalendarDto();
    StringBuilder startEventTitleSB = new StringBuilder();
    if (manualTask.getDeadline() != null) {
      dtoStart.setStart(manualTask.getDeadline());
      dtoStart.setEnd(manualTask.getDeadline());
    }
    if (manualTask.getSubject() != null) {
      startEventTitleSB.append(manualTask.getSubject());
    }
    dtoStart.setTitle(startEventTitleSB.toString());
    dtoStart.setType(EventCalendarCategoryEnum.TASK);
    dtos.add(dtoStart);
    return dtos;
  }

  public List<EventCalendarDto> dynamicValidationRequestDtoToEventCalendarDtoList(DynamicValidationRequestDto dynamicValidationRequestDto) {
    List<EventCalendarDto> dtos = new ArrayList<>();
    EventCalendarDto dtoStart = new EventCalendarDto();
    StringBuilder startEventTitleSB = new StringBuilder();
    if (dynamicValidationRequestDto.getCreationDate() != null) {
      dtoStart.setStart(dynamicValidationRequestDto.getCreationDate());
      dtoStart.setEnd(dynamicValidationRequestDto.getCreationDate());
    }
    if (dynamicValidationRequestDto.getRequestedStatus() != null) {
      startEventTitleSB.append(dynamicValidationRequestDto.getDealName()).append("_");
    }
    if (dynamicValidationRequestDto.getWorkflowInstance() != null) {
      startEventTitleSB.append("From ").append(dynamicValidationRequestDto.getWorkflowInstance().getCurrentStatus().getLabel()).append("_");
    }
    if (dynamicValidationRequestDto.getRequestedStatus() != null) {
      startEventTitleSB.append("To ").append(dynamicValidationRequestDto.getRequestedStatus().getLabel());
    }
    dtoStart.setTitle(startEventTitleSB.toString());
    dtoStart.setType(EventCalendarCategoryEnum.VALIDATION_REQUEST);
    dtos.add(dtoStart);
    return dtos;
  }

  public List<EventCalendarDto> dynamicMoreInformationRequestDtoToEventCalendarDtoList(
      DynamicMoreInformationRequestDto dynamicMoreInformationRequestDto) {
    List<EventCalendarDto> dtos = new ArrayList<>();
    EventCalendarDto dtoStart = new EventCalendarDto();
    StringBuilder startEventTitleSB = new StringBuilder();
    if (dynamicMoreInformationRequestDto.getCreationDate() != null) {
      dtoStart.setStart(dynamicMoreInformationRequestDto.getCreationDate());
      dtoStart.setEnd(dynamicMoreInformationRequestDto.getCreationDate());
    }
    if (dynamicMoreInformationRequestDto.getDynamicValidationRequest() != null) {
      startEventTitleSB.append(dynamicMoreInformationRequestDto.getDynamicValidationRequest().getDealName()).append("_");
    }
    if (dynamicMoreInformationRequestDto.getDynamicValidationRequest() != null) {
      startEventTitleSB.append("From ").append(dynamicMoreInformationRequestDto.getDynamicValidationRequest()
          .getWorkflowInstance().getCurrentStatus().getLabel()).append("_");
      startEventTitleSB.append("To ").append(dynamicMoreInformationRequestDto.getDynamicValidationRequest().getRequestedStatus()
          .getLabel());
    }
    dtoStart.setTitle(startEventTitleSB.toString());
    dtoStart.setType(EventCalendarCategoryEnum.MORE_INFORMATION_REQUEST);
    dtos.add(dtoStart);
    return dtos;
  }

  @Mapping(target = "creationDate", ignore = true)
  public abstract DelegationTask delegationTaskDtoToDelegationTask(DelegationTaskDto delegationTaskDto);


  @Mapping(target = "type", source = "specificType")
  @Mapping(target = "relatedToName", source = "relatedTo")
  @Mapping(target = "typeOfRelatedTo", source = "relatedToType")
  @Mapping(target = "relatedTo", ignore = true)
  @Mapping(target = "creationDate", ignore = true)
  @Mapping(target = "delegated", ignore = true)
  @Mapping(target = "archived", ignore = true)
  public abstract UpdateDocumentDto updateTaskToUpdateDocumentTaskDto(UpdateTask updateTask);

  @Mapping(target = "missionRequestDto", source = "missionRequest")
  @Mapping(target = "missionDto", source = "mission")
  @Mapping(target = "deadlineDate", source = "deadline")
  @Mapping(target = "type", source = "specificType")
  public abstract MissionTaskDto missionTaskToMissionTaskDto(MissionTask missionTask);

  @Mapping(target = "missionRequest", source = "missionRequestDto")
  @Mapping(target = "mission", source = "missionDto")
  @Mapping(target = "deadline", source = "deadlineDate")
  @Mapping(target = "specificType", source = "type")
  public abstract MissionTask missionTaskDtoToMissionTask(MissionTaskDto missionTaskDto);

  @Mapping(target = "expenseDto", source = "expense")
  @Mapping(target = "deadlineDate", source = "deadline")
  @Mapping(target = "type", source = "specificType")
  public abstract ExpenseTaskDto expenseTaskToExpenseTaskDto(ExpenseTask expenseTask);

  @Mapping(target = "expense", source = "expenseDto")
  @Mapping(target = "deadline", source = "deadlineDate")
  @Mapping(target = "specificType", source = "type")
  public abstract ExpenseTask expenseTaskDtoToExpenseTask(ExpenseTaskDto expenseTaskDto);

  @Mapping(target = "relatedTo", source = "task")
  @Mapping(target = "deadlineDate", source = "deadline")
  @Mapping(target = "type", source = "specificType")
  @Mapping(target = "createdBy", source = "createdBy", qualifiedByName = "aiUserToSimpleAIUserDto")
  public abstract TaskDto taskToTaskDto(Task task);


  @Transactional
  public List<TaskRelatedEntityDto> getRelatedToByTaskType(Task task) throws DealNotFoundException {
    List<TaskRelatedEntityDto> relatedTo = new ArrayList<>();

    if (task instanceof ManualTask manualTask) {
      addManualTaskRelatedEntities(manualTask, relatedTo);
    } else if (task instanceof DeliverableTaskDispatch taskDispatch) {
      addDeliverableTaskDispatchRelatedEntities(taskDispatch, relatedTo);
    } else if (task instanceof DeliverableTaskInstance taskInstance) {
      addDeliverableTaskInstanceRelatedEntity(taskInstance, relatedTo);
    } else if (task instanceof DeliverableTaskInstanceValidation taskInstanceValidation) {
      addDeliverableTaskInstanceValidationRelatedEntity(taskInstanceValidation, relatedTo);
    } else if (task instanceof DynamicValidationRequest dvr) {
      addDynamicValidationRequestRelatedEntity(dvr, relatedTo);
    } else if (task instanceof DynamicMoreInformationRequest dmir) {
      addDynamicMoreInformationRequestRelatedEntity(dmir, relatedTo);
    } else if (task instanceof UploadArtifactTask uploadTask) {
      addUploadArtifactTaskRelatedEntity(uploadTask, relatedTo);
    } else if (task instanceof ValidationArtifactTask validationArtifactTask) {
      addValidationArtifactTaskRelatedEntity(validationArtifactTask, relatedTo);
    } else if (task instanceof ValidationStepTask validationStepTask) {
      addValidationStepTaskRelatedEntity(validationStepTask, relatedTo);
    } else if (task instanceof UpdateDocumentRequest updateDocReq) {
      addUpdateDocumentRequestRelatedEntity(updateDocReq, relatedTo);
    } else if (task instanceof FillFieldsFormTask fillFieldsFormTask) {
      addFillFieldsFormTaskRelatedEntity(fillFieldsFormTask, relatedTo);
    } else if (task instanceof ValidationFieldsFormTask validationFieldsFormTask) {
      addValidationFieldsFormTaskRelatedEntity(validationFieldsFormTask, relatedTo);
    } else if (task instanceof ChecklistTask checklistTask) {
      addChecklistTaskRelatedEntity(checklistTask, relatedTo);
    } else if (task instanceof ValidationChecklistTask validationChecklistTask) {
      addValidationChecklistTaskRelatedEntity(validationChecklistTask, relatedTo);
    } else if (task instanceof MissionTask) {
      relatedTo.add(new TaskRelatedEntityDto());
    } else if (task instanceof GrantTask grantTask) {
      addGrantTaskRelatedEntity(grantTask, relatedTo);
    }

    return relatedTo;
  }

  public void addManualTaskRelatedEntities(ManualTask manualTask, List<TaskRelatedEntityDto> relatedTo)
      throws DealNotFoundException {
    if (manualTask.getRelatedEntity() != null) {
      relatedTo.add(new TaskRelatedEntityDto(
          africinvestEntityMapper.africinvestEntityToAfricinvestEntityDtowithNoExtraDetails(
              manualTask.getRelatedEntity())));
    }
    if (manualTask.getRelatedDeal() != null) {
      relatedTo.add(new TaskRelatedEntityDto(
          dealService.getDealShortName(manualTask.getRelatedDeal().getId())));
    }
  }

  public void addDeliverableTaskDispatchRelatedEntities(DeliverableTaskDispatch taskDispatch, List<TaskRelatedEntityDto> relatedTo) {
    taskDispatch = deliverableTaskDispatchRepository.findById(taskDispatch.getId()).orElse(null);
    if (taskDispatch != null) {
      relatedTo.addAll(taskDispatch.getCompaniesValidators().stream()
          .map(company -> new TaskRelatedEntityDto(
              africinvestEntityMapper.africinvestEntityToAfricinvestEntityDto(company)))
          .collect(Collectors.toList()));
    }
  }

  public void addDeliverableTaskInstanceRelatedEntity(DeliverableTaskInstance taskInstance, List<TaskRelatedEntityDto> relatedTo) {
    taskInstance = deliverableTaskInstanceRepository.findById(taskInstance.getId()).orElse(null);
    if (taskInstance != null) {
      relatedTo.add(new TaskRelatedEntityDto(
          africinvestEntityMapper.africinvestEntityToAfricinvestEntityDto(
              taskInstance.getCompanyValidator())));
    }
  }

  public void addDeliverableTaskInstanceValidationRelatedEntity(DeliverableTaskInstanceValidation taskInstanceValidation,
      List<TaskRelatedEntityDto> relatedTo) {
    taskInstanceValidation = deliverableTaskInstanceValidationRepository.findById(taskInstanceValidation.getId())
        .orElse(null);
    if (taskInstanceValidation != null) {
      relatedTo.add(new TaskRelatedEntityDto(
          africinvestEntityMapper.africinvestEntityToAfricinvestEntityDto(
              taskInstanceValidation.getDeliverableTaskInstance().getCompanyValidator())));
    }
  }

  public void addDynamicValidationRequestRelatedEntity(DynamicValidationRequest dvr, List<TaskRelatedEntityDto> relatedTo)
      throws DealNotFoundException {
    relatedTo.add(new TaskRelatedEntityDto(dealService.getDealShortName(
        dvr.getWorkflowInstance().getDynamicLifeCycle().getDeal().getId())));
  }

  public void addDynamicMoreInformationRequestRelatedEntity(DynamicMoreInformationRequest dmir, List<TaskRelatedEntityDto> relatedTo)
      throws DealNotFoundException {
    relatedTo.add(new TaskRelatedEntityDto(dealService.getDealShortName(
        dmir.getDynamicValidationRequest().getWorkflowInstance().getDynamicLifeCycle().getDeal()
            .getId())));
  }

  public void addUploadArtifactTaskRelatedEntity(UploadArtifactTask uploadTask, List<TaskRelatedEntityDto> relatedTo)
      throws DealNotFoundException {
    relatedTo.add(new TaskRelatedEntityDto(dealService.getDealShortName(
        uploadTask.getProcessInstanceReachedArtifact().getProcessInstanceReachedStep()
            .getProcessInstance().getDeal().getId())));
  }

  public void addValidationArtifactTaskRelatedEntity(ValidationArtifactTask validationArtifactTask, List<TaskRelatedEntityDto> relatedTo)
      throws DealNotFoundException {
    relatedTo.add(new TaskRelatedEntityDto(dealService.getDealShortName(
        validationArtifactTask.getUploadArtifactTask().getProcessInstanceReachedArtifact()
            .getProcessInstanceReachedStep().getProcessInstance().getDeal().getId())));
  }

  public void addValidationStepTaskRelatedEntity(ValidationStepTask validationStepTask, List<TaskRelatedEntityDto> relatedTo)
      throws DealNotFoundException {
    relatedTo.add(new TaskRelatedEntityDto(dealService.getDealShortName(
        validationStepTask.getProcessInstanceReachedStep().getProcessInstance().getDeal()
            .getId())));
  }

  public void addUpdateDocumentRequestRelatedEntity(UpdateDocumentRequest updateDocReq, List<TaskRelatedEntityDto> relatedTo)
      throws DealNotFoundException {
    relatedTo.add(new TaskRelatedEntityDto(dealService.getDealShortName(
        updateDocReq.getProcessInstanceReachedArtifact().getProcessInstanceReachedStep()
            .getProcessInstance().getDeal().getId())));
  }

  public void addFillFieldsFormTaskRelatedEntity(FillFieldsFormTask fillFieldsFormTask, List<TaskRelatedEntityDto> relatedTo)
      throws DealNotFoundException {
    relatedTo.add(new TaskRelatedEntityDto(dealService.getDealShortName(
        fillFieldsFormTask.getProcessInstanceFieldsForm().getProcessInstanceReachedStep()
            .getProcessInstance().getDeal().getId())));
  }

  public void addValidationFieldsFormTaskRelatedEntity(ValidationFieldsFormTask validationFieldsFormTask,
      List<TaskRelatedEntityDto> relatedTo)
      throws DealNotFoundException {
    relatedTo.add(new TaskRelatedEntityDto(dealService.getDealShortName(
        validationFieldsFormTask.getFieldsFormTask().getProcessInstanceFieldsForm()
            .getProcessInstanceReachedStep().getProcessInstance().getDeal().getId())));
  }

  public void addChecklistTaskRelatedEntity(ChecklistTask checklistTask, List<TaskRelatedEntityDto> relatedTo)
      throws DealNotFoundException {
    relatedTo.add(new TaskRelatedEntityDto(dealService.getDealShortName(
        checklistTask.getProcessInstanceReachedCheckList().getProcessInstanceReachedStep()
            .getProcessInstance().getDeal().getId())));
  }

  public void addValidationChecklistTaskRelatedEntity(ValidationChecklistTask validationChecklistTask, List<TaskRelatedEntityDto> relatedTo)
      throws DealNotFoundException {
    relatedTo.add(new TaskRelatedEntityDto(dealService.getDealShortName(
        validationChecklistTask.getChecklistTask().getProcessInstanceReachedCheckList()
            .getProcessInstanceReachedStep().getProcessInstance().getDeal().getId())));
  }

  public void addGrantTaskRelatedEntity(GrantTask grantTask, List<TaskRelatedEntityDto> relatedTo) {
    GrantStatusEnum status = iUnlockRequestRepository.findUnlockRequestHistoryStatusByTaskId(grantTask.getId());
    relatedTo.add(
        new TaskRelatedEntityDto(grantRepository.findBenefitGrantDecisionNumberByUnlockRequestHistory_Steps_Tasks_Id(grantTask.getId()),
            status));
  }


}
