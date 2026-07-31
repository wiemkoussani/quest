package com.africinvest.erp.service.impl.process;

import static com.africinvest.erp.enumerations.ProcessInstanceFieldsFormStateEnum.REFUSED;
import static java.util.stream.Collectors.toList;

import com.africinvest.erp.converters.mappers.ProcessDefinitionMapper;
import com.africinvest.erp.converters.mappers.ProcessMapper;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.workflow.*;
import com.africinvest.erp.dto.workflow.*;
import com.africinvest.erp.enumerations.*;
import com.africinvest.erp.exception.RoleNotFoundException;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.task.ChecklistTaskRepository;
import com.africinvest.erp.repository.task.FillFieldsFormTaskRepository;
import com.africinvest.erp.repository.task.ValidationChecklistTaskRepository;
import com.africinvest.erp.repository.task.ValidationStepTaskRepository;
import com.africinvest.erp.repository.workflow.*;
import com.africinvest.erp.service.process.IProcessInstanceService;
import com.africinvest.erp.service.process.IProcessTasksService;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProcessInstanceServiceImpl implements IProcessInstanceService {


  private final ProcessMapper processMapper;
  private final ProcessDefinitionMapper processDefinitionMapper;
  private final DealRepository dealRepository;
  private final ProcessDefinitionRepository processDefinitionRepository;
  private final ProcessInstanceRepository processInstanceRepository;
  private final ProcessInstanceReachedStepRepository processInstanceReachedStepRepository;
  private final UploadArtifactTaskRepository uploadArtifactTaskRepository;
  private final ValidationStepTaskRepository validationStepTaskRepository;
  private final FillFieldsFormTaskRepository fillFieldsFormTaskRepository;
  private final ChecklistTaskRepository checklistTaskRepository;
  private final ValidationFieldsFormTaskRepository validationFieldsFormTaskRepository;
  private final ValidationChecklistTaskRepository validationChecklistTaskRepository;
  private final ValidationArtifactTaskRepository validationArtifactTaskRepository;
  private final DynamicStatusModificationRequestRepository dynamicStatusModificationRequestRepository;
  @Lazy
  private final ProcessUtilsService processUtilsService;
  private final IProcessTasksService processTasksService;
  private final ProcessInstanceReachedArtifactRepository processInstanceReachedArtifactRepository;
  private final DynamicMoreInformationRequestRepository dynamicMoreInformationRequestRepository;
  private final DynamicValidationRequestRepository dynamicValidationRequestRepository;


  @Override
  public boolean isUploadedArtifact(ProcessInstanceReachedArtifact aReachedArtifact) {

    for (UploadArtifactTask uploadArtifactTask : aReachedArtifact.getUploadArtifactTasks()) {
      if (!uploadArtifactTask.getValidationArtifactTasks().stream()
          .filter(validationArtifactTask -> !validationArtifactTask.isRejected()).collect(toList())
          .isEmpty()) {

        return true;
      }
    }
    return false;
  }

  @Override
  @Transactional
  public void pauseProcessInstance(Long processInstanceId, boolean amandationContext) {
    ProcessInstance processInstance = processInstanceRepository.findById(processInstanceId)
        .orElse(null);
    if (processInstance != null && processInstance.getDeal() != null) {
      Deal deal = dealRepository.findById(processInstance.getDeal().getId()).orElse(null);
      if (deal != null) {
        deal.setAuditField(!deal.isAuditField());
      }
    }
    pauseUploadArtifactTask(amandationContext, processInstance);
    pauseValidationArtifactTask(amandationContext, processInstance);
    pauseValidationStepTask(amandationContext, processInstance);
    pauseFillFieldsFormTask(amandationContext, processInstance);

    pauseValidationFieldsFormTask(amandationContext, processInstance);

    pauseChecklistTask(amandationContext, processInstance);

    pauseValidationChecklistTask(amandationContext, processInstance);

    processInstance.setState(ProcessInstanceStateEnum.PAUSED);
    processInstanceRepository.save(processInstance);
  }

  public void pauseValidationChecklistTask(boolean amandationContext, ProcessInstance processInstance) {
    List<ValidationChecklistTask> validationChecklistTasksToPause = validationChecklistTaskRepository.findActiveByProcessInstance(
        processInstance);
    if (amandationContext) {
      validationChecklistTasksToPause = validationChecklistTasksToPause.stream().filter(
          validationChecklistTaskToPause ->
              validationChecklistTaskToPause.getChecklistTask().getProcessInstanceReachedCheckList()
                  .getProcessInstanceReachedStep().getState()
                  != ProcessInstanceStepStateEnum.PENDING).collect(toList());
    }

    if (!validationChecklistTasksToPause.isEmpty()) {
      validationChecklistTaskRepository.pause(validationChecklistTasksToPause);
    }
  }

  public void pauseChecklistTask(boolean amandationContext, ProcessInstance processInstance) {
    List<ChecklistTask> checklistTasksToPause = checklistTaskRepository.findActiveByProcessInstance(
        processInstance);
    if (amandationContext) {
      checklistTasksToPause = checklistTasksToPause.stream().filter(checklistTaskToPause ->
          checklistTaskToPause.getProcessInstanceReachedCheckList().getProcessInstanceReachedStep()
              .getState() != ProcessInstanceStepStateEnum.PENDING).collect(toList());
    }

    if (!checklistTasksToPause.isEmpty()) {
      checklistTaskRepository.pause(checklistTasksToPause);
    }
  }

  public void pauseValidationFieldsFormTask(boolean amandationContext, ProcessInstance processInstance) {
    List<ValidationFieldsFormTask> validationFieldsFormTasksToPause = validationFieldsFormTaskRepository.findActiveByProcessInstance(
        processInstance);
    if (amandationContext) {
      validationFieldsFormTasksToPause = validationFieldsFormTasksToPause.stream().filter(
          validationFieldsFormTaskToPause ->
              validationFieldsFormTaskToPause.getFieldsFormTask().getProcessInstanceFieldsForm()
                  .getProcessInstanceReachedStep().getState()
                  != ProcessInstanceStepStateEnum.PENDING).collect(toList());
    }

    if (!validationFieldsFormTasksToPause.isEmpty()) {
      validationFieldsFormTaskRepository.pause(validationFieldsFormTasksToPause);
    }
  }

  public void pauseFillFieldsFormTask(boolean amandationContext, ProcessInstance processInstance) {
    List<FillFieldsFormTask> fieldsFormTasksToPause = fillFieldsFormTaskRepository.findActiveByProcessInstance(
        processInstance);
    if (amandationContext) {
      fieldsFormTasksToPause = fieldsFormTasksToPause.stream().filter(fieldsFormTaskToPause ->
          fieldsFormTaskToPause.getProcessInstanceFieldsForm().getProcessInstanceReachedStep()
              .getState() != ProcessInstanceStepStateEnum.PENDING).collect(toList());
    }

    if (!fieldsFormTasksToPause.isEmpty()) {
      fillFieldsFormTaskRepository.pause(fieldsFormTasksToPause);
    }
  }

  public void pauseValidationStepTask(boolean amandationContext, ProcessInstance processInstance) {
    List<ValidationStepTask> validationStepTasksToPause = validationStepTaskRepository
        .findActiveByProcessInstance(processInstance);
    if (amandationContext) {
      validationStepTasksToPause = validationStepTasksToPause.stream().filter(
          validationStepTaskToPause ->
              validationStepTaskToPause.getProcessInstanceReachedStep().getState()
                  != ProcessInstanceStepStateEnum.PENDING).collect(toList());
    }
    if (!validationStepTasksToPause.isEmpty()) {
      validationStepTaskRepository.pause(validationStepTasksToPause);
    }
  }

  public void pauseValidationArtifactTask(boolean amandationContext, ProcessInstance processInstance) {
    List<ValidationArtifactTask> validationArtifactTasksToPause = validationArtifactTaskRepository
        .findActiveByProcessInstance(processInstance);
    if (amandationContext) {
      validationArtifactTasksToPause = validationArtifactTasksToPause.stream().filter(
          validationArtifactTaskToPause -> validationArtifactTaskToPause.getUploadArtifactTask()
              .getProcessInstanceReachedArtifact().getProcessInstanceReachedStep().getState()
              != ProcessInstanceStepStateEnum.PENDING).collect(toList());
    }
    if (!validationArtifactTasksToPause.isEmpty()) {
      validationArtifactTaskRepository.pause(validationArtifactTasksToPause);
    }
  }

  public void pauseUploadArtifactTask(boolean amandationContext, ProcessInstance processInstance) {
    List<UploadArtifactTask> uploadTasksToPause = uploadArtifactTaskRepository
        .findActiveByProcessInstance(processInstance);
    if (amandationContext) {
      uploadTasksToPause = uploadTasksToPause.stream().filter(uploadArtifactTask ->
          uploadArtifactTask.getProcessInstanceReachedArtifact().getProcessInstanceReachedStep()
              .getState() != ProcessInstanceStepStateEnum.PENDING).collect(toList());
    }
    if (!uploadTasksToPause.isEmpty()) {
      uploadArtifactTaskRepository.pause(uploadTasksToPause);
    }
  }


  @Override
  @Transactional
  public void resumeProcessInstance(Long processInstanceId) {
    ProcessInstance processInstance = processInstanceRepository.findById(processInstanceId)
        .orElse(null);
    if (processInstance != null && processInstance.getDeal() != null) {
      Deal deal = dealRepository.findById(processInstance.getDeal().getId()).orElse(null);
      if (deal != null) {
        deal.setAuditField(!deal.isAuditField());
      }
    }
    List<UploadArtifactTask> uploadTasksToResume = uploadArtifactTaskRepository
        .findPausedByProcessInstance(processInstance);
    if (!uploadTasksToResume.isEmpty()) {
      uploadArtifactTaskRepository.resume(uploadTasksToResume);
    }
    List<ValidationArtifactTask> validationArtifactTasksToResume = validationArtifactTaskRepository
        .findPausedByProcessInstance(processInstance);
    if (!validationArtifactTasksToResume.isEmpty()) {
      validationArtifactTaskRepository.resume(validationArtifactTasksToResume);
    }
    List<ValidationStepTask> validationStepTasksToResume = validationStepTaskRepository
        .findPausedByProcessInstance(processInstance);
    if (!validationStepTasksToResume.isEmpty()) {
      validationStepTaskRepository.resume(validationStepTasksToResume);
    }
    List<FillFieldsFormTask> fieldsFormTasksToResume = fillFieldsFormTaskRepository.findPausedByProcessInstance(
        processInstance);
    if (!fieldsFormTasksToResume.isEmpty()) {
      fillFieldsFormTaskRepository.resume(fieldsFormTasksToResume);
    }

    List<ValidationFieldsFormTask> validationFieldsFormTasksToResume = validationFieldsFormTaskRepository.findPausedByProcessInstance(
        processInstance);
    if (!validationFieldsFormTasksToResume.isEmpty()) {
      validationFieldsFormTaskRepository.resume(validationFieldsFormTasksToResume);
    }

    List<ChecklistTask> checklistTasksToResume = checklistTaskRepository.findPausedByProcessInstance(
        processInstance);
    if (!checklistTasksToResume.isEmpty()) {
      checklistTaskRepository.resume(checklistTasksToResume);
    }

    List<ValidationChecklistTask> validationChecklistTasksToResume = validationChecklistTaskRepository.findPausedByProcessInstance(
        processInstance);
    if (!validationChecklistTasksToResume.isEmpty()) {
      validationChecklistTaskRepository.resume(validationChecklistTasksToResume);
    }

    processInstance.setState(ProcessInstanceStateEnum.IN_PROGRESS);
    processInstanceRepository.save(processInstance);
  }


  @Override
  @Transactional
  public void killProcessInstance(Long processInstanceId) {
    ProcessInstance processInstance = processInstanceRepository.findById(processInstanceId)
        .orElse(null);
    if (processInstance != null && processInstance.getDeal() != null) {
      Deal deal = dealRepository.findById(processInstance.getDeal().getId()).orElse(null);
      if (deal != null) {
        deal.setAuditField(!deal.isAuditField());
      }
    }
    killReachedStepAndProcess(processInstance.getProcessInstanceReachedSteps().stream()
        .filter(reachedStep -> reachedStep.getState() == ProcessInstanceStepStateEnum.PENDING)
        .collect(toList()));

    List<UploadArtifactTask> uploadTasksToPause = uploadArtifactTaskRepository
        .findActiveByProcessInstance(processInstance);
    if (!uploadTasksToPause.isEmpty()) {
      uploadArtifactTaskRepository.deleteAll(uploadTasksToPause);
    }

    List<ValidationArtifactTask> validationArtifactTasksToPause = validationArtifactTaskRepository
        .findActiveByProcessInstance(processInstance);
    if (!validationArtifactTasksToPause.isEmpty()) {
      validationArtifactTaskRepository.deleteAll(validationArtifactTasksToPause);
    }

    List<ValidationStepTask> validationStepTasksToPause = validationStepTaskRepository
        .findActiveByProcessInstance(processInstance);
    if (!validationStepTasksToPause.isEmpty()) {
      validationStepTaskRepository.deleteAll(validationStepTasksToPause);
    }

    List<FillFieldsFormTask> formTasks = fillFieldsFormTaskRepository.findActiveByProcessInstance(
        processInstance);
    if (!formTasks.isEmpty()) {
      fillFieldsFormTaskRepository.deleteAll(formTasks);
    }

    List<ValidationFieldsFormTask> validationFieldsFormTasks = validationFieldsFormTaskRepository.findActiveByProcessInstance(
        processInstance);
    if (!validationFieldsFormTasks.isEmpty()) {
      validationFieldsFormTaskRepository.deleteAll(validationFieldsFormTasks);
    }

    List<ChecklistTask> checklistTasks = checklistTaskRepository.findActiveByProcessInstance(
        processInstance);
    if (!checklistTasks.isEmpty()) {
      checklistTaskRepository.deleteAll(checklistTasks);
    }

    List<ValidationChecklistTask> validationChecklistTasks = validationChecklistTaskRepository.findActiveByProcessInstance(
        processInstance);
    if (!validationChecklistTasks.isEmpty()) {
      validationChecklistTaskRepository.deleteAll(validationChecklistTasks);
    }

    processInstance.setState(ProcessInstanceStateEnum.DEAD);
    if (processInstance.getDynamicStatusModificationRequest() != null) {
      DynamicStatusModificationRequest dynamicStatusModificationRequest = dynamicStatusModificationRequestRepository
          .findById(processInstance.getDynamicStatusModificationRequest().getId()).orElse(null);
      dynamicStatusModificationRequest.setValidated(false);
      dynamicStatusModificationRequestRepository.save(dynamicStatusModificationRequest);
    }
    processInstanceRepository.save(processInstance);
  }


  @Override
  @Transactional
  public ProcessInstanceDto saveProcessInstance(ProcessInstanceContextDto processInstanceContextDto)
      throws RoleNotFoundException {
    Deal deal = dealRepository.findById(processInstanceContextDto.getDealId()).orElse(null);
    ProcessDefinition processDefinition = processDefinitionRepository
        .findById(processInstanceContextDto.getProcessDefinitionId()).orElse(null);

    List<ProcessStepDefinition> processStepDefinitions = processDefinition.getSteps();
    List<TeamMember> processTeamMemberList = extractProcessTeamMember(processStepDefinitions);
    List<TeamMember> dealTeamMemberList = extractDealTeamMember(deal);
    Set<TeamMember> teamMemberNotFoundList;
    teamMemberNotFoundList = extractMissingRoles(dealTeamMemberList, processTeamMemberList);
    return createProcessInstanceAndLaunchFirstSteps(deal, processDefinition,
        teamMemberNotFoundList);
  }

  public List<TeamMember> extractProcessTeamMember(
      List<ProcessStepDefinition> processStepDefinitions) {
    List<TeamMember> processTeamMemberList = new ArrayList<>();
    for (ProcessStepDefinition processStepDefinition : processStepDefinitions) {
      if (processStepDefinition.getType().equals(StepTypeEnum.VALIDATION)) {
        processTeamMemberList.addAll(processStepDefinition.getValidators());
      } else if (processStepDefinition.getType().equals(StepTypeEnum.DOCUMENTS)) {
        for (ProcessArtifactDefinition processArtifactDefinition : processStepDefinition
            .getProcessArtifactDefinitions()) {
          processTeamMemberList.addAll(processArtifactDefinition.getUploaders());
          processTeamMemberList.addAll(processArtifactDefinition.getValidators());
        }
      } else if (processStepDefinition.getType().equals(StepTypeEnum.CHECKLIST)) {
        processTeamMemberList.addAll(
            processStepDefinition.getProcessChecklistDefinition().getAssignees());
        processTeamMemberList.addAll(
            processStepDefinition.getProcessChecklistDefinition().getValidators());

      } else if (processStepDefinition.getType().equals(StepTypeEnum.MANDATORY_FIELDS_fORM)) {
        processTeamMemberList.addAll(
            processStepDefinition.getProcessMandatoryFieldsDefinition().getAssignees());
        processTeamMemberList.addAll(
            processStepDefinition.getProcessMandatoryFieldsDefinition().getValidators());

      }

    }
    return processTeamMemberList;
  }

  public List<TeamMember> extractDealTeamMember(Deal deal) {
    List<TeamMember> result = new ArrayList<>();
    if (deal != null && deal.getDynamicDealTeam() != null) {
      for (TeamMemberInstance teamMemberInstance : deal.getDynamicDealTeam().getTeamMembers()) {
        if (teamMemberInstance.getConcreteUser() != null) {
          result.add(teamMemberInstance.getTeamMember());
        }
      }
    }
    return result;
  }

  public ProcessInstanceDto createProcessInstanceAndLaunchFirstSteps(Deal deal,
      ProcessDefinition processDefinition,
      Set<TeamMember> teamMemberNotFoundList) throws RoleNotFoundException {
    String exceptionError = "";
    if (teamMemberNotFoundList.isEmpty()) {
      ProcessInstance processInstance = createProcessInstance(deal, processDefinition);
      launchFirstSteps(processInstance, deal);
      return processMapper.processInstanceToProcessInstanceDto(processInstance);
    } else {
      for (TeamMember teamMember : teamMemberNotFoundList) {
        exceptionError += teamMember.getLabel() + ", ";
      }
      throw new RoleNotFoundException("Roles not found in this deal are " + exceptionError);
    }
  }

  @Override
  public Set<TeamMember> extractMissingRoles(List<TeamMember> filledRoles,
      List<TeamMember> allRequiredRoles) {
    Set<TeamMember> result = new HashSet<>();
    for (TeamMember aRequiredRole : allRequiredRoles) {
      if (filledRoles.stream()
          .noneMatch(role -> role.getLabel().equals(aRequiredRole.getLabel()))) {
        result.add(aRequiredRole);
      }
    }
    return result;
  }


  @Override
  public ProcessLaunchedInstanceDto getProcessLaunchedInstance(Long id) {
    ProcessInstance processInstance = processInstanceRepository.findById(id).orElse(null);
    return processMapper.processInstanceToProcessLaunchedInstanceDto(
        processInstance);
  }


  @Override
  public ProcessLaunchedInstanceDto getProcessLaunchedInstanceByValidationTask(Long id) {
    ValidationArtifactTask validationArtifactTask = validationArtifactTaskRepository.findById(id)
        .orElse(null);
    Long processId = validationArtifactTask.getUploadArtifactTask()
        .getProcessInstanceReachedArtifact()
        .getProcessInstanceReachedStep().getProcessInstance().getId();
    ProcessInstance processInstance = processInstanceRepository.findById(processId).orElse(null);
    processUtilsService.sortStepArrayByRank(processInstance.getProcessInstanceReachedSteps());
    processUtilsService.sortStepDefinitionArrayByRank(processInstance.getProcessDefinition().getSteps());
    return processMapper.processInstanceToProcessLaunchedInstanceDto(
        processInstance);
  }

  @Override
  public ProcessLaunchedInstanceDto getProcessLaunchedInstanceByValidationStepTask(Long id) {
    ValidationStepTask validationStepTask = validationStepTaskRepository.findById(id).orElse(null);
    Long processId = validationStepTask.getProcessInstanceReachedStep().getProcessInstance()
        .getId();
    ProcessInstance processInstance = processInstanceRepository.findById(processId).orElse(null);
    processUtilsService.sortStepArrayByRank(processInstance.getProcessInstanceReachedSteps());
    processUtilsService.sortStepDefinitionArrayByRank(processInstance.getProcessDefinition().getSteps());
    return processMapper.processInstanceToProcessLaunchedInstanceDto(
        processInstance);
  }

  @Override
  public ProcessLaunchedInstanceDto getProcessLaunchedInstanceByMandatoryFieldsFormTask(Long id) {
    FillFieldsFormTask fillFieldsFormTask = fillFieldsFormTaskRepository.findById(id).orElse(null);
    Long processId = fillFieldsFormTask.getProcessInstanceFieldsForm()
        .getProcessInstanceReachedStep().getProcessInstance().getId();
    ProcessInstance processInstance = processInstanceRepository.findById(processId).orElse(null);
    processUtilsService.sortStepArrayByRank(processInstance.getProcessInstanceReachedSteps());
    processUtilsService.sortStepDefinitionArrayByRank(processInstance.getProcessDefinition().getSteps());
    return processMapper.processInstanceToProcessLaunchedInstanceDto(
        processInstance);
  }

  @Override
  public ProcessLaunchedInstanceDto getProcessLaunchedInstanceByChecklistTask(Long id) {
    ChecklistTask checklistTask = checklistTaskRepository.findById(id).orElse(null);
    Long processId = checklistTask.getProcessInstanceReachedCheckList()
        .getProcessInstanceReachedStep().getProcessInstance().getId();
    ProcessInstance processInstance = processInstanceRepository.findById(processId).orElse(null);
    processUtilsService.sortStepArrayByRank(processInstance.getProcessInstanceReachedSteps());
    processUtilsService.sortStepDefinitionArrayByRank(processInstance.getProcessDefinition().getSteps());

    return processMapper.processInstanceToProcessLaunchedInstanceDto(
        processInstance);
  }

  @Override
  public ProcessLaunchedInstanceDto getProcessLaunchedInstanceByValidationFieldsFormTask(Long id) {
    ValidationFieldsFormTask validationFieldsFormTask = validationFieldsFormTaskRepository.findById(
        id).orElse(null);
    Long processId = validationFieldsFormTask.getFieldsFormTask().getProcessInstanceFieldsForm()
        .getProcessInstanceReachedStep().getProcessInstance().getId();
    ProcessInstance processInstance = processInstanceRepository.findById(processId).orElse(null);
    processUtilsService.sortStepArrayByRank(processInstance.getProcessInstanceReachedSteps());
    processUtilsService.sortStepDefinitionArrayByRank(processInstance.getProcessDefinition().getSteps());
    return processMapper.processInstanceToProcessLaunchedInstanceDto(
        processInstance);
  }

  @Override
  public ProcessLaunchedInstanceDto getProcessLaunchedInstanceByValidationChecklistTask(Long id) {
    ValidationChecklistTask validationChecklistTask = validationChecklistTaskRepository.findById(id)
        .orElse(null);
    Long processId = validationChecklistTask.getChecklistTask().getProcessInstanceReachedCheckList()
        .getProcessInstanceReachedStep().getProcessInstance().getId();
    ProcessInstance processInstance = processInstanceRepository.findById(processId).orElse(null);
    processUtilsService.sortStepArrayByRank(processInstance.getProcessInstanceReachedSteps());
    processUtilsService.sortStepDefinitionArrayByRank(processInstance.getProcessDefinition().getSteps());
    return processMapper.processInstanceToProcessLaunchedInstanceDto(
        processInstance);
  }


  @Override
  public void launchFirstSteps(ProcessInstance processInstance, Deal deal) {
    List<ProcessStepDefinition> nextSteps = fetchFirstStepsDefinitionToLaunch(processInstance);
    List<ProcessInstanceReachedStep> reachedSteps = processUtilsService.moveProcessToNextSteps(processInstance,
        nextSteps);
    processUtilsService.sortStepArrayByRank(reachedSteps);
    processTasksService.launchTasks(reachedSteps, deal);
  }


  public List<ProcessStepDefinition> fetchFirstStepsDefinitionToLaunch(
      ProcessInstance processInstance) {
    List<ProcessStepDefinition> result = new ArrayList<>();
    result.addAll(processUtilsService.getFirstStepsDefs(processInstance.getProcessDefinition()));
    return result;
  }


  @Override
  public ProcessInstance createProcessInstance(Deal deal, ProcessDefinition processDefinition) {
    ProcessInstance result = new ProcessInstance(deal, processDefinition);
    deal.addProcessInstance(result);
    dealRepository.save(deal);
    return result;
  }

  @Override
  public ObsoleteParametersDto getProcessInstanceObsoleteParameters(Long id) {
    ObsoleteParametersDto result = new ObsoleteParametersDto();
    ProcessInstanceReachedStep reachedStep = processInstanceReachedStepRepository.findById(id)
        .orElse(null);
    createAmendTreeSuggestion(result, reachedStep);
    addPreSelection(result, reachedStep);
    return result;
  }

  public void addPreSelection(ObsoleteParametersDto result,
      ProcessInstanceReachedStep reachedStep) {
    result.addAllObsoleteStep(processDefinitionMapper.processStepDefinitionListToProcessStepDtoList(
        reachedStep.getProcessStepDefinition().getObsoleteSteps()));
    List<ArtifactDto> defaultSelectedArtifact = processDefinitionMapper.processArtifactDefinitionListToProcessArtifactDtoList(
        reachedStep.getProcessStepDefinition().getObsoleteArtifacts());
    for (ProcessStepDto processStepDto : result.getParameters()) {
      for (ArtifactDto artifact : processStepDto.getArtifacts()) {
        if (!artifact.isAmendable()) {
          defaultSelectedArtifact.remove(artifact);
        }
      }
    }
    result.addAllObsoleteArtifact(defaultSelectedArtifact);
  }

  public void createAmendTreeSuggestion(ObsoleteParametersDto result,
      ProcessInstanceReachedStep reachedStp) {
    List<ProcessStepDefinition> stepDefs = processUtilsService.getAllPreviousSteps(
        reachedStp.getProcessStepDefinition()).stream().toList();
    for (ProcessStepDefinition stepDef : stepDefs) {
      ProcessInstanceReachedStep reachedStep = processInstanceReachedStepRepository.findProcessInstanceReachedStepByProcessStepDefinitionAndProcessInstance(
          stepDef, reachedStp.getProcessInstance());
      if (reachedStep.getState() == ProcessInstanceStepStateEnum.FINISHED) {
        List<ArtifactDto> artifactSuggestions = new ArrayList<>();
        for (ProcessInstanceReachedArtifact reachedArtifact : reachedStep
            .getProcessInstanceReachedArtifacts()) {
          ArtifactDto artifactSuggestion = processDefinitionMapper
              .processArtifactDefinitionToProcessArtifactDto(
                  reachedArtifact.getProcessArtifactDefinition());
          artifactSuggestion
              .setAmendable(
                  (reachedArtifact.getState() == ProcessInstanceArtifactStateEnum.VALIDATED));
          artifactSuggestions.add(artifactSuggestion);
        }
        ProcessStepDto stepDefinition = processDefinitionMapper
            .processStepDefinitionToProcessStepDto(reachedStep.getProcessStepDefinition());
        stepDefinition.setArtifacts(artifactSuggestions);
        result.addParameter(stepDefinition);
      }
    }
  }

  @Override
  public void killReachedStepAndProcess(
      List<ProcessInstanceReachedStep> processInstanceReachedSteps) {
    for (ProcessInstanceReachedStep processInstanceReachedStep : processInstanceReachedSteps) {
      processInstanceReachedStep.setState(ProcessInstanceStepStateEnum.REFUSED);
      for (ProcessInstanceReachedArtifact reachedArtifact : processInstanceReachedStep
          .getProcessInstanceReachedArtifacts()) {
        if (reachedArtifact.getState() == ProcessInstanceArtifactStateEnum.PENDING) {
          reachedArtifact.setState(ProcessInstanceArtifactStateEnum.REFUSED);
        }
      }
      if (processInstanceReachedStep.getProcessInstanceReachedFieldsForm() != null) {
        processInstanceReachedStep.getProcessInstanceReachedFieldsForm().setState(REFUSED);
      }
      if (processInstanceReachedStep.getProcessInstanceReachedCheckList() != null) {
        processInstanceReachedStep.getProcessInstanceReachedCheckList()
            .setState(ProcessInstanceChecklistStateEnum.REFUSED);
      }
      processInstanceReachedArtifactRepository.saveAll(
          processInstanceReachedStep.getProcessInstanceReachedArtifacts());
      processInstanceReachedStepRepository.save(processInstanceReachedStep);
      ProcessInstance processInstance = processInstanceReachedStep.getProcessInstance();
      pauseProcessInstance(processInstance.getId(), false);
      processInstance.setState(ProcessInstanceStateEnum.DEAD);
      processInstanceRepository.save(processInstance);
      if (processInstance.getDynamicStatusModificationRequest() != null) {
        RejectDealStatusModificationRequest(processInstance);
      }
    }
  }

  public void RejectDealStatusModificationRequest(ProcessInstance processInstance) {
    DynamicStatusModificationRequest dynamicStatusModificationRequest = processInstance
        .getDynamicStatusModificationRequest();
    dynamicStatusModificationRequest.setValidated(false);
    dynamicStatusModificationRequestRepository.save(dynamicStatusModificationRequest);
    dynamicMoreInformationRequestRepository
        .deleteByDynamicValidationRequestDynamicStatusModificationRequest(
            dynamicStatusModificationRequest);
    dynamicValidationRequestRepository.deleteByDynamicStatusModificationRequest(
        dynamicStatusModificationRequest);
  }

}
