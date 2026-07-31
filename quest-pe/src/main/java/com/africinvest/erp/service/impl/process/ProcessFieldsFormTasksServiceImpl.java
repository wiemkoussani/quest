package com.africinvest.erp.service.impl.process;

import static com.africinvest.erp.enumerations.ProcessInstanceFieldsFormStateEnum.WAITING_FOR_VALIDATION;
import static java.util.stream.Collectors.toList;

import com.africinvest.erp.converters.mappers.CompanyMapper;
import com.africinvest.erp.converters.mappers.DealOverviewMapper;
import com.africinvest.erp.converters.mappers.ProcessTasksMapper;
import com.africinvest.erp.converters.mappers.TaskFormFieldsMapper;
import com.africinvest.erp.domain.commons.GICS;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.DealSource;
import com.africinvest.erp.domain.workflow.*;
import com.africinvest.erp.dto.company.CompanyDetailsDto;
import com.africinvest.erp.dto.deal.DealDetailsDto;
import com.africinvest.erp.dto.task.*;
import com.africinvest.erp.dto.workflow.ValidationFormTaskResponseDto;
import com.africinvest.erp.enumerations.*;
import com.africinvest.erp.exception.AfricinvestEntitySummaryNotFoundException;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.exception.UserNotFoundException;
import com.africinvest.erp.repository.commons.GICSRepository;
import com.africinvest.erp.repository.crm.AddressRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.deal.DealSourceRepository;
import com.africinvest.erp.repository.task.FillFieldsFormTaskRepository;
import com.africinvest.erp.repository.task.TaskFormCompanyFieldsRepository;
import com.africinvest.erp.repository.task.TaskFormDealFieldsRepository;
import com.africinvest.erp.repository.task.TaskFormFieldsRepository;
import com.africinvest.erp.repository.workflow.ProcessInstanceReachedFieldsFormRepository;
import com.africinvest.erp.repository.workflow.ValidationFieldsFormTaskRepository;
import com.africinvest.erp.service.Workflow.IWorkflowService;
import com.africinvest.erp.service.dealAndCompany.ICompanyDealService;
import com.africinvest.erp.service.impl.Commons.TaskFactory;
import com.africinvest.erp.service.impl.Commons.TaskFactoryService;
import com.africinvest.erp.service.process.*;
import java.security.Principal;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProcessFieldsFormTasksServiceImpl implements IProcessFieldsFormTasksService {

  private final ProcessUtilsService processUtilsService;
  private final IProcessTasksService processTasksService;
  private final IProcessInstanceService processInstanceService;
  private final ProcessTasksMapper processTasksMapper;
  private final ProcessInstanceReachedFieldsFormRepository processInstanceReachedFieldsFormRepository;
  private final FillFieldsFormTaskRepository fillFieldsFormTaskRepository;
  private final ValidationFieldsFormTaskRepository validationFieldsFormTaskRepository;
  private final IWorkflowService workflowService;
  private final ICompanyDealService companyDealService;
  private final CompanyMapper companyMapper;
  private final DealOverviewMapper dealOverviewMapper;
  private final TaskFormFieldsMapper taskFormFieldsMapper;
  private final IProcessCompanyFieldsUpdateService processCompanyFieldsUpdateService;
  private final IProcessDealFieldsUpdateService processDealFieldsUpdateService;
  private final DealRepository dealRepository;
  private final TaskFormFieldsRepository taskFormFieldsRepository;
  private final TaskFormDealFieldsRepository taskFormDealFieldsRepository;
  private final TaskFormCompanyFieldsRepository taskFormCompanyFieldsRepository;
  private final AddressRepository addressRepository;
  private final GICSRepository gicsRepository;
  private final TaskFactoryService taskFactoryService;
  private final IProcessDealStaticFieldsDataIntegrityService processDealStaticFieldsDataIntegrityService;
  private final IProcessDealDataIntegrityService processDealDataIntegrityService;
  private final DealSourceRepository dealSourceRepository;


  @Override
  @Transactional
  public void respondToProcessValidationFormTask(ValidationFormTaskResponseDto taskResponse)
      throws DealNotFoundException, AfricinvestEntitySummaryNotFoundException {
    ValidationFieldsFormTask validationFieldsFormTask = validationFieldsFormTaskRepository.findById(
        taskResponse.getId()).orElse(null);
    validationFieldsFormTask.setStatus(
        taskResponse.isValid() ? TaskStatusEnum.VALIDATED : TaskStatusEnum.REJECTED);
    validationFieldsFormTaskRepository.save(validationFieldsFormTask);
    FillFieldsFormTask fillFieldsFormTask = validationFieldsFormTask.getFieldsFormTask();
    if (validationFieldsFormTask.getStatus().equals(TaskStatusEnum.VALIDATED)) {
      if (isRequiredValidationsAttempted(fillFieldsFormTask)) {
        validationFieldsFormTask.setValidationDate(new Date());
        validationFieldsFormTaskRepository.save(validationFieldsFormTask);
        updateDealAndCompany(fillFieldsFormTask);
        validateFormAndStartNextOperation(fillFieldsFormTask);
      }
    } else {
      fillFieldsFormTask.setStatus(TaskStatusEnum.REJECTED);
      processTasksService.deleteUselessValidationRequest(fillFieldsFormTask);
      ProcessInstanceReachedFieldsForm processInstanceReachedFieldsForm = fillFieldsFormTask
          .getProcessInstanceFieldsForm();
      processInstanceReachedFieldsForm.setState(ProcessInstanceFieldsFormStateEnum.REFUSED);
      processInstanceReachedFieldsFormRepository.save(processInstanceReachedFieldsForm);
      List<ProcessInstanceReachedStep> reachedStepsToKill = new ArrayList<>();
      reachedStepsToKill.add(processInstanceReachedFieldsForm.getProcessInstanceReachedStep());
      processInstanceService.killReachedStepAndProcess(reachedStepsToKill);
    }
  }

  @Override
  public MissingMandatoryFieldsDto allFieldsAreFilled(Long formTaskId,
      TaskFormFieldsDto taskFormFieldsDto) {
    return missingMandatoryFields(formTaskId, taskFormFieldsDto);
  }


  @Override
  public FillFieldsFormProcessTaskBodyDto getFillFieldsFormProcessTaskBodyById(Long id,
      Principal principal)
      throws UserNotFoundException, CompanyNotFoundException, DealNotFoundException {
    FillFieldsFormTask fillFieldsFormProcessTask = fillFieldsFormTaskRepository.findById(id)
        .orElse(null);
    FillFieldsFormProcessTaskBodyDto result = processTasksMapper.fillFieldsFormTaskToFillFieldsFormProcessTaskBodyDto(
        fillFieldsFormProcessTask);
    result.setWorkflowDefinitionDto(workflowService.getLastDefinitionByCustomWorkflow(
        fillFieldsFormProcessTask.getProcessInstanceFieldsForm()
            .getProcessMandatoryFieldsDefinition().getProcessStepDefinition().getProcessDefinition()
            .getWorkflow().getId()));
    result.setDealCompanyOverviewDto(companyDealService.getDealCompanyOverview(
        fillFieldsFormProcessTask.getProcessInstanceFieldsForm().getProcessInstanceReachedStep()
            .getProcessInstance().getDeal().getId(), null, principal));
    Deal deal = fillFieldsFormProcessTask.getProcessInstanceFieldsForm()
        .getProcessInstanceReachedStep().getProcessInstance().getDeal();
    if (fillFieldsFormProcessTask.isFromRejection() && fillFieldsFormProcessTask.getTaskFormFields() != null) {
      result.setCompanyDetailsDto(
          taskFormFieldsMapper.taskFormCompanyFieldsToCompanyDetailsDto(
              fillFieldsFormProcessTask.getTaskFormFields().getCompanyFields()));
      result.setDealDetailsDto(
          taskFormFieldsMapper.taskFormDealFieldsToDealDetailsDto(
              fillFieldsFormProcessTask.getTaskFormFields().getDealFields()));
    } else {
      result.setDealDetailsDto(dealOverviewMapper.dealToDealDetailsDto(deal));
      result.setCompanyDetailsDto(companyMapper.companyToCompanyDetailsDto(deal.getCompany()));
    }
    return result;
  }


  @Override
  public ValidationFieldsFormProcessTaskBodyDto getValidateFieldsFormProcessTaskBodyById(Long id,
      Principal principal)
      throws UserNotFoundException, CompanyNotFoundException, DealNotFoundException {
    ValidationFieldsFormTask validationFieldsFormTask = validationFieldsFormTaskRepository.findById(
        id).orElse(null);
    ValidationFieldsFormProcessTaskBodyDto result = processTasksMapper.validationFieldsFormTaskToValidationFieldsFormTaskBodyDto(
        validationFieldsFormTask);
    result.setWorkflowDefinitionDto(workflowService.getLastDefinitionByCustomWorkflow(
        validationFieldsFormTask.getFieldsFormTask().getProcessInstanceFieldsForm()
            .getProcessMandatoryFieldsDefinition().getProcessStepDefinition().getProcessDefinition()
            .getWorkflow().getId()));
    result.setDealCompanyOverviewDto(companyDealService.getDealCompanyOverview(
        validationFieldsFormTask.getFieldsFormTask().getProcessInstanceFieldsForm()
            .getProcessInstanceReachedStep().getProcessInstance().getDeal().getId(), null,
        principal));
    return result;
  }


  public MissingMandatoryFieldsDto missingMandatoryFields(Long formTaskId,
      TaskFormFieldsDto taskFormFields) {

    MissingMandatoryFieldsDto result = new MissingMandatoryFieldsDto();
    FillFieldsFormTask formTask = fillFieldsFormTaskRepository.findById(formTaskId).orElse(null);
    List<Long> icApprovalInstrumentTypes = processDealDataIntegrityService.getNotFilledDynamicICApprovalMandatoryFields(formTask,
        taskFormFields, null);
    List<Long> dynamicSubICApprovalMandatoryFields = processDealDataIntegrityService.getNotFilledDynamicSubICApprovalMandatoryFields(
        formTask, taskFormFields, null);
    List<Long> companyKeyDates = processDealDataIntegrityService.getNotFilledCompanyKeyDates(formTask, taskFormFields, null);
    List<Long> dealMainTerms = processDealDataIntegrityService.getNotFilledDealMainTerms(formTask, taskFormFields, null);
    List<MandatoryFieldsEnum> mandatoryFields = processDealStaticFieldsDataIntegrityService.getNotFilledMandatoryFields(formTask,
        taskFormFields, null);
    boolean mandatoryCustomKeyFiguresFilled = processDealDataIntegrityService.areMandatoryCustomKeyFiguresFilled(formTask,
        null,
        taskFormFields);
    boolean mandatoryCustomValuationFilled = processDealDataIntegrityService.areMandatoryCustomValuationFilled(formTask,
        null,
        taskFormFields);
    boolean mandatoryCustomDealInfoFilled = processDealDataIntegrityService.areMandatoryCustomDealInfoFilled(formTask,
        null,
        taskFormFields);
    boolean mandatoryCustomDealOverviewFilled = processDealDataIntegrityService.areMandatoryCustomDealOverviewFilled(formTask,
        null,
        taskFormFields);
    result.setIcApprovalInstrumentTypes(icApprovalInstrumentTypes);
    result.setDynamicSubICApprovalMandatoryFields(dynamicSubICApprovalMandatoryFields);
    result.setCompanyKeyDates(companyKeyDates);
    result.setDealMainTerms(dealMainTerms);
    result.setMandatoryFields(mandatoryFields);
    result.setMandatoryCustomDealInfoFilled(mandatoryCustomDealInfoFilled);
    result.setMandatoryCustomKeyFiguresFilled(mandatoryCustomKeyFiguresFilled);
    result.setMandatoryCustomDealOverviewFilled(mandatoryCustomDealOverviewFilled);
    result.setMandatoryCustomValuationFilled(mandatoryCustomValuationFilled);

    if (!icApprovalInstrumentTypes.isEmpty() ||
        !dynamicSubICApprovalMandatoryFields.isEmpty() ||
        !companyKeyDates.isEmpty() ||
        !dealMainTerms.isEmpty() ||
        !mandatoryFields.isEmpty() ||
        !mandatoryCustomDealInfoFilled ||
        !mandatoryCustomKeyFiguresFilled ||
        !mandatoryCustomDealOverviewFilled ||
        !mandatoryCustomValuationFilled
    ) {
      result.setResult(true);
    }
    return result;

  }

  public boolean isRequiredValidationsAttempted(FillFieldsFormTask fillFieldsFormTask) {
    List<ValidationFieldsFormTask> validatedTask = new ArrayList<>();
    for (ValidationFieldsFormTask aValidationTask : fillFieldsFormTask.getValidationFieldsFormTasks()) {
      if (aValidationTask.getStatus().equals(TaskStatusEnum.VALIDATED)) {
        validatedTask.add(aValidationTask);
      }
    }
    return validatedTask.size() >= fillFieldsFormTask.getProcessInstanceFieldsForm()
        .getProcessMandatoryFieldsDefinition().getRequiredValidations();
  }

  public void updateDealAndCompany(FillFieldsFormTask fillFieldsFormTask) {
    CompanyDetailsDto companyDetails = taskFormFieldsMapper.taskFormCompanyFieldsToCompanyDetailsDto(
        fillFieldsFormTask.getTaskFormFields().getCompanyFields());
    DealDetailsDto dealDetails = taskFormFieldsMapper.taskFormDealFieldsToDealDetailsDto(
        fillFieldsFormTask.getTaskFormFields().getDealFields());
    ProcessMandatoryFieldsDefinition processMandatoryFieldsDefinition = fillFieldsFormTask.getProcessInstanceFieldsForm()
        .getProcessMandatoryFieldsDefinition();
    if (dealDetails.getFirstInvestmentEntity() != null) {
      dealDetails.getFirstInvestmentEntity().setId(null);
    }
    if (dealDetails.getSecondInvestmentEntity() != null) {
      dealDetails.getSecondInvestmentEntity().setId(null);
    }
    dealDetails.getCoInvestmentEntities().forEach(coInvestment -> coInvestment.setId(null));

    processDealFieldsUpdateService.updateDealMainTerms(fillFieldsFormTask, dealDetails);

    processDealFieldsUpdateService.updateDealCompanyKeyDates(fillFieldsFormTask, companyDetails);

    processDealFieldsUpdateService.updateDealIcApprovals(fillFieldsFormTask, dealDetails);

    updateDealCompanyKeyFiguresAndMainTermsFields(processMandatoryFieldsDefinition, companyDetails,
        dealDetails);
  }

  public void updateDealCompanyKeyFiguresAndMainTermsFields(
      ProcessMandatoryFieldsDefinition processMandatoryFieldsDefinition,
      CompanyDetailsDto companyDetails,
      DealDetailsDto dealDetails) {

    Deal deal = dealRepository.findById(dealDetails.getId()).orElseThrow();
    processDealFieldsUpdateService.updateDealFields(processMandatoryFieldsDefinition, dealDetails, deal);
    processCompanyFieldsUpdateService.updateCompanyFields(processMandatoryFieldsDefinition, companyDetails,
        deal.getCompany());


  }

  @Override
  @Transactional
  public void respondFieldsFormTask(Long taskId, TaskFormFieldsDto taskFormFieldsDto)
      throws AfricinvestEntitySummaryNotFoundException {
    FillFieldsFormTask formTask = fillFieldsFormTaskRepository.findById(taskId).orElse(null);
    Deal deal = dealRepository.findById(
        formTask.getProcessInstanceFieldsForm().getProcessInstanceReachedStep().getProcessInstance()
            .getDeal().getId()).orElse(null);
    if (!taskFormFieldsDto.isSkiped()) {
      DealDetailsDto relatedDealInfos = taskFormFieldsDto.getDealDetails();
      CompanyDetailsDto relatedCompanyInfos = taskFormFieldsDto.getCompanyDetails();
      TaskFormFields taskFormFields;
      if (formTask.getTaskFormFields() != null) {
        taskFormFields = formTask.getTaskFormFields();
      }
      taskFormFields = processUtilsService.toTaskFormFields(relatedDealInfos, relatedCompanyInfos);
      if (taskFormFields.getCompanyFields().getFullAddress() != null) {
        taskFormFields.getCompanyFields().setFullAddress(
            addressRepository.save(taskFormFields.getCompanyFields().getFullAddress()));
      }
      taskFormFields.getCompanyFields().setSectors((List<GICS>) gicsRepository.saveAll(taskFormFields.getCompanyFields().getSectors()));
      taskFormFields.setCompanyFields(
          taskFormCompanyFieldsRepository.save(taskFormFields.getCompanyFields()));
      List<Long> dealSourcesIds = taskFormFields.getDealFields().getDealSources().stream().map(DealSource::getId).collect(toList());
      if (!dealSourcesIds.isEmpty()) {
        taskFormDealFieldsRepository.clearDealSources(dealSourcesIds);
      }
      Set<DealSource> dealSources = taskFormFields.getDealFields().getDealSources();
      Set<DealSource> savedDealSources = new HashSet<>(dealSourceRepository.saveAll(dealSources));
      taskFormFields.getDealFields().setDealSources(savedDealSources);
      taskFormFields.setDealFields(
          taskFormDealFieldsRepository.save(taskFormFields.getDealFields()));
      taskFormFields = taskFormFieldsRepository.save(taskFormFields);
      formTask.setTaskFormFields(taskFormFields);
      List<ValidationFieldsFormTask> validationFieldsFormTasks = createValidationFieldsFormTask(
          deal, formTask);
      formTask.setSubmissionDate(new Date());
      fillFieldsFormTaskRepository.save(formTask);
      if (!validationFieldsFormTasks.isEmpty()) {
        formTask.addAllValidationFieldsFormTasks(validationFieldsFormTasks);
        validationFieldsFormTaskRepository.saveAll(validationFieldsFormTasks);
        formTask.getProcessInstanceFieldsForm().setState(WAITING_FOR_VALIDATION);
        processInstanceReachedFieldsFormRepository.save(formTask.getProcessInstanceFieldsForm());
        formTask.setActive(false);
        fillFieldsFormTaskRepository.save(formTask);
      } else {
        updateDealAndCompany(formTask);
        validateFormAndStartNextOperation(formTask);
      }
    } else {
      skipFormAndStartNextOperation(formTask);
    }
  }

  public void validateFormAndStartNextOperation(FillFieldsFormTask formTask) {
    formTask.setStatus(TaskStatusEnum.VALIDATED);
    processTasksService.deleteUselessValidationRequest(formTask);
    ProcessInstanceReachedFieldsForm processInstanceFieldsForm = formTask
        .getProcessInstanceFieldsForm();
    processInstanceFieldsForm.setState(ProcessInstanceFieldsFormStateEnum.FINISHED);
    processInstanceReachedFieldsFormRepository.save(processInstanceFieldsForm);
    if (formTask.getProcessInstanceFieldsForm().getProcessInstanceReachedStep()
        .getState() != ProcessInstanceStepStateEnum.FINISHED) {
      processUtilsService.next(processInstanceFieldsForm.getProcessInstanceReachedStep());
    }
  }

  public void skipFormAndStartNextOperation(FillFieldsFormTask formTask) {
    ProcessInstanceReachedFieldsForm processInstanceReachedFieldsForm = formTask
        .getProcessInstanceFieldsForm();
    processInstanceReachedFieldsForm.setState(ProcessInstanceFieldsFormStateEnum.SKIPPED);
    fillFieldsFormTaskRepository.deleteByProcessInstanceFieldsFormAndStatus(
        formTask.getProcessInstanceFieldsForm(), TaskStatusEnum.NOT_ANSWERED);
    processInstanceReachedFieldsForm.getFieldsFormTasks().clear();
    processInstanceReachedFieldsFormRepository.save(processInstanceReachedFieldsForm);
    if (formTask.getProcessInstanceFieldsForm().getProcessInstanceReachedStep()
        .getState() != ProcessInstanceStepStateEnum.FINISHED) {
      processUtilsService.next(formTask.getProcessInstanceFieldsForm().getProcessInstanceReachedStep());
    }
  }

  public List<ValidationFieldsFormTask> createValidationFieldsFormTask(Deal deal,
      FillFieldsFormTask fillFieldsFormTask) {
    TaskFactory<ValidationFieldsFormTaskFactoryWrapper> taskFactory = new TaskFactory<>(
        taskFactoryService);
    ValidationFieldsFormTask validationFieldsFormTask;
    ValidationFieldsFormTaskFactoryWrapper validationFieldsFormTaskFactoryWrapper;
    List<ValidationFieldsFormTask> result = new ArrayList<>();
    for (TeamMemberInstance aDealTeamAffectation : deal.getDynamicDealTeam().getTeamMembers()) {
      if (fillFieldsFormTask.getProcessInstanceFieldsForm().getProcessMandatoryFieldsDefinition()
          .getValidators()
          .contains(aDealTeamAffectation.getTeamMember())) {
        validationFieldsFormTaskFactoryWrapper = new ValidationFieldsFormTaskFactoryWrapper(
            fillFieldsFormTask,
            aDealTeamAffectation);
        validationFieldsFormTask = (ValidationFieldsFormTask) taskFactory
            .createTask(SpecificTaskTypeEnum.VALIDATION_FORM_TASK,
                validationFieldsFormTaskFactoryWrapper);
        result.add(validationFieldsFormTask);
      }
    }
    return result;
  }


}
