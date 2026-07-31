package com.africinvest.erp.service.impl.process;

import com.africinvest.erp.converters.mappers.CustomChecklistMapper;
import com.africinvest.erp.converters.mappers.ProcessTasksMapper;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.workflow.*;
import com.africinvest.erp.dto.checklist.ChecklistDataDto;
import com.africinvest.erp.dto.task.CheckListProcessTaskBodyDto;
import com.africinvest.erp.dto.task.TaskChecKlistDto;
import com.africinvest.erp.dto.task.ValidationCheckListProcessTaskBodyDto;
import com.africinvest.erp.dto.task.ValidationChecklistTaskFactoryWrapper;
import com.africinvest.erp.dto.workflow.ValidationChecklistTaskResponseDto;
import com.africinvest.erp.enumerations.ProcessInstanceChecklistStateEnum;
import com.africinvest.erp.enumerations.ProcessInstanceStepStateEnum;
import com.africinvest.erp.enumerations.SpecificTaskTypeEnum;
import com.africinvest.erp.enumerations.TaskStatusEnum;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.exception.UserNotFoundException;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.task.ChecklistTaskRepository;
import com.africinvest.erp.repository.task.ValidationChecklistTaskRepository;
import com.africinvest.erp.repository.workflow.ChecklistDataRepository;
import com.africinvest.erp.repository.workflow.ProcessInstanceReachedChecklistRepository;
import com.africinvest.erp.service.Workflow.IWorkflowService;
import com.africinvest.erp.service.checklist.IChecklistDataService;
import com.africinvest.erp.service.impl.Commons.TaskFactory;
import com.africinvest.erp.service.impl.Commons.TaskFactoryService;
import com.africinvest.erp.service.process.IProcessChecklistTasksService;
import com.africinvest.erp.service.process.IProcessInstanceService;
import com.africinvest.erp.service.process.IProcessTasksService;
import java.security.Principal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProcessChecklistTasksServiceImpl implements IProcessChecklistTasksService {


  final IChecklistDataService checklistDataService;
  private final ProcessTasksMapper processTasksMapper;
  private final DealRepository dealRepository;
  private final ProcessInstanceReachedChecklistRepository processInstanceReachedChecklistRepository;
  private final ChecklistTaskRepository checklistTaskRepository;
  private final ChecklistDataRepository checklistDataRepository;
  private final ValidationChecklistTaskRepository validationChecklistTaskRepository;
  private final TaskFactoryService taskFactoryService;
  private final IWorkflowService workflowService;
  private final CustomChecklistMapper customChecklistMapper;
  private final ProcessUtilsService processUtilsService;
  private final IProcessInstanceService processInstanceService;
  private final IProcessTasksService processTasksService;

  @Override
  @Transactional
  public void respondToProcessValidationChecklistTask(
      ValidationChecklistTaskResponseDto taskResponse) {
    ValidationChecklistTask validationChecklistTask = validationChecklistTaskRepository.findById(
        taskResponse.getId()).orElse(null);
    validationChecklistTask.setStatus(
        taskResponse.isValid() ? TaskStatusEnum.VALIDATED : TaskStatusEnum.REJECTED);
    validationChecklistTaskRepository.save(validationChecklistTask);
    ChecklistTask checklistTask = validationChecklistTask.getChecklistTask();
    if (validationChecklistTask.getStatus().equals(TaskStatusEnum.VALIDATED)) {
      if (isRequiredValidationsAttempted(checklistTask)) {
        validationChecklistTask.setValidationDate(new Date());
        validationChecklistTaskRepository.save(validationChecklistTask);
        saveChecklistData(validationChecklistTask);
        validateChecklistAndStartNextOperation(checklistTask);
      }
    } else {
      checklistTask.setStatus(TaskStatusEnum.REJECTED);
      processTasksService.deleteUselessValidationRequest(checklistTask);
      ProcessInstanceReachedCheckList processInstanceReachedCheckList = checklistTask.getProcessInstanceReachedCheckList();
      processInstanceReachedCheckList.setState(ProcessInstanceChecklistStateEnum.REFUSED);
      processInstanceReachedChecklistRepository.save(processInstanceReachedCheckList);
      List<ProcessInstanceReachedStep> reachedStepsToKill = new ArrayList<>();
      reachedStepsToKill.add(processInstanceReachedCheckList.getProcessInstanceReachedStep());
      processInstanceService.killReachedStepAndProcess(reachedStepsToKill);
    }
  }

  @Override
  public CheckListProcessTaskBodyDto getChecklistProcessTaskBodyById(Long id, Principal principal)
      throws UserNotFoundException, CompanyNotFoundException, DealNotFoundException {
    ChecklistTask checklistTask = checklistTaskRepository.findById(id).orElse(null);
    CheckListProcessTaskBodyDto result = processTasksMapper.checklistTaskToCheckListProcessTaskBodyDto(
        checklistTask);

    result.setWorkflowDefinitionDto(workflowService.getLastDefinitionByCustomWorkflow(
        checklistTask.getProcessInstanceReachedCheckList().getProcessInstanceReachedStep()
            .getProcessStepDefinition().getProcessDefinition().getWorkflow().getId()));

    result.setChecklistInstance(customChecklistMapper
        .checklistInstanceToChecklistInstanceDto(
            checklistTask
                .getProcessInstanceReachedCheckList()
                .getProcessChecklistDefinition()
                .getChecklistInstance()
        )
    );

    return result;
  }

  @Override
  public ValidationCheckListProcessTaskBodyDto getValidateChecklistProcessTaskBodyById(Long id) {
    ValidationChecklistTask validationChecklistTask = validationChecklistTaskRepository.findById(id)
        .orElse(null);
    ValidationCheckListProcessTaskBodyDto result = processTasksMapper.validationChecklistTaskToValidationChecklistTaskBodyDto(
        validationChecklistTask);
    result.setWorkflowDefinitionDto(workflowService.getLastDefinitionByCustomWorkflow(
        validationChecklistTask.getChecklistTask().getProcessInstanceReachedCheckList()
            .getProcessChecklistDefinition().getProcessStepDefinition().getProcessDefinition()
            .getWorkflow().getId()));

    result.setChecklistDataDto(getValidationCheckListData(validationChecklistTask));
    result.setChecklistInstance(
        customChecklistMapper.checklistInstanceToChecklistInstanceDto(
            validationChecklistTask.getChecklistTask().getProcessInstanceReachedCheckList()
                .getProcessChecklistDefinition().getChecklistInstance()));
    return result;
  }

  @Override
  @Transactional
  public void saveChecklist(Long taskId, TaskChecKlistDto taskChecKlistDto)
      throws DealNotFoundException {
    ChecklistTask checklistTask = checklistTaskRepository.findById(taskId).orElse(null);
    ChecklistData checklistData =
        customChecklistMapper.checklistDataDtoToChecklistData(taskChecKlistDto.getChecklistData());
    if (checklistTask != null && checklistTask.getChecklistData() != null
        && checklistTask.getChecklistData().getWorkflowInstance() != null) {
      checklistData.setWorkflowInstance(checklistTask.getChecklistData().getWorkflowInstance());
    } else if (taskChecKlistDto.getChecklistData().getDealId() != null) {
      WorkflowInstance workflowInstance = dealRepository.findById(taskChecKlistDto.getChecklistData().getDealId()).get()
          .getDynamicLifeCycle().getWorkflowInstance();
      checklistData.setWorkflowInstance(workflowInstance);
    }
    if (checklistData.getSubmissionTime() == null) {
      checklistData.setSubmissionTime(new Date());
    }
    checklistData = checklistDataRepository.save(checklistData);
    for (ChecklistTask chlistTask : checklistTask.getProcessInstanceReachedCheckList()
        .getChecklistTasks()) {
      chlistTask.setSavedChecklistData(checklistData);
    }
  }


  public ChecklistDataDto getValidationCheckListData(
      ValidationChecklistTask validationChecklistTask) {
    ChecklistData validatedCheckListData = getChecklistData(
        validationChecklistTask
            .getChecklistTask()
            .getProcessInstanceReachedCheckList()
            .getProcessInstanceReachedStep()
            .getProcessInstance()
            .getDeal()
            .getDynamicLifeCycle()
            .getWorkflowInstance(),
        validationChecklistTask
            .getChecklistTask()
            .getProcessInstanceReachedCheckList()
            .getProcessChecklistDefinition()
            .getChecklistInstance()
    );
    ChecklistData lastCheckListData = validationChecklistTask.getChecklistTask().getChecklistData();
    if (validatedCheckListData != null && validatedCheckListData.getSubmissionTime() != null
        && validationChecklistTask.getCreationDate() != null
        && validationChecklistTask.getCreationDate()
        .compareTo(validatedCheckListData.getSubmissionTime()) < 0) {
      return customChecklistMapper.checklistDataToChecklistDataDto(validatedCheckListData);

    }
    return customChecklistMapper.checklistDataToChecklistDataDto(lastCheckListData);

  }


  private ChecklistData getChecklistData(WorkflowInstance workflowInstance,
      ChecklistInstance checklistInstance) {
    List<ChecklistData> checklistDataList = checklistDataRepository
        .findChecklistDataByWorkflowInstanceOrderBySubmissionTimeDesc(workflowInstance);

    for (ChecklistData checklistData : checklistDataList) {
      if (checklistInstance.equals(checklistData.getChecklistInstance())) {
        return checklistData;
      }
    }
    return null;
  }


  private void saveChecklistData(ValidationChecklistTask validationChecklistTask) {
    ChecklistData validatedCheckListData = getChecklistData(
        validationChecklistTask
            .getChecklistTask()
            .getProcessInstanceReachedCheckList()
            .getProcessInstanceReachedStep()
            .getProcessInstance()
            .getDeal()
            .getDynamicLifeCycle()
            .getWorkflowInstance(),
        validationChecklistTask
            .getChecklistTask()
            .getProcessInstanceReachedCheckList()
            .getProcessChecklistDefinition()
            .getChecklistInstance()
    );
    ChecklistDataDto checklistDataToBeSaved;
    ChecklistData checklistDataFromValidation = validationChecklistTask.getChecklistTask()
        .getChecklistData();
    if (validatedCheckListData != null) {
      validatedCheckListData.setChecklistInstance(
          validationChecklistTask
              .getChecklistTask()
              .getProcessInstanceReachedCheckList()
              .getProcessChecklistDefinition()
              .getChecklistInstance()
      );
      if (validatedCheckListData.getSubmissionTime()
          .before(validationChecklistTask.getCreationDate())) {
        checklistDataToBeSaved =
            customChecklistMapper.checklistDataToChecklistDataDto(validatedCheckListData);
        checklistDataToBeSaved.setSubmission(checklistDataFromValidation.getSubmission());
      } else {
        checklistDataToBeSaved =
            customChecklistMapper.checklistDataToChecklistDataDto(validatedCheckListData);
      }
    } else {
      checklistDataToBeSaved =
          customChecklistMapper.checklistDataToChecklistDataDto(checklistDataFromValidation);
      checklistDataToBeSaved.setWorkflowInstanceId(
          validationChecklistTask.getChecklistTask().getProcessInstanceReachedCheckList()
              .getProcessInstanceReachedStep()
              .getProcessInstance().getDeal().getDynamicLifeCycle().getWorkflowInstance()
              .getId());
    }
    checklistDataService.saveChecklistData(checklistDataToBeSaved);
  }

  public boolean isRequiredValidationsAttempted(ChecklistTask checklistTask) {
    List<ValidationChecklistTask> validatedTask = new ArrayList<>();
    for (ValidationChecklistTask aValidationTask : checklistTask.getValidationChecklistTasks()) {
      if (aValidationTask.getStatus().equals(TaskStatusEnum.VALIDATED)) {
        validatedTask.add(aValidationTask);
      }
    }
    return validatedTask.size() >= checklistTask.getProcessInstanceReachedCheckList()
        .getProcessChecklistDefinition().getRequiredValidations();
  }


  private void validateChecklistAndStartNextOperation(ChecklistTask checklistTask) {
    checklistTask.setStatus(TaskStatusEnum.VALIDATED);
    processTasksService.deleteUselessValidationRequest(checklistTask);
    ProcessInstanceReachedCheckList processInstanceReachedCheckList = checklistTask.getProcessInstanceReachedCheckList();

    processInstanceReachedCheckList.setState(ProcessInstanceChecklistStateEnum.FINISHED);
    processInstanceReachedChecklistRepository.save(processInstanceReachedCheckList);
    if (checklistTask.getProcessInstanceReachedCheckList().getProcessInstanceReachedStep()
        .getState() != ProcessInstanceStepStateEnum.FINISHED) {
      processUtilsService.next(processInstanceReachedCheckList.getProcessInstanceReachedStep());
    }
  }

  @Override
  @Transactional
  public void respondChecklistTask(Long taskId, TaskChecKlistDto taskChecKlistDto)
      throws DealNotFoundException {
    ChecklistTask checklistTask = checklistTaskRepository.findById(taskId).orElse(null);
    Deal deal = dealRepository
        .findById(
            checklistTask
                .getProcessInstanceReachedCheckList()
                .getProcessInstanceReachedStep()
                .getProcessInstance()
                .getDeal()
                .getId()
        )
        .orElse(null);

    if (!taskChecKlistDto.isSkipped()) {
      ChecklistData checklistData = customChecklistMapper.checklistDataDtoToChecklistData(taskChecKlistDto.getChecklistData());
      checklistData = checklistDataRepository.save(checklistData);
      checklistTask.setChecklistData(checklistData);
      deleteUselessSubmissionRequest(checklistTask);

      List<ValidationChecklistTask> validationChecklistTasks = createValidationChecklistTask(deal,
          checklistTask);
      checklistTask.setSubmissionDate(new Date());
      checklistTaskRepository.save(checklistTask);
      if (!validationChecklistTasks.isEmpty()) {
        checklistTask.addAllValidationFieldsFormTasks(validationChecklistTasks);
        validationChecklistTaskRepository.saveAll(validationChecklistTasks);
        checklistTask.getProcessInstanceReachedCheckList().setState(ProcessInstanceChecklistStateEnum.WAITING_FOR_VALIDATION);
        processInstanceReachedChecklistRepository.save(checklistTask.getProcessInstanceReachedCheckList());
        checklistTask.setActive(false);
        checklistTaskRepository.save(checklistTask);

      } else {
        //Find last checklist data, update it if exists, create a new one if not
        ChecklistData submittedCheckListData = getChecklistData(
            checklistTask
                .getProcessInstanceReachedCheckList()
                .getProcessInstanceReachedStep()
                .getProcessInstance()
                .getDeal()
                .getDynamicLifeCycle()
                .getWorkflowInstance(),
            checklistTask
                .getProcessInstanceReachedCheckList()
                .getProcessChecklistDefinition()
                .getChecklistInstance()
        );

        if (submittedCheckListData != null) {
          submittedCheckListData.setSubmission(checklistTask.getChecklistData().getSubmission());
          submittedCheckListData.setSubmissionTime(new Date());
          submittedCheckListData.setChecklistInstance(checklistTask
              .getProcessInstanceReachedCheckList()
              .getProcessChecklistDefinition()
              .getChecklistInstance()
          );
        } else {
          ChecklistData newChecklistData = getNewChecklistData(checklistTask);
          checklistDataRepository.save(newChecklistData);
        }

        validateChecklistAndStartNextOperation(checklistTask);
      }
    } else {
      skipChecklistAndStartNextOperation(checklistTask);
    }

  }

  public ChecklistData getNewChecklistData(ChecklistTask checklistTask) {
    ChecklistData newChecklistData = new ChecklistData();
    newChecklistData.setChecklistInstance(checklistTask
        .getProcessInstanceReachedCheckList()
        .getProcessChecklistDefinition()
        .getChecklistInstance());
    newChecklistData.setWorkflowInstance(checklistTask
        .getProcessInstanceReachedCheckList()
        .getProcessInstanceReachedStep()
        .getProcessInstance()
        .getDeal()
        .getDynamicLifeCycle()
        .getWorkflowInstance());
    newChecklistData.setSubmission(checklistTask.getChecklistData().getSubmission());
    newChecklistData.setSubmissionTime(new Date());
    return newChecklistData;
  }

  private void deleteUselessSubmissionRequest(ChecklistTask checklistTask) {
    List<ChecklistTask> tasksToDelete = new ArrayList<>();
    for (ChecklistTask aTask : checklistTask.getProcessInstanceReachedCheckList()
        .getChecklistTasks()) {
      if (aTask.getStatus().equals(TaskStatusEnum.NOT_ANSWERED) && !aTask.getId()
          .equals(checklistTask.getId())) {
        tasksToDelete.add(aTask);
      }
    }
    checklistTask.getProcessInstanceReachedCheckList().getChecklistTasks().removeAll(tasksToDelete);
    checklistTaskRepository.deleteAll(tasksToDelete);
  }

  private void skipChecklistAndStartNextOperation(ChecklistTask checklistTask) {
    ProcessInstanceReachedCheckList processInstanceReachedCheckList = checklistTask.getProcessInstanceReachedCheckList();
    processInstanceReachedCheckList.setState(ProcessInstanceChecklistStateEnum.SKIPPED);
    checklistTaskRepository.deleteByProcessInstanceReachedCheckListAndStatus(
        checklistTask.getProcessInstanceReachedCheckList(), TaskStatusEnum.NOT_ANSWERED);
    processInstanceReachedCheckList.getChecklistTasks().clear();
    processInstanceReachedChecklistRepository.save(processInstanceReachedCheckList);
    if (checklistTask.getProcessInstanceReachedCheckList().getProcessInstanceReachedStep()
        .getState() != ProcessInstanceStepStateEnum.FINISHED) {
      processUtilsService.next(
          checklistTask.getProcessInstanceReachedCheckList().getProcessInstanceReachedStep());
    }
  }


  private List<ValidationChecklistTask> createValidationChecklistTask(Deal deal,
      ChecklistTask checklistTask) {
    TaskFactory<ValidationChecklistTaskFactoryWrapper> taskFactory = new TaskFactory<>(
        taskFactoryService);
    ValidationChecklistTask validationChecklistTask;
    ValidationChecklistTaskFactoryWrapper validationChecklistTaskFactoryWrapper;
    List<ValidationChecklistTask> result = new ArrayList<>();
    for (TeamMemberInstance aDealTeamAffectation : deal.getDynamicDealTeam().getTeamMembers()) {
      if (checklistTask.getProcessInstanceReachedCheckList().getProcessChecklistDefinition()
          .getValidators()
          .contains(aDealTeamAffectation.getTeamMember())) {
        validationChecklistTaskFactoryWrapper = new ValidationChecklistTaskFactoryWrapper(
            checklistTask,
            aDealTeamAffectation);
        validationChecklistTask = (ValidationChecklistTask) taskFactory
            .createTask(SpecificTaskTypeEnum.VALIDATION_CHECKLIST_TASK,
                validationChecklistTaskFactoryWrapper);
        result.add(validationChecklistTask);
      }
    }
    return result;
  }
}
