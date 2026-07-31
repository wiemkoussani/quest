package com.africinvest.erp.converters.mappers;


import static java.util.stream.Collectors.toList;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.converters.mappers.followUp.FollowUpMapper;
import com.africinvest.erp.converters.mappers.mission.ExpenseMapper;
import com.africinvest.erp.converters.mappers.mission.MissionMapper;
import com.africinvest.erp.converters.mappers.mission.MissionRequestMapper;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.parameter.OverviewFields;
import com.africinvest.erp.domain.workflow.*;
import com.africinvest.erp.dto.checklist.ChecklistDataDto;
import com.africinvest.erp.dto.company.CompanyDetailsDto;
import com.africinvest.erp.dto.deal.DealDetailsDto;
import com.africinvest.erp.dto.deal.overview.DealCustomOverviewsDtos;
import com.africinvest.erp.dto.process.UpdateDocumentTaskDto;
import com.africinvest.erp.dto.process.UploadArtifactTaskGroupHeaderDto;
import com.africinvest.erp.dto.task.*;
import com.africinvest.erp.dto.workflow.*;
import com.africinvest.erp.enumerations.ProcessTaskTypeEnum;
import com.africinvest.erp.enumerations.SpecificTaskTypeEnum;
import com.africinvest.erp.enumerations.TaskStatusEnum;
import com.africinvest.erp.repository.company.CompanyKeyDateParameterRepository;
import com.africinvest.erp.repository.grantmanagement.GrantRepository;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import com.africinvest.erp.repository.workflow.ProcessArtifactInstanceVersionRepository;
import com.africinvest.erp.service.Deal.IDealService;
import com.africinvest.erp.service.formBuilder.FormBuilderService;
import com.africinvest.erp.service.formBuilder.IDealFormBuilderService;
import com.africinvest.erp.service.process.IProcessDealDataIntegrityService;
import com.africinvest.erp.service.process.IProcessDealStaticFieldsDataIntegrityService;
import com.africinvest.erp.service.process.IProcessInstanceService;
import com.africinvest.erp.service.process.IProcessUploadTasksService;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.mapstruct.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;

@Mapper(config = GlobalMapperConfig.class, uses = {AIUserMapper.class, DocumentMapper.class, FundDocumentMapper.class,
    RoleBasedAccessConfigurationMapper.class, MissionMapper.class, ExpenseMapper.class, MissionRequestMapper.class, DealCompanyMapper.class,
    FollowUpMapper.class, DealOverviewMapper.class, CustomChecklistMapper.class, TaskFormFieldsMapper.class, ProcessMapper.class,
    ProcessDefinitionMapper.class
})
public abstract class ProcessTasksMapper {

  @Autowired
  public AIUserMapper aiUserMapper;
  @Autowired
  public AfricinvestEntityMapper africinvestEntityMapper;
  @Autowired
  public FundDocumentMapper fundDocumentMapper;
  @Autowired
  public DocumentMapper documentMapper;
  @Autowired
  public IProcessDealDataIntegrityService processDealDataIntegrityService;
  @Autowired
  public IProcessDealStaticFieldsDataIntegrityService processDealStaticFieldsDataIntegrityService;
  @Lazy
  @Autowired
  public IProcessInstanceService processInstanceService;
  @Autowired
  public FormBuilderService formBuilderService;
  @Autowired
  public IDealFormBuilderService dealFormBuilderService;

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
  @Autowired
  public TaskFormFieldsMapper taskFormFieldsMapper;
  @Lazy
  @Autowired
  public IProcessUploadTasksService processUploadTasksService;
  @Autowired
  protected IDealService dealService;
  @Autowired
  protected GrantRepository grantRepository;


  //UploadArtifactTask
  public List<UploadArtifactTaskGroupHeaderDto> uploadArtifactTaskListToUploadArtifactTaskGroupHeaderDtoList(
      List<UploadArtifactTask> uploadArtifactTaskList) {
    List<UploadArtifactTaskGroupHeaderDto> result = new ArrayList<>();
    Map<ProcessInstanceReachedStep, List<UploadArtifactTask>> stepToArtifacts = processUploadTasksService.getProcessInstanceReachedStepToUploadArtifactMap(
        uploadArtifactTaskList);
    for (Map.Entry<ProcessInstanceReachedStep, List<UploadArtifactTask>> entry : stepToArtifacts.entrySet()) {
      if (entry.getValue().get(0).getProcessInstanceReachedArtifact()
          .getProcessInstanceReachedStep()
          .getProcessInstance().getDeal() == null) {
        continue;
      }
      UploadArtifactTaskGroupHeaderDto aTaskHeader = new UploadArtifactTaskGroupHeaderDto();
      aTaskHeader.setStep(entry.getValue().get(0).getProcessInstanceReachedArtifact()
          .getProcessArtifactDefinition().getProcessStepDefinition().getLabel());
      aTaskHeader.setProcess(entry.getValue().get(0).getProcessInstanceReachedArtifact()
          .getProcessArtifactDefinition().getProcessStepDefinition().getProcessDefinition()
          .getName());
      aTaskHeader.setDeal(entry.getValue().get(0).getProcessInstanceReachedArtifact()
          .getProcessInstanceReachedStep().getProcessInstance().getDeal().getDealShortName());

      ArrayList taskIds = new ArrayList<Long>();
      for (UploadArtifactTask uploadArtifactTask : entry.getValue()) {
        aTaskHeader = this.uploadArtifactTaskToUploadArtifactTaskGroupHeaderDto(uploadArtifactTask);
        taskIds.add(uploadArtifactTask.getId());
        aTaskHeader.setProcessType(ProcessTaskTypeEnum.UPLOAD_ARTIFACT);
        if (uploadArtifactTask.getDelegateUser() != null) {
          aTaskHeader.setDelegateUser(
              aiUserMapper.aiUsertoAIUserDto(uploadArtifactTask.getDelegateUser()));
        }
      }
      aTaskHeader.setUploadArtifactTaskIdList(taskIds);
      result.add(aTaskHeader);
    }
    return result;
  }

  @Mapping(target = "deadlineDate", source = "deadline")
  @Mapping(target = "type", source = "specificType")
  @Mapping(target = "delegateUser", ignore = true)
  public abstract UploadArtifactTaskGroupHeaderDto uploadArtifactTaskToUploadArtifactTaskGroupHeaderDto(
      UploadArtifactTask uploadArtifactTask);

  public UploadArtifactTaskGroupDto uploadArtifactTaskListToUploadArtifactTaskGroupDto(
      List<UploadArtifactTask> uploadArtifactTaskList) {
    UploadArtifactTaskGroupDto result = new UploadArtifactTaskGroupDto();
    if (!uploadArtifactTaskList.isEmpty()) {
      UploadArtifactTask anUploadTask = uploadArtifactTaskList.get(0);
      ProcessInstance processInstance = anUploadTask.getProcessInstanceReachedArtifact()
          .getProcessInstanceReachedStep().getProcessInstance();
      ProcessStepDefinition processStepDefinition = anUploadTask.getProcessInstanceReachedArtifact()
          .getProcessInstanceReachedStep().getProcessStepDefinition();
      result.setDealId(processInstance.getDeal().getId());
      result.setCompanyId(processInstance.getDeal().getCompany().getId());
      if(processInstance.getDeal().getFirstInvestment()!=null &&
          processInstance.getDeal().getFirstInvestment().getInvestmentEntity()!=null) {
        result.getFundsIds().add(processInstance.getDeal().getFirstInvestment().getInvestmentEntity().getId());
      }
      result.setProcessInstanceId(processInstance.getId());
      result.setTeamMemberInstanceId(anUploadTask.getConcernedUser().getId());
      result.setDealName(processInstance.getDeal().getDealShortName());
      result.setProcessName(processInstance.getProcessDefinition().getName());
      result.setProcessDescription(processInstance.getProcessDefinition().getDescription());
      result.setStepName(processStepDefinition.getLabel());
      result.setStepDescription(processStepDefinition.getDescription());
      result.setCurrentStepRank(processStepDefinition.getRank());
      result.setTotalProcessStep(processStepDefinition.getProcessDefinition().getSteps().size());
      for (UploadArtifactTask uploadArtifactTask : uploadArtifactTaskList) {
        UploadArtifactTaskBodyDto uploadArtifactTaskBodyDto = new UploadArtifactTaskBodyDto();
        uploadArtifactTaskBodyDto.setUploadArtifactTaskId(uploadArtifactTask.getId());
        uploadArtifactTaskBodyDto.setName(uploadArtifactTask.getProcessInstanceReachedArtifact()
            .getProcessArtifactDefinition().getLabel());
        uploadArtifactTaskBodyDto.setRequired(uploadArtifactTask.getProcessInstanceReachedArtifact()
            .getProcessArtifactDefinition().isRequired());
        ProcessArtifactInstanceVersion lastVersion = null;
        for (ProcessArtifactInstanceVersion aVersion : uploadArtifactTask.getProcessInstanceReachedArtifact()
            .getValidatedVersions()) {
          if (lastVersion == null) {
            lastVersion = aVersion;
          }
          if (aVersion.getUploadDate().after(lastVersion.getUploadDate())) {
            lastVersion = aVersion;
          }
        }
        if (lastVersion != null) {
          if (lastVersion.getReasonOfRejection() != null) {
            uploadArtifactTaskBodyDto.setReasonOfRejection(lastVersion.getReasonOfRejection());
          }
        }
        result.addArtifactToUpload(uploadArtifactTaskBodyDto);
      }
    }
    return result;
  }

  //ValidationArtifactTask
  public abstract List<ValidationArtifactTaskDto> validationArtifactTaskListToValidationArtifactTaskDtoList(
      List<ValidationArtifactTask> validationArtifactTaskList);

  @Mapping(target = "deadlineDate", source = "deadline")
  @Mapping(target = "type", source = "specificType")
  @Mapping(target = "deal", source = "uploadArtifactTask.processInstanceReachedArtifact.processInstanceReachedStep.processInstance.deal.dealShortName")
  @Mapping(target = "artifact", source = "uploadArtifactTask.processInstanceReachedArtifact.processArtifactDefinition.label")
  @Mapping(target = "process", source = "uploadArtifactTask.processInstanceReachedArtifact.processInstanceReachedStep.processInstance.processDefinition.name")
  @Mapping(target = "step", source = "uploadArtifactTask.processInstanceReachedArtifact.processInstanceReachedStep.processStepDefinition.label")
  @Mapping(target = "documentList", source = "uploadArtifactTask.processArtifactInstanceVersion.documentList")
  @Mapping(target = "validationArtifactTaskId", source = "id")
  @Mapping(target = "processType", expression = "java(setValidationArtifact())")
  @Mapping(target = "validated", source = "status", qualifiedByName = "isArtifactTaskValidated")
  public abstract ValidationArtifactTaskDto validationArtifactTaskToValidationArtifactTaskDto(
      ValidationArtifactTask validationArtifactTask);

  public ProcessTaskTypeEnum setValidationArtifact() {
    return ProcessTaskTypeEnum.VALIDATION_ARTIFACT;
  }

  @Mapping(target = "processInstanceId", source = "uploadArtifactTask.processInstanceReachedArtifact.processInstanceReachedStep.processInstance.id")
  @Mapping(target = "reachedStepId", source = "uploadArtifactTask.processInstanceReachedArtifact.processInstanceReachedStep.id")
  @Mapping(target = "artifactName", source = "uploadArtifactTask.processInstanceReachedArtifact.processArtifactDefinition.label")
  @Mapping(target = "comment", source = "uploadArtifactTask.processArtifactInstanceVersion.comment")
  @Mapping(target = "asigneeName", source = "uploadArtifactTask.concernedUser.concreteUser.fullName")
  @Mapping(target = "currentStepRank", source = "uploadArtifactTask.processInstanceReachedArtifact.processInstanceReachedStep.processStepDefinition.rank")
  @Mapping(target = "dealName", source = "uploadArtifactTask.processInstanceReachedArtifact.processInstanceReachedStep.processInstance.deal.dealShortName")
  @Mapping(target = "documentList", source = "uploadArtifactTask.processArtifactInstanceVersion", qualifiedByName = "setProcessDocumentDtoList")
  @Mapping(target = "processDescription", source = "uploadArtifactTask.processInstanceReachedArtifact.processInstanceReachedStep.processInstance.processDefinition.description")
  @Mapping(target = "processName", source = "uploadArtifactTask.processInstanceReachedArtifact.processInstanceReachedStep.processInstance.processDefinition.name")
  @Mapping(target = "requiredArtifact", source = "uploadArtifactTask.processInstanceReachedArtifact.processArtifactDefinition.required")
  @Mapping(target = "stepDescription", source = "uploadArtifactTask.processInstanceReachedArtifact.processInstanceReachedStep.processStepDefinition.description")
  @Mapping(target = "stepName", source = "uploadArtifactTask.processInstanceReachedArtifact.processInstanceReachedStep.processStepDefinition.label")
  @Mapping(target = "totalProcessStep", source = "uploadArtifactTask.processInstanceReachedArtifact.processInstanceReachedStep.processInstance.processDefinition.steps", qualifiedByName = "getStepsSize")
  public abstract ValidationArtifactTaskBodyDto validationArtifactTaskToValidationArtifactTaskBodyDto(
      ValidationArtifactTask validationArtifactTask);

  @Named("setProcessDocumentDtoList")
  public List<ProcessDocumentDto> setProcessDocumentDtoList(
      ProcessArtifactInstanceVersion processArtifactInstanceVersion) {
    List<Document> documents = processArtifactInstanceVersionRepository.findAllDocuments(
        processArtifactInstanceVersion.getId());
    List<ProcessDocumentDto> processDocumentDtoList = new ArrayList<>();
    for (Document document : documents) {
      ProcessDocumentDto processDocumentDto = new ProcessDocumentDto();
      processDocumentDto.setDescription(
          documentMapper.documentToDocumentDto(document).getDescription());
      processDocumentDto.setId(documentMapper.documentToDocumentDto(document).getId());
      processDocumentDto.setName(documentMapper.documentToDocumentDto(document).getName());
      processDocumentDto.setDocumentName(
          documentMapper.documentToDocumentDto(document).getDocumentName());
      processDocumentDto.setUploadDate(processArtifactInstanceVersion.getUploadDate());
      processDocumentDto.setRelatedTo(document.getRelatedTo().stream().map(
          africinvestEntitySummary -> africinvestEntityMapper.africinvestEntitySummaryToAfricinvestEntityDto(
              africinvestEntitySummary)).toList());
      processDocumentDto.setCategories(
          fundDocumentMapper.edmCategoryToEdmCategoryDto(document.getCategories()));
      processDocumentDto.setYear(document.getYear());
      if (processArtifactInstanceVersion.getUploader().getConcreteUser() == null) {
        processDocumentDto.setUploader(
            processArtifactInstanceVersion.getUploader().getConcreteUserGhost());
      } else {
        processDocumentDto.setUploader(
            processArtifactInstanceVersion.getUploader().getConcreteUser().constructFullName());
      }
      processDocumentDtoList.add(processDocumentDto);
    }
    return processDocumentDtoList;
  }


  //ValidationStepTask
  public abstract List<ValidationStepTaskDto> validationStepTaskListToValidationStepTaskDtoList(
      List<ValidationStepTask> validationStepTaskList);

  @Mapping(target = "deadlineDate", source = "deadline")
  @Mapping(target = "type", source = "specificType")
  @Mapping(target = "validated", source = "status", qualifiedByName = "isArtifactTaskValidated")
  @Mapping(target = "validationStepTaskId", source = "id")
  @Mapping(target = "processType", expression = "java(setValidationStep())")
  @Mapping(target = "deal", source = "processInstanceReachedStep.processInstance.deal.dealShortName")
  @Mapping(target = "process", source = "processInstanceReachedStep.processInstance.processDefinition.name")
  @Mapping(target = "step", source = "processInstanceReachedStep.processStepDefinition.label")
  public abstract ValidationStepTaskDto validationStepTaskToValidationStepTaskDto(
      ValidationStepTask validationStepTask);

  public ProcessTaskTypeEnum setValidationStep() {
    return ProcessTaskTypeEnum.VALIDATION_STEP;
  }

  @Mapping(target = "processInstanceId", source = "processInstanceReachedStep.processInstance.id")
  @Mapping(target = "reachedStepId", source = "processInstanceReachedStep.id")
  @Mapping(target = "dealName", source = "processInstanceReachedStep.processInstance.deal.dealShortName")
  @Mapping(target = "currentStepRank", source = "processInstanceReachedStep.processStepDefinition.rank")
  @Mapping(target = "processDescription", source = "processInstanceReachedStep.processInstance.processDefinition.description")
  @Mapping(target = "processName", source = "processInstanceReachedStep.processInstance.processDefinition.name")
  @Mapping(target = "stepDescription", source = "processInstanceReachedStep.processStepDefinition.description")
  @Mapping(target = "stepName", source = "processInstanceReachedStep.processStepDefinition.label")
  @Mapping(target = "totalProcessStep", source = "processInstanceReachedStep.processInstance.processDefinition.steps", qualifiedByName = "getStepsSize")
  @Mapping(target = "reasonOfRejection", source = "processInstanceReachedStep.reasonOfRejection")
  public abstract ValidationStepTaskBodyDto validationStepTaskToValidationStepTaskBodyDto(
      ValidationStepTask validationStepTask);

  //ChecklistTask

  @Mapping(target = "deadlineDate", source = "deadline")
  @Mapping(target = "type", expression = "java(setCheckListTask())")
  @Mapping(target = "validated", source = "status", qualifiedByName = "isArtifactTaskValidated")
  @Mapping(target = "deal", source = "processInstanceReachedCheckList.processInstanceReachedStep.processInstance.deal.dealShortName")
  @Mapping(target = "dealDetails", source = "processInstanceReachedCheckList.processInstanceReachedStep.processInstance.deal")
  @Mapping(target = "process", source = "processInstanceReachedCheckList.processInstanceReachedStep.processInstance.processDefinition.name")
  @Mapping(target = "step", source = "processInstanceReachedCheckList.processInstanceReachedStep.processStepDefinition.label")
  @Mapping(target = "checklistInstance", source = "processInstanceReachedCheckList.processChecklistDefinition.checklistInstance")
  @Mapping(target = "checklistDataDto", source = "checklistData")
  @Mapping(target = "checklistTaskId", source = "id")
  public abstract ChecklistTaskDto checklistTaskToCheckListTaskDto(ChecklistTask checklistTask);

  public SpecificTaskTypeEnum setCheckListTask() {
    return SpecificTaskTypeEnum.CHECKLIST_TASK;
  }

  @Mapping(target = "processInstanceId", source = "processInstanceReachedCheckList.processInstanceReachedStep.processInstance.id")
  @Mapping(target = "reachedStepId", source = "processInstanceReachedCheckList.processInstanceReachedStep.id")
  @Mapping(target = "dealName", source = "processInstanceReachedCheckList.processInstanceReachedStep.processInstance.deal.dealShortName")
  @Mapping(target = "currentStepRank", source = "processInstanceReachedCheckList.processInstanceReachedStep.processStepDefinition.rank")
  @Mapping(target = "processDescription", source = "processInstanceReachedCheckList.processInstanceReachedStep.processInstance.processDefinition.description")
  @Mapping(target = "processName", source = "processInstanceReachedCheckList.processInstanceReachedStep.processInstance.processDefinition.name")
  @Mapping(target = "stepDescription", source = "processInstanceReachedCheckList.processInstanceReachedStep.processStepDefinition.description")
  @Mapping(target = "stepName", source = "processInstanceReachedCheckList.processInstanceReachedStep.processStepDefinition.label")
  @Mapping(target = "totalProcessStep", source = "processInstanceReachedCheckList.processInstanceReachedStep.processInstance.processDefinition.steps", qualifiedByName = "getStepsSize")
  @Mapping(target = "companyId", source = "processInstanceReachedCheckList.processInstanceReachedStep.processInstance.deal.company.id")
  @Mapping(target = "fundId", source = "processInstanceReachedCheckList.processInstanceReachedStep.processInstance.deal.firstInvestment.investmentEntity.id")
  public abstract CheckListProcessTaskBodyDto checklistTaskToCheckListProcessTaskBodyDto(
      ChecklistTask checklistTask);


  //ValidationChecklistTask
  @Mapping(target = "processInstanceId", source = "checklistTask.processInstanceReachedCheckList.processInstanceReachedStep.processInstance.id")
  @Mapping(target = "reachedStepId", source = "checklistTask.processInstanceReachedCheckList.processInstanceReachedStep.id")
  @Mapping(target = "dealName", source = "checklistTask.processInstanceReachedCheckList.processInstanceReachedStep.processInstance.deal.dealShortName")
  @Mapping(target = "currentStepRank", source = "checklistTask.processInstanceReachedCheckList.processInstanceReachedStep.processStepDefinition.rank")
  @Mapping(target = "processDescription", source = "checklistTask.processInstanceReachedCheckList.processInstanceReachedStep.processInstance.processDefinition.description")
  @Mapping(target = "processName", source = "checklistTask.processInstanceReachedCheckList.processInstanceReachedStep.processInstance.processDefinition.name")
  @Mapping(target = "stepDescription", source = "checklistTask.processInstanceReachedCheckList.processInstanceReachedStep.processStepDefinition.description")
  @Mapping(target = "stepName", source = "checklistTask.processInstanceReachedCheckList.processInstanceReachedStep.processStepDefinition.label")
  @Mapping(target = "totalProcessStep", source = "checklistTask.processInstanceReachedCheckList.processInstanceReachedStep.processInstance.processDefinition.steps", qualifiedByName = "getStepsSize")
  @Mapping(target = "asigneeName", source = "checklistTask.concernedUser.concreteUser.fullName")
  @Mapping(target = "submissionDate", source = "checklistTask.submissionDate")
  @Mapping(target = "reasonOfRejection", source = "checklistTask.processInstanceReachedCheckList.processInstanceReachedStep.reasonOfRejection")
  public abstract ValidationCheckListProcessTaskBodyDto validationChecklistTaskToValidationChecklistTaskBodyDto(
      ValidationChecklistTask validationChecklistTask);


  @Mapping(target = "deadlineDate", source = "deadline")
  @Mapping(target = "validated", source = "validationChecklistTask", qualifiedByName = "setValidationChecklistTaskDtoValidated")
  @Mapping(target = "submissionDate", source = "checklistTask.submissionDate")
  @Mapping(target = "deal", source = "checklistTask.processInstanceReachedCheckList.processInstanceReachedStep.processInstance.deal.dealShortName")
  @Mapping(target = "dealId", source = "checklistTask.processInstanceReachedCheckList.processInstanceReachedStep.processInstance.deal.id")
  @Mapping(target = "checklist", source = "checklistTask.processInstanceReachedCheckList.processChecklistDefinition.label")
  @Mapping(target = "process", source = "checklistTask.processInstanceReachedCheckList.processInstanceReachedStep.processInstance.processDefinition.name")
  @Mapping(target = "step", source = "checklistTask.processInstanceReachedCheckList.processInstanceReachedStep.processStepDefinition.label")
  @Mapping(target = "validationChecklistTaskId", source = "id")
  @Mapping(target = "type", expression = "java(setValidationCheckListTask())")
  @Mapping(target = "checklistDataDto", source = "checklistTask", qualifiedByName = "setValidationChecklistChecklistDataDto")
  public abstract ValidationChecklistTaskDto validationChecklistTaskToValidationChecklistTaskDto(
      ValidationChecklistTask validationChecklistTask);

  @Named("setValidationChecklistTaskDtoValidated")
  public Boolean setValidationChecklistTaskDtoValidated(
      ValidationChecklistTask validationChecklistTask) {
    return (validationChecklistTask.getStatus().equals(TaskStatusEnum.NOT_ANSWERED)) ? null
        : validationChecklistTask.getStatus().equals(TaskStatusEnum.VALIDATED);
  }

  public SpecificTaskTypeEnum setValidationCheckListTask() {
    return SpecificTaskTypeEnum.VALIDATION_CHECKLIST_TASK;
  }

  @Named("setValidationChecklistChecklistDataDto")
  public ChecklistDataDto setValidationChecklistChecklistDataDto(ChecklistTask checklistTask) {
    ChecklistDataDto checklistDataDto = customChecklistMapper.checklistDataToChecklistDataDto(
        checklistTask.getChecklistData());
    checklistDataDto.setWorkflowInstanceId(checklistTask.getProcessInstanceReachedCheckList()
        .getProcessInstanceReachedStep().getProcessInstance().getDeal().getDynamicLifeCycle()
        .getWorkflowInstance().getId());
    return checklistDataDto;
  }


  //FillFieldsFormTask
  @Mapping(target = "deadlineDate", source = "deadline")
  @Mapping(target = "type", source = "specificType")
  @Mapping(target = "deal", source = "processInstanceFieldsForm.processInstanceReachedStep.processInstance.deal.dealShortName")
  @Mapping(target = "process", source = "processInstanceFieldsForm.processInstanceReachedStep.processInstance.processDefinition.name")
  @Mapping(target = "step", source = "processInstanceFieldsForm.processInstanceReachedStep.processStepDefinition.label")
  @Mapping(target = "fillFieldsFormStepTaskId", source = "id")
  @Mapping(target = "processType", expression = "java(setFillMandatoryFieldsFromTask())")
  @Mapping(target = "validated", source = "status", qualifiedByName = "isArtifactTaskValidated")
  public abstract FillFieldsFormTaskDto fillFieldsFormTaskToFillFieldsFormDto(
      FillFieldsFormTask fillFieldsFormTask);

  public ProcessTaskTypeEnum setFillMandatoryFieldsFromTask() {
    return ProcessTaskTypeEnum.FILL_MANDATORY_FIELDS_FORM_TASK;
  }

  @AfterMapping
  public void completeFillFieldsFormTaskToFillFieldsFormDto(
      @MappingTarget FillFieldsFormTaskDto fillFieldsFormTaskDto,
      FillFieldsFormTask fillFieldsFormTask) {
    Deal deal = fillFieldsFormTask.getProcessInstanceFieldsForm().getProcessInstanceReachedStep()
        .getProcessInstance().getDeal();
    if (!fillFieldsFormTask.isFromRejection()) {
      calculateMissingFields(fillFieldsFormTaskDto, fillFieldsFormTask, deal);
      calculateMandatoryFields(fillFieldsFormTaskDto, fillFieldsFormTask, deal);
    } else {
      fillFieldsFormTaskDto.setMissingMandatoryFields(
          fillFieldsFormTask.getProcessInstanceFieldsForm().getProcessMandatoryFieldsDefinition()
              .getMandatoryFields().stream().toList());
      fillFieldsFormTaskDto.setDynamicCompanyKeyDateDto(
          fillFieldsFormTask.getProcessInstanceFieldsForm()
              .getProcessMandatoryFieldsDefinition().getDynamicCompanyKeyDatesMandatoryFields()
              .stream().map(companyKeyDateParameter -> companyKeyDateParameter.getId())
              .collect(toList()));
      if (fillFieldsFormTaskDto.getDynamicCompanyKeyDateDto().size() == 1) {
        fillFieldsFormTaskDto.getDynamicCompanyKeyDateDto().add(0L);
      }
      fillFieldsFormTaskDto.setDynamicDealMainTermDto(
          fillFieldsFormTask.getProcessInstanceFieldsForm().getProcessMandatoryFieldsDefinition()
              .getDynamicDealMainTermMandatoryFields().stream().map(mainterm -> mainterm.getId())
              .collect(toList()));
      fillFieldsFormTaskDto.setIcApprovalInstrumentTypeDtos(
          fillFieldsFormTask.getProcessInstanceFieldsForm().getProcessMandatoryFieldsDefinition()
              .getDynamicICApprovalMandatoryFields().stream().map(
                  icApprovalInstrumentType -> icApprovalInstrumentType.getId())
              .collect(toList()));
      fillFieldsFormTaskDto.setSubICApprovalInstrumentTypeDtos(
          fillFieldsFormTask.getProcessInstanceFieldsForm().getProcessMandatoryFieldsDefinition()
              .getDynamicSubICApprovalMandatoryFields().stream().map(subICApp -> subICApp.getId())
              .collect(toList()));

      fillFieldsFormTaskDto.setCustomDealOverviewFields(
          fillFieldsFormTask
              .getProcessInstanceFieldsForm()
              .getProcessMandatoryFieldsDefinition()
              .getCustomDealOverviewFields().stream().map(OverviewFields::getId).toList()
      );
      fillFieldsFormTaskDto.setCustomKeyFigureFields(
          fillFieldsFormTask
              .getProcessInstanceFieldsForm()
              .getProcessMandatoryFieldsDefinition()
              .getCustomKeyFigureFields().stream().map(OverviewFields::getId).toList()
      );
      fillFieldsFormTaskDto.setCustomValuationAtEntryFields(
          fillFieldsFormTask
              .getProcessInstanceFieldsForm()
              .getProcessMandatoryFieldsDefinition()
              .getCustomValuationAtEntryFields().stream().map(OverviewFields::getId).toList()
      );
      fillFieldsFormTaskDto.setCustomOtherDealInfoFields(
          fillFieldsFormTask
              .getProcessInstanceFieldsForm()
              .getProcessMandatoryFieldsDefinition()
              .getCustomOtherDealInfoFields().stream().map(OverviewFields::getId).toList()
      );
    }
  }

  public void calculateMandatoryFields(FillFieldsFormTaskDto fillFieldsFormTaskDto, FillFieldsFormTask fillFieldsFormTask, Deal deal) {
    ProcessMandatoryFieldsDefinition mandatoryFieldsDef = fillFieldsFormTask.getProcessInstanceFieldsForm()
        .getProcessInstanceReachedStep().getProcessStepDefinition()
        .getProcessMandatoryFieldsDefinition();
    if (mandatoryFieldsDef != null) {
      List<Long> overviewIds = new ArrayList<>();
      overviewIds.addAll(mandatoryFieldsDef.getCustomDealOverviewFields()
          .stream().map(OverviewFields::getId).toList());
      overviewIds.addAll(mandatoryFieldsDef.getCustomKeyFigureFields()
          .stream().map(OverviewFields::getId).toList());
      overviewIds.addAll(mandatoryFieldsDef.getCustomValuationAtEntryFields()
          .stream().map(OverviewFields::getId).toList());
      overviewIds.addAll(mandatoryFieldsDef.getCustomOtherDealInfoFields()
          .stream().map(OverviewFields::getId).toList());
      DealCustomOverviewsDtos unfilledOverviews = dealFormBuilderService
          .getUnfilledCheckedMandatoryOverviewIds(overviewIds, deal);
      fillFieldsFormTaskDto.setCustomDealOverviewFields(
          unfilledOverviews.getCustomDealOverviewsIds());
      fillFieldsFormTaskDto.setCustomKeyFigureFields(unfilledOverviews.getCustomKeyFiguresIds());
      fillFieldsFormTaskDto.setCustomValuationAtEntryFields(
          unfilledOverviews.getCustomValuationAtEntryIds());
      fillFieldsFormTaskDto.setCustomOtherDealInfoFields(
          unfilledOverviews.getCustomDealInfoIds());
    }
  }

  public void calculateMissingFields(FillFieldsFormTaskDto fillFieldsFormTaskDto, FillFieldsFormTask fillFieldsFormTask, Deal deal) {
    fillFieldsFormTaskDto.setMissingMandatoryFields(
        processDealStaticFieldsDataIntegrityService.getNotFilledMandatoryFields(fillFieldsFormTask, null, deal));
    fillFieldsFormTaskDto.setDynamicCompanyKeyDateDto(
        processDealDataIntegrityService.getNotFilledCompanyKeyDates(fillFieldsFormTask, null, deal));
    if (fillFieldsFormTaskDto.getDynamicCompanyKeyDateDto().size() == 1) {
      fillFieldsFormTaskDto.getDynamicCompanyKeyDateDto().add(0L);
    }
    fillFieldsFormTaskDto.setDynamicDealMainTermDto(
        processDealDataIntegrityService.getNotFilledDealMainTerms(fillFieldsFormTask, null, deal));
    fillFieldsFormTaskDto.setIcApprovalInstrumentTypeDtos(
        processDealDataIntegrityService.getNotFilledDynamicICApprovalMandatoryFields(fillFieldsFormTask,
            null, deal));
    fillFieldsFormTaskDto.setSubICApprovalInstrumentTypeDtos(
        processDealDataIntegrityService.getNotFilledDynamicSubICApprovalMandatoryFields(fillFieldsFormTask,
            null, deal));
  }


  @Mapping(target = "processInstanceId", source = "processInstanceFieldsForm.processInstanceReachedStep.processInstance.id")
  @Mapping(target = "reachedStepId", source = "processInstanceFieldsForm.processInstanceReachedStep.id")
  @Mapping(target = "dealName", source = "processInstanceFieldsForm.processInstanceReachedStep.processInstance.deal.dealShortName")
  @Mapping(target = "currentStepRank", source = "processInstanceFieldsForm.processInstanceReachedStep.processStepDefinition.rank")
  @Mapping(target = "processDescription", source = "processInstanceFieldsForm.processInstanceReachedStep.processInstance.processDefinition.description")
  @Mapping(target = "processName", source = "processInstanceFieldsForm.processInstanceReachedStep.processInstance.processDefinition.name")
  @Mapping(target = "stepDescription", source = "processInstanceFieldsForm.processInstanceReachedStep.processStepDefinition.description")
  @Mapping(target = "stepName", source = "processInstanceFieldsForm.processInstanceReachedStep.processStepDefinition.label")
  @Mapping(target = "totalProcessStep", source = "processInstanceFieldsForm.processInstanceReachedStep.processInstance.processDefinition.steps", qualifiedByName = "getStepsSize")
  @Mapping(target = "dealDetailsDto", source = "fillFieldsFormTask", qualifiedByName = "setFillFieldsFormProcessTaskBodyDealDetailsDto")
  @Mapping(target = "companyDetailsDto", source = "fillFieldsFormTask", qualifiedByName = "setFillFieldsFormProcessTaskBodyCompanyDetailsDto")
  public abstract FillFieldsFormProcessTaskBodyDto fillFieldsFormTaskToFillFieldsFormProcessTaskBodyDto(
      FillFieldsFormTask fillFieldsFormTask);

  @Named("setFillFieldsFormProcessTaskBodyDealDetailsDto")
  public DealDetailsDto setFillFieldsFormProcessTaskBodyDealDetailsDto(
      FillFieldsFormTask fillFieldsFormTask) {
    if (fillFieldsFormTask.isFromRejection() && fillFieldsFormTask.getTaskFormFields() != null) {
      return taskFormFieldsMapper.taskFormDealFieldsToDealDetailsDto(fillFieldsFormTask.getTaskFormFields().getDealFields());
    } else {
      Deal deal = fillFieldsFormTask.getProcessInstanceFieldsForm().getProcessInstanceReachedStep()
          .getProcessInstance().getDeal();
      return dealOverviewMapper.dealToDealDetailsDto(deal);
    }
  }

  @Named("setFillFieldsFormProcessTaskBodyCompanyDetailsDto")
  public CompanyDetailsDto setFillFieldsFormProcessTaskBodyCompanyDetailsDto(
      FillFieldsFormTask fillFieldsFormTask) {
    if (fillFieldsFormTask.isFromRejection() && fillFieldsFormTask.getTaskFormFields() != null) {
      return taskFormFieldsMapper.taskFormCompanyFieldsToCompanyDetailsDto(fillFieldsFormTask.getTaskFormFields().getCompanyFields());
    } else {
      Deal deal = fillFieldsFormTask.getProcessInstanceFieldsForm().getProcessInstanceReachedStep()
          .getProcessInstance().getDeal();
      return companyMapper.companyToCompanyDetailsDto(deal.getCompany());
    }
  }

  //ValidationFieldsFormTask


  @Mapping(target = "submissionDate", source = "fieldsFormTask.submissionDate")
  @Mapping(target = "processInstanceId", source = "fieldsFormTask.processInstanceFieldsForm.processInstanceReachedStep.processInstance.id")
  @Mapping(target = "reachedStepId", source = "fieldsFormTask.processInstanceFieldsForm.processInstanceReachedStep.id")
  @Mapping(target = "dealName", source = "fieldsFormTask.processInstanceFieldsForm.processInstanceReachedStep.processInstance.deal.dealShortName")
  @Mapping(target = "currentStepRank", source = "fieldsFormTask.processInstanceFieldsForm.processInstanceReachedStep.processStepDefinition.rank")
  @Mapping(target = "processDescription", source = "fieldsFormTask.processInstanceFieldsForm.processInstanceReachedStep.processInstance.processDefinition.description")
  @Mapping(target = "processName", source = "fieldsFormTask.processInstanceFieldsForm.processInstanceReachedStep.processInstance.processDefinition.name")
  @Mapping(target = "stepDescription", source = "fieldsFormTask.processInstanceFieldsForm.processInstanceReachedStep.processStepDefinition.description")
  @Mapping(target = "stepName", source = "fieldsFormTask.processInstanceFieldsForm.processInstanceReachedStep.processStepDefinition.label")
  @Mapping(target = "totalProcessStep", source = "fieldsFormTask.processInstanceFieldsForm.processInstanceReachedStep.processInstance.processDefinition.steps", qualifiedByName = "getStepsSize")
  @Mapping(target = "asigneeName", source = "fieldsFormTask.concernedUser.concreteUser.fullName")
  @Mapping(target = "reasonOfRejection", source = "fieldsFormTask.reasonOfRejection")
  public abstract ValidationFieldsFormProcessTaskBodyDto validationFieldsFormTaskToValidationFieldsFormTaskBodyDto(
      ValidationFieldsFormTask validationFieldsFormTask);


  @Mapping(target = "deadlineDate", source = "deadline")
  @Mapping(target = "type", source = "specificType")
  @Mapping(target = "validated", source = "validationFieldsFormTask", qualifiedByName = "setValidationFieldsFormTaskDtoValidated")
  @Mapping(target = "processType", expression = "java(setValidationForm())")
  @Mapping(target = "submissionDate", source = "fieldsFormTask.submissionDate")
  @Mapping(target = "deal", source = "fieldsFormTask.processInstanceFieldsForm.processInstanceReachedStep.processInstance.deal.dealShortName")
  @Mapping(target = "form", source = "fieldsFormTask.processInstanceFieldsForm.processMandatoryFieldsDefinition.label")
  @Mapping(target = "process", source = "fieldsFormTask.processInstanceFieldsForm.processInstanceReachedStep.processInstance.processDefinition.name")
  @Mapping(target = "step", source = "fieldsFormTask.processInstanceFieldsForm.processInstanceReachedStep.processStepDefinition.label")
  @Mapping(target = "validationFormTaskId", source = "id")
  @Mapping(target = "processMandatoryFieldsDefinition", source = "fieldsFormTask.processInstanceFieldsForm.processMandatoryFieldsDefinition")
  @Mapping(target = "dealDetails", source = "fieldsFormTask.taskFormFields.dealFields")
  @Mapping(target = "companyDetails", source = "fieldsFormTask.taskFormFields.companyFields")
  public abstract ValidationFieldsFormTaskDto validationFieldsFormTaskToValidationFieldsFormTaskDto(
      ValidationFieldsFormTask validationFieldsFormTask);

  public ProcessTaskTypeEnum setValidationForm() {
    return ProcessTaskTypeEnum.VALIDATION_FORM;
  }


  @Named("setValidationFieldsFormTaskDtoValidated")
  public Boolean setValidationFieldsFormTaskDtoValidated(
      ValidationFieldsFormTask validationFieldsFormTask) {
    return (validationFieldsFormTask.getStatus().equals(TaskStatusEnum.NOT_ANSWERED)) ? null
        : validationFieldsFormTask.getStatus().equals(TaskStatusEnum.VALIDATED);
  }

  @Mapping(target = "step", source = "stepName")
  @Mapping(target = "process", source = "processName")
  @Mapping(target = "deal", source = "dealName")
  @Mapping(target = "deadlineDate", source = "updateDocumentRequest.deadline")
  @Mapping(target = "type", source = "updateDocumentRequest.specificType")
  @Mapping(target = "editDocumentTaskId", source = "updateDocumentRequest.id")
  @Mapping(target = "processType", expression = "java(setProcessTaskTypeEnumUpdateDocument())")
  public abstract UpdateDocumentTaskDto updateDocumentRequestToUpdateDocumentRequestDto(
      UpdateDocumentRequest updateDocumentRequest, String dealName, String processName,
      String stepName);

  @Named("setProcessTaskTypeEnumUpdateDocument")
  public ProcessTaskTypeEnum setProcessTaskTypeEnumUpdateDocument() {
    return ProcessTaskTypeEnum.UPDATE_DOCUMENT;
  }


  @Named("isArtifactTaskValidated")
  public Boolean isArtifactTaskValidated(TaskStatusEnum status) {
    return (status.equals(TaskStatusEnum.NOT_ANSWERED)) ? null
        : status.equals(TaskStatusEnum.VALIDATED);
  }

  public UpdateDocumentTaskDto updateDocumentRequestToUpdateDocumentRequestDtoVerbose(
      UpdateDocumentRequest updateDocumentRequest, String dealName,
      ProcessDefinition processDefinition, ProcessStepDefinition stepDefinition) {
    UpdateDocumentTaskDto result = new UpdateDocumentTaskDto();
    result.setEditDocumentTaskId(updateDocumentRequest.getId());
    result.setId(updateDocumentRequest.getId());
    result.setArchived(updateDocumentRequest.getArchivedByUsers().contains(sessionBean.getUser()));
    result.setCreationDate(updateDocumentRequest.getCreationDate());
    result.setDelegated(updateDocumentRequest.getDelegated());
    result.setProcessType(ProcessTaskTypeEnum.UPDATE_DOCUMENT);
    result.setStep(stepDefinition.getLabel());
    result.setStepDescription(stepDefinition.getDescription());
    result.setTotalProcessStep(stepDefinition.getProcessDefinition().getSteps().size());
    result.setCurrentStepRank(stepDefinition.getRank());
    result.setProcess(processDefinition.getName());
    result.setProcessDescription(processDefinition.getDescription());
    result.setDeal(dealName);
    result.setToBeObsolete(
        documentMapper.documentToDocumentDto(updateDocumentRequest.getToBeObsolete()));
    result.setRecentVersionList(
        updateDocumentRequest.getRecentVersionList().stream()
            .map(documentMapper::documentToDocumentDto)
            .collect(toList()));
    return result;
  }

}
