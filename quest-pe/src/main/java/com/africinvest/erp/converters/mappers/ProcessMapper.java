package com.africinvest.erp.converters.mappers;

import static java.util.stream.Collectors.toList;
import static java.util.stream.Collectors.toSet;

import com.africinvest.erp.agentic.model.deal.ProcessInstanceSummaryModelDTO;
import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.converters.mappers.formBuilder.SubmittedFormMapper;
import com.africinvest.erp.converters.mappers.services.CommonMapperService;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.workflow.*;
import com.africinvest.erp.dto.deliverables.MetricValueDto;
import com.africinvest.erp.dto.deliverables.MetricValueModelDto;
import com.africinvest.erp.dto.process.UpdateDocumentTaskDto;
import com.africinvest.erp.dto.workflow.*;
import com.africinvest.erp.enumerations.ProcessInstanceArtifactStateEnum;
import com.africinvest.erp.enumerations.ProcessInstanceStepStateEnum;
import com.africinvest.erp.enumerations.StepTypeEnum;
import com.africinvest.erp.enumerations.TaskStatusEnum;
import com.africinvest.erp.repository.company.CompanyKeyDateParameterRepository;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import com.africinvest.erp.repository.workflow.ProcessArtifactInstanceVersionRepository;
import com.africinvest.erp.service.formBuilder.FormBuilderService;
import com.africinvest.erp.service.process.IProcessInstanceService;
import java.util.*;
import org.mapstruct.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;

@Mapper(config = GlobalMapperConfig.class, uses = {
    AfricinvestEntityMapper.class,
    WorkflowDefinitionMapper.class,
    AIUserMapper.class,
    DealSnapshotMapper.class,
    ICApprovalMapper.class,
    ParameterMapper.class,
    DealCompanyParametersMapper.class,
    DealCompanyMapper.class,
    GICSMapper.class,
    CompanyMapper.class,
    SPVMapper.class,
    CustomChecklistMapper.class,
    DealOverviewMapper.class,
    SubmittedFormMapper.class,
    FundDocumentMapper.class,
    DocumentMapper.class,
    CommonMapperService.class,
    AddressMapper.class,
    LocationMapper.class,
    CurrencyMapper.class,
    TaskFormFieldsMapper.class,
    InvestmentEntityMapper.class,
    ProcessDefinitionMapper.class,
})
public abstract class ProcessMapper {

  protected static Comparator<ProcessCommentReplyDto> CommentDateComparator = (ProcessCommentReplyDto s1, ProcessCommentReplyDto s2) -> {
    Date d1 = s1.getDate();
    Date d2 = s2.getDate();
    return d1.compareTo(d2);
  };
  @Autowired
  public AIUserMapper aiUserMapper;
  @Autowired
  public AfricinvestEntityMapper africinvestEntityMapper;
  @Autowired
  public FundDocumentMapper fundDocumentMapper;
  @Autowired
  public DocumentMapper documentMapper;
  @Lazy
  @Autowired
  public IProcessInstanceService processInstanceService;
  @Lazy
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
  public ParameterRepository parameterRepository;
  @Autowired
  public CompanyKeyDateParameterRepository companyKeyDateParameterRepository;
  @Autowired
  public CustomChecklistMapper customChecklistMapper;
  @Autowired
  public ParameterMapper parameterMapper;
  @Autowired
  public DealCompanyParametersMapper dealCompanyParametersMapper;


  public abstract ProcessInstanceDto processInstanceToProcessInstanceDto(
      ProcessInstance processInstance);


  @Named("getStepsSize")
  public int getStepsSize(List<ProcessStepDefinition> steps) {
    return steps.size();
  }


  public abstract List<ProcessInstanceSummaryDto> retrievedProcessInstanceListToProcessInstanceSummaryDtoList(
      List<ProcessInstance> retrievedProcessInstanceList);

  @Mapping(target = "processDefinitionName", source = "processDefinition.name")
  @Mapping(target = "state",                 source = "state")
  @Mapping(target = "currentStepName",       expression = "java(getCurrentStepName(processInstance))")
  public abstract ProcessInstanceSummaryModelDTO processInstanceToProcessInstanceSummaryModelDto(ProcessInstance processInstance);

  public abstract List<ProcessInstanceSummaryModelDTO> processInstanceListToProcessInstanceSummaryModelDtoList(List<ProcessInstance> processInstances);

  public String getCurrentStepName(ProcessInstance processInstance) {
    if (processInstance.getProcessInstanceReachedSteps() == null
            || processInstance.getProcessInstanceReachedSteps().isEmpty()) {
      return null;
    }
    return processInstance.getProcessInstanceReachedSteps().stream()
            .filter(step -> step.getState() == ProcessInstanceStepStateEnum.PENDING)
            .map(step -> step.getProcessStepDefinition().getLabel())
            .findFirst()
            .orElse(null);
  }

  @Mapping(target = "reachedStepList", source = "processInstanceReachedSteps")
  @Mapping(target = "currentSteps", source = "processInstanceReachedSteps", qualifiedByName = "setProcessInstanceSummaryCurrentSteps")
  @Mapping(target = "totalStepNumber", source = "processDefinition.steps", qualifiedByName = "getStepsSize")
  public abstract ProcessInstanceSummaryDto processInstanceToProcessInstanceSummaryDto(
      ProcessInstance processInstance);

  @Mapping(source = "label", target = "label")
  @Mapping(source = "value", target = "value")
  @Mapping(source = "group", target = "group")
  @Mapping(source = "template", target = "template")
  public abstract MetricValueModelDto metricValueDtoToMetricValueModelDto(MetricValueDto metricValueDto);

  @Named("setProcessInstanceSummaryCurrentSteps")
  public List<ProcessInstanceReachedStepDto> setProcessInstanceSummaryCurrentSteps(
      List<ProcessInstanceReachedStep> processInstanceReachedSteps) {
    List<ProcessInstanceReachedStepDto> currentSteps = new ArrayList<>();
    for (ProcessInstanceReachedStep processInstanceReachedStep : processInstanceReachedSteps) {
      if (processInstanceReachedStep.getState().toString().equals("PENDING")) {
        currentSteps.add(
            processInstanceReachedStepToProcessInstanceReachedStepDto(processInstanceReachedStep));
      }
    }
    return currentSteps;
  }

  @Mapping(target = "processInstanceSummaryDto", source = "processInstance")
  @Mapping(target = "processLaunchedInstanceDto", source = "processInstance", qualifiedByName = "processInstanceToStepsStateSummary")
  public abstract ProcessLaunchedInstanceRevisionDto processInstanceToProcessLaunchedInstanceRevisionDto(
      ProcessInstance processInstance);

  public abstract List<ProcessInstanceReachedStepDto> processInstanceReachedStepListToProcessInstanceReachedStepDtoList(
      List<ProcessInstanceReachedStep> processInstanceReachedStepList);

  @Mapping(target = "stepName", source = "processStepDefinition.label")
  @Mapping(target = "reachedStepNumber", source = "processStepDefinition.rank")
  @Mapping(target = "reachedArtifactList", source = "processInstanceReachedArtifacts")
  @Mapping(target = "state", source = "processInstanceReachedStep", qualifiedByName = "setProcessInstanceReachedStepState")
  public abstract ProcessInstanceReachedStepDto processInstanceReachedStepToProcessInstanceReachedStepDto(
      ProcessInstanceReachedStep processInstanceReachedStep);


  @Named("setProcessInstanceReachedStepState")
  public String setProcessInstanceReachedStepState(
      ProcessInstanceReachedStep processInstanceReachedStep) {
    if (processInstanceReachedStep.getProcessStepDefinition().getType()
        .equals(StepTypeEnum.MANDATORY_FIELDS_fORM)) {
      return (processInstanceReachedStep.getProcessInstanceReachedFieldsForm().getState()
          .toString());
    } else if (processInstanceReachedStep.getProcessStepDefinition().getType()
        .equals(StepTypeEnum.CHECKLIST)) {
      return (processInstanceReachedStep.getProcessInstanceReachedCheckList().getState()
          .toString());
    } else if (processInstanceReachedStep.getProcessStepDefinition().getType()
        .equals(StepTypeEnum.DOCUMENTS)) {
      ProcessInstanceReachedArtifact artifactWaitingForValidation = processInstanceReachedStep.getProcessInstanceReachedArtifacts()
          .stream().filter(reachedArt -> processInstanceService.isUploadedArtifact(reachedArt))
          .findFirst()
          .orElse(null);
      if (artifactWaitingForValidation != null && !processInstanceReachedStep.getState().equals(
          ProcessInstanceStepStateEnum.FINISHED)) {
        return (ProcessInstanceArtifactStateEnum.WAITING_FOR_VALIDATION.toString());
      } else {
        return (processInstanceReachedStep.getState().toString());
      }
    } else {
      return (processInstanceReachedStep.getState().toString());
    }
  }

  public abstract List<ProcessInstanceReachedArtifactDto> processInstanceReachedArtifactListToProcessInstanceReachedArtifactDtoList(
      List<ProcessInstanceReachedArtifact> processInstanceReachedArtifactList);

  @Mapping(target = "artifactName", source = "processArtifactDefinition.label")
  @Mapping(target = "state", source = "processInstanceReachedArtifact", qualifiedByName = "setProcessInstanceReachedArtifactState")
  public abstract ProcessInstanceReachedArtifactDto processInstanceReachedArtifactToProcessInstanceReachedArtifactDto(
      ProcessInstanceReachedArtifact processInstanceReachedArtifact);

  @Named("setProcessInstanceReachedArtifactState")
  public String setProcessInstanceReachedArtifactState(
      ProcessInstanceReachedArtifact processInstanceReachedArtifact) {
    if (processInstanceReachedArtifact.getState().equals(ProcessInstanceArtifactStateEnum.VALIDATED)) {
      return ProcessInstanceArtifactStateEnum.VALIDATED.toString();
    } else if (processInstanceService.isUploadedArtifact(processInstanceReachedArtifact)) {
      return ProcessInstanceArtifactStateEnum.WAITING_FOR_VALIDATION.toString();
    } else {
      return ProcessInstanceArtifactStateEnum.WAITING_FOR_UPLOAD.toString();
    }
  }


  //  @Mapping(target = "processInstanceReachedSteps", source = "processInstanceReachedSteps", qualifiedByName = "processInstanceReachedStepListToReachedStepIncludeDocumentDtoList")
  @Mapping(target = "processDefinitionDto", source = "processDefinition")
  public abstract ProcessLaunchedInstanceDto processInstanceToProcessLaunchedInstanceDto(
      ProcessInstance processInstance);

  public abstract List<ReachedStepIncludeDocumentDto> processInstanceReachedStepListToReachedStepIncludeDocumentDtoList(
      List<ProcessInstanceReachedStep> processInstanceReachedStepList);

  @Mapping(target = "reachedArtifactList", source = "processInstanceReachedArtifacts")
  @Mapping(target = "stepName", source = "processStepDefinition.label")
  @Mapping(target = "onGoingRequest", source = "processInstanceReachedStep")
  @Mapping(target = "stepId", source = "id")
  @Mapping(target = "rank", source = "processStepDefinition.rank")
  @Mapping(target = "state", ignore = true)
  @BeanMapping(qualifiedByName = "completeProcessInstanceReachedStepToReachedStepIncludeDocumentDto")
  public abstract ReachedStepIncludeDocumentDto processInstanceReachedStepToReachedStepIncludeDocumentDto(
      ProcessInstanceReachedStep processInstanceReachedStep);

  @Named("completeProcessInstanceReachedStepToReachedStepIncludeDocumentDto")
  @AfterMapping
  public void completeProcessInstanceReachedStepToReachedStepIncludeDocumentDto(
      @MappingTarget ReachedStepIncludeDocumentDto reachedStepIncludeDocumentDto,
      ProcessInstanceReachedStep processInstanceReachedStep) {
    if (processInstanceReachedStep.getProcessStepDefinition().getType()
        .equals(StepTypeEnum.MANDATORY_FIELDS_fORM)) {
      FillFieldsFormTask fillFieldsFormTask = processInstanceReachedStep.getProcessInstanceReachedFieldsForm()
          .getFieldsFormTasks().stream().filter(task -> task.getSubmissionDate() != null)
          .findFirst().orElse(null);
      if (fillFieldsFormTask != null) {
        reachedStepIncludeDocumentDto.setAssigneeName(
            fillFieldsFormTask.getConcernedUser().getConcreteUser().getFullName());
        reachedStepIncludeDocumentDto.setSubmissionDate(fillFieldsFormTask.getSubmissionDate());
        ValidationFieldsFormTask validationFieldsFormTask = fillFieldsFormTask
            .getValidationFieldsFormTasks().stream()
            .filter(task -> task.getValidationDate() != null)
            .findFirst().orElse(null);
        if (validationFieldsFormTask != null) {
          reachedStepIncludeDocumentDto.setValidatorName(
              validationFieldsFormTask.getConcernedUser().getConcreteUser().getFullName());
          reachedStepIncludeDocumentDto.setValidationDate(
              validationFieldsFormTask.getValidationDate());
        }
      }
      reachedStepIncludeDocumentDto.setDealDetails(
          dealOverviewMapper.dealToDealDetailsDto(processInstanceReachedStep.getProcessInstance()
              .getDeal()));
      reachedStepIncludeDocumentDto.setCompanyDetails(
          companyMapper.companyToCompanyDetailsDto(processInstanceReachedStep.getProcessInstance()
              .getDeal().getCompany()));
      reachedStepIncludeDocumentDto.setState(
          processInstanceReachedStep.getProcessInstanceReachedFieldsForm().getState().toString());
    } else if (processInstanceReachedStep.getProcessStepDefinition().getType()
        .equals(StepTypeEnum.CHECKLIST)) {
      ChecklistTask checklistTask = processInstanceReachedStep.getProcessInstanceReachedCheckList()
          .getChecklistTasks()
          .stream().filter(task -> task.getSubmissionDate() != null).findFirst().orElse(null);
      if (checklistTask != null) {
        reachedStepIncludeDocumentDto.setAssigneeName(
            checklistTask.getConcernedUser().getConcreteUser().getFullName());
        reachedStepIncludeDocumentDto.setSubmissionDate(checklistTask.getSubmissionDate());
        ValidationChecklistTask validationChecklistTask = checklistTask
            .getValidationChecklistTasks().stream().filter(task -> task.getValidationDate() != null)
            .findFirst().orElse(null);
        if (validationChecklistTask != null) {
          reachedStepIncludeDocumentDto.setValidatorName(
              validationChecklistTask.getConcernedUser().getConcreteUser().getFullName());
          reachedStepIncludeDocumentDto.setValidationDate(
              validationChecklistTask.getValidationDate());
        }
      }
      reachedStepIncludeDocumentDto.setState(
          processInstanceReachedStep.getProcessInstanceReachedCheckList().getState().toString());
    } else if (processInstanceReachedStep.getProcessStepDefinition().getType()
        .equals(StepTypeEnum.DOCUMENTS)) {
      ProcessInstanceReachedArtifact artifactWaitingForValidation = processInstanceReachedStep.getProcessInstanceReachedArtifacts()
          .stream().filter(reachedArt -> processInstanceService.isUploadedArtifact(reachedArt))
          .findFirst()
          .orElse(null);
      if (artifactWaitingForValidation != null && !processInstanceReachedStep.getState().equals(
          ProcessInstanceStepStateEnum.FINISHED)) {
        reachedStepIncludeDocumentDto.setState(
            ProcessInstanceArtifactStateEnum.WAITING_FOR_VALIDATION.toString());
      } else {
        reachedStepIncludeDocumentDto.setState(processInstanceReachedStep.getState().toString());
      }
    } else if (processInstanceReachedStep.getProcessStepDefinition().getType()
        .equals(StepTypeEnum.VALIDATION)) {
      List<ValidationStepTask> validationStepTaskList = processInstanceReachedStep.getValidationStepTasks();
      ValidationStepTask validationStepTask =
          validationStepTaskList != null && !validationStepTaskList.isEmpty() ? validationStepTaskList.get(0) : null;
      if (validationStepTask != null) {
        reachedStepIncludeDocumentDto.setValidationDate(validationStepTask.getValidationDate());
        reachedStepIncludeDocumentDto.setValidatorName(validationStepTask.getValidator().getConcreteUser().getFullName());
      }
      reachedStepIncludeDocumentDto.setState(processInstanceReachedStep.getState().toString());
    }
  }

  @Mapping(target = "validators", source = "validationStepTasks", qualifiedByName = "setProcessOnGoingRequestDtoValidators")
  public abstract ProcessOnGoingRequestDto processInstanceReachedStepToProcessOnGoingRequestDto(
      ProcessInstanceReachedStep processInstanceReachedStep);

  @Named("setProcessOnGoingRequestDtoValidators")
  public Set<ProcessTaskResponseDto> setProcessOnGoingRequestDtoValidators(
      List<ValidationStepTask> validationStepTasks) {
    Set<ProcessTaskResponseDto> validatorList = new HashSet<>();
    for (ValidationStepTask validationStepTask : validationStepTasks) {
      ProcessTaskResponseDto processValidationTaskResponseDto = new ProcessTaskResponseDto();
      processValidationTaskResponseDto.setUser(
          workflowDefinitionMapper.teamMemberInstanceToTeamMemberInstanceDto(
              validationStepTask.getValidator()));
      processValidationTaskResponseDto.setValidResponse(
          validationStepTask.getStatus().equals(TaskStatusEnum.NOT_ANSWERED) ? null
              : validationStepTask.getStatus().equals(TaskStatusEnum.VALIDATED));
      validatorList.add(processValidationTaskResponseDto);
    }
    return validatorList;
  }

  public abstract List<ReachedArtifactIncludeDocumentDto> processInstanceReachedArtifactListToReachedArtifactIncludeDocumentDtoList(
      List<ProcessInstanceReachedArtifact> processInstanceReachedArtifactList);

  @Mapping(target = "artifactName", source = "processArtifactDefinition.label")
  @Mapping(target = "onGoingRequest", source = "processInstanceReachedArtifact")
  @Mapping(target = "required", source = "processArtifactDefinition.required")
  @Mapping(target = "versionDto", expression = "java( processInstanceReachedArtifactToProcessArtifactInstanceVersionDtoList(processInstanceReachedArtifact, true) )")
  @Mapping(target = "state", ignore = true)
  public abstract ReachedArtifactIncludeDocumentDto processInstanceReachedArtifactToReachedArtifactIncludeDocumentDto(
      ProcessInstanceReachedArtifact processInstanceReachedArtifact);

  @AfterMapping
  public void completeReachedArtifactIncludeDocumentDto(
      @MappingTarget ReachedArtifactIncludeDocumentDto reachedArtifactIncludeDocumentDto,
      ProcessInstanceReachedArtifact processInstanceReachedArtifact) {
    List<ProcessArtifactInstanceVersionDto> versionsWaitingFprValidation = reachedArtifactIncludeDocumentDto.getVersionDto()
        .stream().filter(
            processArtifactInstanceVersionDto -> !processArtifactInstanceVersionDto.getDocuments()
                .stream().filter(document -> document.getStatus()
                    .equals(ProcessInstanceArtifactStateEnum.WAITING_FOR_VALIDATION.toString()))
                .toList().isEmpty()).toList();
    if (!versionsWaitingFprValidation.isEmpty()) {
      reachedArtifactIncludeDocumentDto.setState(
          ProcessInstanceArtifactStateEnum.WAITING_FOR_VALIDATION.toString());
    } else {
      reachedArtifactIncludeDocumentDto.setState(
          processInstanceReachedArtifact.getState().toString());
    }
  }

  @Mapping(target = "uploaders", source = "uploadArtifactTasks", qualifiedByName = "setProcessOnGoingRequestDtoUploaders")
  @Mapping(target = "validators", source = "uploadArtifactTasks", qualifiedByName = "setProcessOnGoingRequestDtoValidatorsFromArtifact")
  @Mapping(target = "updateTasks", source = "updateDocumentRequests", qualifiedByName = "setProcessOnGoingRequestDtoUpdateTasks")
  public abstract ProcessOnGoingRequestDto processInstanceReachedArtifactToProcessOnGoingRequestDto(
      ProcessInstanceReachedArtifact processInstanceReachedArtifact);

  @Named("setProcessOnGoingRequestDtoUploaders")
  public Set<ProcessTaskResponseDto> setProcessOnGoingRequestDtoUploaders(
      List<UploadArtifactTask> uploadArtifactTasks) {
    Set<ProcessTaskResponseDto> uploaderList = new HashSet<>();
    for (UploadArtifactTask uploadArtifactTask : uploadArtifactTasks) {
      if (uploadArtifactTask.getStatus().equals(TaskStatusEnum.NOT_ANSWERED)) {
        ProcessTaskResponseDto processUploadTaskResponseDto = new ProcessTaskResponseDto();
        processUploadTaskResponseDto.setUser(
            workflowDefinitionMapper.teamMemberInstanceToTeamMemberInstanceDto(
                uploadArtifactTask.getConcernedUser()));
        processUploadTaskResponseDto
            .setValidResponse(
                (uploadArtifactTask.getStatus().equals(TaskStatusEnum.NOT_ANSWERED)) ? null
                    : uploadArtifactTask.getStatus().equals(TaskStatusEnum.VALIDATED));
        uploaderList.add(processUploadTaskResponseDto);
      }
    }
    return uploaderList;
  }

  @Named("setProcessOnGoingRequestDtoValidatorsFromArtifact")
  public Set<ProcessTaskResponseDto> setProcessOnGoingRequestDtoValidatorsFromArtifact(
      List<UploadArtifactTask> uploadArtifactTasks) {
    Set<ProcessTaskResponseDto> validatorList = new HashSet<>();
    for (UploadArtifactTask uploadArtifactTask : uploadArtifactTasks) {
      if (uploadArtifactTask.getStatus().equals(TaskStatusEnum.NOT_ANSWERED)) {
        for (ValidationArtifactTask validationArtifactTask : uploadArtifactTask.getValidationArtifactTasks()) {
          ProcessTaskResponseDto processValidationTaskResponseDto = new ProcessTaskResponseDto();
          processValidationTaskResponseDto.setUser(
              workflowDefinitionMapper.teamMemberInstanceToTeamMemberInstanceDto(
                  validationArtifactTask.getConcernedUser()));
          processValidationTaskResponseDto.setValidResponse(
              (validationArtifactTask.getStatus().equals(TaskStatusEnum.NOT_ANSWERED)) ? null
                  : validationArtifactTask.getStatus().equals(TaskStatusEnum.VALIDATED));
          validatorList.add(processValidationTaskResponseDto);
        }
      }
    }
    return validatorList;
  }

  @Named("setProcessOnGoingRequestDtoUpdateTasks")
  public Set<UpdateDocumentTaskDto> setProcessOnGoingRequestDtoUpdateTasks(
      List<UpdateDocumentRequest> updateDocumentRequests) {
    Set<UpdateDocumentTaskDto> updateTaskList = new HashSet<>();
    updateDocumentRequests.forEach(updateDocumentRequest -> {
      if (updateDocumentRequest.getValidated() == null) {
        UpdateDocumentTaskDto updateDocumentTaskDto = new UpdateDocumentTaskDto();
        updateDocumentTaskDto.setEditDocumentTaskId(updateDocumentRequest.getId());
        updateDocumentTaskDto.setId(updateDocumentRequest.getId());
        updateDocumentTaskDto.setCreatedBy(
            aiUserMapper.aiUsertoAIUserDto(updateDocumentRequest.getRequestedBy()));
        updateDocumentTaskDto.setValidators(updateDocumentRequest.getConcernedUsers().stream()
            .map(aiUser -> aiUserMapper.aiUsertoAIUserDto(aiUser)).collect(toSet()));
        updateDocumentTaskDto.setToBeObsolete(
            documentMapper.documentToDocumentDto(updateDocumentRequest.getToBeObsolete()));
        updateDocumentTaskDto.setRemovable(
            sessionBean.getUserId().equals(updateDocumentRequest.getRequestedBy().getId()));
        updateDocumentTaskDto.setRecentVersionList(
            updateDocumentRequest.getRecentVersionList().stream()
                .map(documentMapper::documentToDocumentDto).collect(toList()));
        updateTaskList.add(updateDocumentTaskDto);
      }
    });
    return updateTaskList;
  }

  public List<ProcessArtifactInstanceVersionDto> processInstanceReachedArtifactToProcessArtifactInstanceVersionDtoList(
      ProcessInstanceReachedArtifact processInstanceReachedArtifact,
      boolean isUploadPermittedForThisUser) {
    List<ProcessArtifactInstanceVersionDto> processArtifactInstanceVersionDtos = new ArrayList<>();
    ProcessArtifactInstanceVersionDto lastVersionDto = null;
    for (ProcessArtifactInstanceVersion version : processInstanceReachedArtifact.getValidatedVersions()) {
      ProcessArtifactInstanceVersionDto versionDto = new ProcessArtifactInstanceVersionDto();
      versionDto.setComment(version.getComment());
      versionDto.setUploadDate(version.getUploadDate());
      if (version.getUploader().getConcreteUser() != null) {
        versionDto.setUploader(version.getUploader().getConcreteUser().constructFullName());
      } else {
        versionDto.setUploader(version.getUploader().getConcreteUserGhost());
      }
      List<Document> documents = processArtifactInstanceVersionRepository.findAllDocuments(
          version.getId());
      List<ProcessDocumentDto> processDocumentDtoList = new ArrayList<>();
      for (Document document : documents) {
        ProcessDocumentDto processDocumentDto = documentToProcessDocumentDto(isUploadPermittedForThisUser, version,
            document);
        processDocumentDtoList.add(processDocumentDto);
      }
      versionDto.setDocuments(processDocumentDtoList);
      processArtifactInstanceVersionDtos.add(versionDto);
      if (lastVersionDto == null) {
        lastVersionDto = versionDto;
      }
      if (versionDto.getUploadDate().compareTo(lastVersionDto.getUploadDate()) > 0) {
        lastVersionDto = versionDto;
      }
    }
    if (lastVersionDto != null) {
      if (processInstanceReachedArtifact.getState() == ProcessInstanceArtifactStateEnum.VALIDATED) {
        for (ProcessDocumentDto aProcessDocumentDto : lastVersionDto.getDocuments()) {
          if (!aProcessDocumentDto.isObsolete()) {
            aProcessDocumentDto.setStatus("Validated");
          }
        }
      } else if (processInstanceReachedArtifact.getState()
          == ProcessInstanceArtifactStateEnum.PENDING) {
        UploadArtifactTask lastUploadTask = null;
        for (UploadArtifactTask anUploadTask : processInstanceReachedArtifact.getUploadArtifactTasks()) {
          if (lastUploadTask == null) {
            lastUploadTask = anUploadTask;
          }
          if (anUploadTask.getCreationDate().compareTo(lastUploadTask.getCreationDate()) > 0) {
            lastUploadTask = anUploadTask;
          }
        }
        String status =
            (lastUploadTask.getProcessArtifactInstanceVersion() == null) ? "Refused"
                : ProcessInstanceArtifactStateEnum.WAITING_FOR_VALIDATION.toString();
        for (ProcessDocumentDto aProcessDocumentDto : lastVersionDto.getDocuments()) {
          aProcessDocumentDto.setStatus(status);
        }
      }
      lastVersionDto.getDocuments().sort(Comparator.comparing(ProcessDocumentDto::getStatus)
          .thenComparing(ProcessDocumentDto::getUploadDate).reversed());
    }
    return processArtifactInstanceVersionDtos;
  }

  public ProcessDocumentDto documentToProcessDocumentDto(boolean isUploadPermittedForThisUser, ProcessArtifactInstanceVersion version,
      Document document) {
    ProcessDocumentDto processDocumentDto = new ProcessDocumentDto();
    processDocumentDto.setObsolete(document.isObsolete());
    processDocumentDto.setDescription(document.getDescription());
    processDocumentDto.setId(document.getId());
    processDocumentDto.setName(document.getName());
    processDocumentDto.setDocumentName(document.getDocumentName());
    Date uploadDate = document.getUploadDate();
    if (uploadDate == null) {
      uploadDate = version.getUploadDate();
    }
    processDocumentDto.setUploadDate(uploadDate);
    processDocumentDto.setUploader(
        (document.getOwner() != null) ? document.getOwner().getFullName()
            : document.getOwnerGhost());
    processDocumentDto.setStatus("Refused");
    processDocumentDto.setReasonOfRejection(version.getReasonOfRejection());
    processDocumentDto.setYear(document.getYear());
    processDocumentDto.setRelatedTo(
        documentMapper.documentToDocumentDto(document).getRelatedTo());
    processDocumentDto.setUpdatePermited(isUploadPermittedForThisUser);
    if (document.getCategories() != null && !document.getCategories().isEmpty()) {
      processDocumentDto.setCategories(
          fundDocumentMapper.edmCategoryToEdmCategoryDto(document.getCategories()));
    }
    return processDocumentDto;
  }

  @Named("processInstanceToStepsStateSummary")
  @Mapping(target = "processInstanceReachedSteps", source = "processInstanceReachedSteps", qualifiedByName = "processInstanceReachedStepListToReachedStepSummaryList")
  @Mapping(target = "processDefinitionDto", source = "processDefinition", qualifiedByName = "processDefinitionToProcessDefinitionSummary")
  public abstract ProcessLaunchedInstanceDto processInstanceToStepsStateSummary(
      ProcessInstance processInstance);

  @Named(value = "processInstanceReachedStepListToReachedStepSummaryList")
  @IterableMapping(qualifiedByName = "processInstanceReachedStepToReachedStepSummary")
  public abstract List<ReachedStepIncludeDocumentDto> processInstanceReachedStepListToReachedStepSummaryList(
      List<ProcessInstanceReachedStep> processInstanceReachedStepList);

  @Named(value = "processInstanceReachedStepToReachedStepSummary")
  @Mapping(target = "stepName", source = "processStepDefinition.label")
  @Mapping(target = "stepId", source = "id")
  @Mapping(target = "rank", source = "processStepDefinition.rank")
  @Mapping(target = "state", source = "processInstanceReachedStep", qualifiedByName = "setProcessInstanceReachedStepSummaryState")
  @Mapping(target = "comment", ignore = true)
  public abstract ReachedStepIncludeDocumentDto processInstanceReachedStepToReachedStepSummary(
      ProcessInstanceReachedStep processInstanceReachedStep);

  @Named("setProcessInstanceReachedStepSummaryState")
  public String setProcessInstanceReachedStepSummaryState(
      ProcessInstanceReachedStep processInstanceReachedStep) {
    if (processInstanceReachedStep.getProcessStepDefinition().getType()
        .equals(StepTypeEnum.MANDATORY_FIELDS_fORM)) {
      return processInstanceReachedStep.getProcessInstanceReachedFieldsForm().getState().toString();
    } else if (processInstanceReachedStep.getProcessStepDefinition().getType()
        .equals(StepTypeEnum.CHECKLIST)) {
      return processInstanceReachedStep.getProcessInstanceReachedCheckList().getState().toString();
    } else if (processInstanceReachedStep.getProcessStepDefinition().getType()
        .equals(StepTypeEnum.DOCUMENTS)) {
      ProcessInstanceReachedArtifact artifactWaitingForValidation = processInstanceReachedStep.getProcessInstanceReachedArtifacts()
          .stream().filter(reachedArt -> processInstanceService.isUploadedArtifact(reachedArt))
          .findFirst()
          .orElse(null);
      if (artifactWaitingForValidation != null && !processInstanceReachedStep.getState().equals(
          ProcessInstanceStepStateEnum.FINISHED)) {
        return ProcessInstanceArtifactStateEnum.WAITING_FOR_VALIDATION.toString();
      } else {
        return processInstanceReachedStep.getState().toString();
      }
    } else {
      return processInstanceReachedStep.getState().toString();
    }
  }

  @Named("processDefinitionToProcessDefinitionSummary")
  @Mapping(target = "processStepList", source = "steps", qualifiedByName = "processStepDefinitionListToProcessStepListSummary")
  @Mapping(target = "previousVersions", ignore = true)
  @Mapping(target = "workflow", ignore = true)
  public abstract ProcessDefinitionDto processDefinitionToProcessDefinitionSummary(
      ProcessDefinition processDefinition);

  @Named("processStepDefinitionListToProcessStepListSummary")
  @IterableMapping(qualifiedByName = "processStepDefinitionToProcessStepSummary")
  public abstract List<ProcessStepDto> processStepDefinitionListToProcessStepListSummary(
      List<ProcessStepDefinition> processStepDefinitionList);

  @Named("processStepDefinitionToProcessStepSummary")
  @Mapping(target = "description", ignore = true)
  @Mapping(target = "hasArtifacts", ignore = true)
  @Mapping(target = "type", ignore = true)
  @Mapping(target = "validators", ignore = true)
  @Mapping(target = "obsoleteSteps", ignore = true)
  @Mapping(target = "obsoleteArtifacts", ignore = true)
  @Mapping(target = "processMandatoryFieldsDefinition", ignore = true)
  public abstract ProcessStepDto processStepDefinitionToProcessStepSummary(
      ProcessStepDefinition processStepDefinition);

  @Mapping(target = "userGhost", source = "user.uniqueName")
  @Mapping(target = "userDto", source = "user", qualifiedByName = "aiUserToSimpleAIUserDto")
  @Mapping(target = "replies", source = "processCommentReplyList", qualifiedByName = "setProcessCommentDtoReplies")
  public abstract ProcessCommentDto processCommentToProcessCommentDto(
      ProcessComment processComment);

  @Named("setProcessCommentDtoReplies")
  public List<ProcessCommentReplyDto> setProcessCommentDtoReplies(
      List<ProcessCommentReply> processCommentReplyList) {
    List<ProcessCommentReplyDto> replies = new ArrayList<>();
    for (ProcessCommentReply processCommentReply : processCommentReplyList) {
      replies.add(this.processCommentReplyToProcessCommentReplyDto(processCommentReply));
    }
    replies.sort(CommentDateComparator);
    return replies;
  }

  @Mapping(target = "userDto", source = "user", qualifiedByName = "aiUserToSimpleAIUserDto")
  @Mapping(target = "repliedTo", source = "repliedTo", qualifiedByName = "aiUserToSimpleAIUserDto")
  @Mapping(target = "userGhost", source = "processCommentReply", qualifiedByName = "setProcessCommentReplyDtoUserGhost")
  @Mapping(target = "repliedToGhost", source = "processCommentReply", qualifiedByName = "setProcessCommentReplyDtoRepliedToGhost")
  public abstract ProcessCommentReplyDto processCommentReplyToProcessCommentReplyDto(
      ProcessCommentReply processCommentReply);

  @Named("setProcessCommentReplyDtoUserGhost")
  public String setProcessCommentReplyDtoUserGhost(ProcessCommentReply processCommentReply) {
    return processCommentReply.getUser() != null ? processCommentReply.getUser().getUniqueName()
        : processCommentReply.getUserGhost();
  }

  @Named("setProcessCommentReplyDtoRepliedToGhost")
  public String setProcessCommentReplyDtoRepliedToGhost(ProcessCommentReply processCommentReply) {
    return processCommentReply.getRepliedTo() != null ? processCommentReply.getRepliedTo()
        .getUniqueName() : processCommentReply.getRepliedToGhost();
  }

  @Mapping(target = "uploader", source = "owner.fullName")
  @Mapping(target = "updatePermited", constant = "true")
  @Mapping(target = "status", constant = "Validated")
  public abstract ProcessDocumentDto documentToValidatedProcessDocumentDto(Document document);


}
