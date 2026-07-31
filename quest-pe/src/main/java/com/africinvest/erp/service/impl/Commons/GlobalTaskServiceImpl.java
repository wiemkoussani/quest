package com.africinvest.erp.service.impl.Commons;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.*;
import com.africinvest.erp.domain.grantManagement.GrantTask;
import com.africinvest.erp.domain.task.*;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.*;
import com.africinvest.erp.dto.checklist.ChecklistDataDto;
import com.africinvest.erp.dto.commons.TaskRetrievalDependencies;
import com.africinvest.erp.dto.fundRaising.EventCalendarDto;
import com.africinvest.erp.dto.task.ChecklistTaskDto;
import com.africinvest.erp.dto.task.TaskDto;
import com.africinvest.erp.dto.workflow.ValidationChecklistTaskDto;
import com.africinvest.erp.enumerations.EventCalendarCategoryEnum;
import com.africinvest.erp.enumerations.GenericTaskTypeEnum;
import com.africinvest.erp.enumerations.SpecificTaskTypeEnum;
import com.africinvest.erp.enumerations.TaskStatusEnum;
import com.africinvest.erp.exception.TaskNotFoundException;
import com.africinvest.erp.repository.grantmanagement.GrantTaskRepository;
import com.africinvest.erp.repository.task.*;
import com.africinvest.erp.repository.workflow.*;
import com.africinvest.erp.service.Commons.IGlobalTaskService;
import com.africinvest.erp.service.process.IProcessDocumentTasksService;
import com.africinvest.erp.service.process.IProcessUploadTasksService;
import java.util.*;
import java.util.concurrent.ForkJoinPool;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GlobalTaskServiceImpl implements IGlobalTaskService {

  private final ChecklistDataRepository checklistDataRepository;
  private final DynamicValidationRequestRepository dynamicValidationRequestRepository;
  private final SessionBean sessionBean;
  private final DynamicMoreInformationRequestRepository dynamicMoreInformationRequestRepository;
  private final ManualTaskRepository manualTaskRepository;
  private final MissionTaskRepository missionTaskRepository;
  private final ExpenseTaskRepository expenseTaskRepository;
  private final DeliverableTaskDispatchRepository deliverableTaskDispatchRepository;
  private final DeliverableTaskInstanceRepository deliverableTaskInstanceRepository;
  private final DeliverableTaskInstanceValidationRepository deliverableTaskInstanceValidationRepository;
  private final UploadArtifactTaskRepository uploadArtifactTaskRepository;
  private final ValidationArtifactTaskRepository validationArtifactTaskRepository;
  private final ValidationStepTaskRepository validationStepTaskRepository;
  private final UpdateDocumentRequestRepository updateDocumentRequestRepository;
  private final TaskRepository taskRepository;
  private final TaskMapper taskMapper;
  private final TaskOpportunityMapper taskOpportunityMapper;
  private final ProcessTasksMapper processTasksMapper;
  private final IProcessDocumentTasksService processDocumentTasksService;
  private final FillFieldsFormTaskRepository fillFieldsFormTaskRepository;
  private final ValidationFieldsFormTaskRepository validationFieldsFormTaskRepository;
  private final ChecklistTaskRepository checklistTaskRepository;
  private final ValidationChecklistTaskRepository validationChecklistTaskRepository;
  private final CustomChecklistMapper customChecklistMapper;
  private final DeliverableTasksMapper deliverableTasksMapper;
  private final GrantTaskRepository grantTaskRepository;
  @Lazy
  private final WorkflowDefinitionMapper workflowDefinitionMapper;
  private final UpdateTaskRepository updateTaskRepository;
  private final TaskOpportunityEvaluationRepository taskOpportunityEvaluationRepository;
  private final TaskOpportunityValidationRepository taskOpportunityValidationRepository;
  private final IProcessUploadTasksService processUploadTasksService;

  @Override
  @Transactional
  public List<TaskDto> getAllTasks() {
    AIUser currentUser = sessionBean.getUser();
    ForkJoinPool pool = new ForkJoinPool();
    TaskRetrieval taskRetrieval = new TaskRetrieval(
        new TaskRetrievalDependencies(GenericTaskTypeEnum.ALL, this, currentUser));
    List<Task> retrievedTasks = pool.invoke(taskRetrieval);
    pool.shutdown();
    return retrievedTasks.stream().map(taskMapper::taskToTaskDto).collect(Collectors.toList());
  }

  @Override
  public List<Task> getAllTasksByTypeAndUser(SpecificTaskTypeEnum specificType, AIUser user) {
    return extractTasksByTypeAndUser(specificType, user);
  }

  @Override
  public TaskDto archiveTaskByUser(Long taskId, SpecificTaskTypeEnum taskType,
      Boolean changeToCurrentTasks) throws TaskNotFoundException {
    AIUser user = sessionBean.getUser();
    Task task = null;
    switch (taskType) {
      case DYNAMIC_VALIDATION_REQUEST, DYNAMIC_MORE_INFORMATION_REQUEST, DELETE:
        task = archiveArchivalbeTaskByUser(taskId, changeToCurrentTasks);
        break;
      case MANUAL:
      case RBAC:
      case DELIVERABLE_TASK_DISPATCH, DELIVERABLE_TASK_INSTANCE, DELIVERABLE_TASK_INSTANCE_VALIDATION,
           UPLOAD_ARTIFACT_TASK, VALIDATION_ARTIFACT_TASK, VALIDATION_STEP_TASK, UPDATE_DOCUMENT_REQUEST,
           UPDATE_DOCUMENT, FILL_MANDATORY_FIELDS_FORM_TASK, VALIDATION_FORM_TASK, CHECKLIST_TASK,
           VALIDATION_CHECKLIST_TASK:
        task = taskRepository.findById(taskId)
            .orElse(null);
        if (task instanceof ArchivableByUsers archivabletask) {
          archiveArchivalbeTaskByUser(changeToCurrentTasks, archivabletask, user);
        }
        break;
      default:
        break;
    }
    taskRepository.save(task);
    return taskMapper.taskToTaskDto(task);
  }

  public Task archiveArchivalbeTaskByUser(Long taskId, Boolean changeToCurrentTasks) throws TaskNotFoundException {
    Task task;
    task = taskRepository.findById(
        taskId).orElse(null);
    if (task == null) {
      throw new TaskNotFoundException();
    }
    task.setArchived(changeToCurrentTasks);
    return task;
  }

  public void archiveArchivalbeTaskByUser(Boolean changeToCurrentTasks, ArchivableByUsers archivableTask, AIUser user)
      throws TaskNotFoundException {
    if (archivableTask == null) {
      throw new TaskNotFoundException();
    }
    archivableTask.setArchived(changeToCurrentTasks);
    if (changeToCurrentTasks) {
      archivableTask.getArchivedByUsers().add(user);
    } else {
      archivableTask.getArchivedByUsers().removeIf(e -> e.getId().equals(user.getId()));
    }
  }

  @Override
  public TaskDto getTaskDetails(Long taskId, SpecificTaskTypeEnum taskType) {
    return switch (taskType) {
      case DYNAMIC_VALIDATION_REQUEST -> getDynamicValidationRequestDetails(taskId);
      case DYNAMIC_MORE_INFORMATION_REQUEST -> getDynamicMoreInformationRequestDetails(taskId);
      case RBAC, DELETE, MANUAL -> getManualTaskDetails(taskId);
      case DELIVERABLE_TASK_DISPATCH -> getDeliverableTaskDispatchDetails(taskId);
      case DELIVERABLE_TASK_INSTANCE -> getDeliverableTaskInstanceDetails(taskId);
      case DELIVERABLE_TASK_INSTANCE_VALIDATION -> getDeliverableTaskInstanceValidationDetails(taskId);
      case UPLOAD_ARTIFACT_TASK -> getUploadArtifactTaskDetailsDto(taskId);
      case VALIDATION_ARTIFACT_TASK -> getValidationArtifactTaskDetails(taskId);
      case VALIDATION_STEP_TASK -> getValidationStepTaskDetails(taskId);
      case UPDATE_DOCUMENT_REQUEST -> getUpdateDocumentRequestDetails(taskId);
      case UPDATE_DOCUMENT -> getUpdateTaskDetails(taskId);
      case FILL_MANDATORY_FIELDS_FORM_TASK -> getFillMandatoryFieldsFormTaskDetails(taskId);
      case VALIDATION_FORM_TASK -> getValidationFormTaskDetails(taskId);
      case CHECKLIST_TASK -> getCheckListTaskDetailsDto(taskId);
      case VALIDATION_CHECKLIST_TASK -> getValidationCheckListTaskDetailsDto(taskId);
      case DEAL_VALIDATION_TASK -> getDealValidationTaskDetails(taskId);
      case DEAL_EVALUATION_TASK -> getDealEvaluationTaskDetails(taskId);
      case MISSION_REQUEST_VALIDATION_TASK -> getMissionRequestValidationTaskDetails(taskId);
      default -> new TaskDto();
    };
  }

  public TaskDto getDynamicValidationRequestDetails(Long taskId) {
    DynamicValidationRequest request = dynamicValidationRequestRepository.findById(taskId).orElse(null);
    return workflowDefinitionMapper.dynamicValidationRequestToDynamicValidationRequestDto(request);
  }

  public TaskDto getDynamicMoreInformationRequestDetails(Long taskId) {
    DynamicMoreInformationRequest request = dynamicMoreInformationRequestRepository.findById(taskId).orElse(null);
    return workflowDefinitionMapper.dynamicMoreInformationRequestToDynamicMoreInformationRequestDto(request);
  }

  public TaskDto getManualTaskDetails(Long taskId) {
    ManualTask manualTask = manualTaskRepository.findById(taskId).orElse(null);
    return taskMapper.manualTaskToManualTaskDto(manualTask);
  }

  public TaskDto getDeliverableTaskDispatchDetails(Long taskId) {
    DeliverableTaskDispatch task = deliverableTaskDispatchRepository.findById(taskId).orElse(null);
    return deliverableTasksMapper.deliverableTaskDispatchToDeliverableTaskDto(task);
  }

  public TaskDto getDeliverableTaskInstanceDetails(Long taskId) {
    DeliverableTaskInstance task = deliverableTaskInstanceRepository.findById(taskId).orElse(null);
    return deliverableTasksMapper.deliverableTaskInstanceToDeliverableTaskDto(task);
  }

  public TaskDto getDeliverableTaskInstanceValidationDetails(Long taskId) {
    DeliverableTaskInstanceValidation task = deliverableTaskInstanceValidationRepository.findById(taskId).orElse(null);
    return deliverableTasksMapper.deliverableTaskInstanceValidationToDeliverableTaskDto(task);
  }

  public TaskDto getValidationArtifactTaskDetails(Long taskId) {
    ValidationArtifactTask task = validationArtifactTaskRepository.findById(taskId).orElse(null);
    return processTasksMapper.validationArtifactTaskToValidationArtifactTaskDto(task);
  }

  public TaskDto getValidationStepTaskDetails(Long taskId) {
    ValidationStepTask task = validationStepTaskRepository.findById(taskId).orElse(null);
    return processTasksMapper.validationStepTaskToValidationStepTaskDto(task);
  }

  public TaskDto getUpdateDocumentRequestDetails(Long taskId) {
    UpdateDocumentRequest task = updateDocumentRequestRepository.findById(taskId).orElse(null);
    return processDocumentTasksService.toUpdateDocumentRequestDtoList(Collections.singletonList(task)).get(0);
  }

  public TaskDto getUpdateTaskDetails(Long taskId) {
    UpdateTask task = updateTaskRepository.findById(taskId).orElse(null);
    return taskMapper.updateTaskToUpdateDocumentTaskDto(task);
  }

  public TaskDto getFillMandatoryFieldsFormTaskDetails(Long taskId) {
    FillFieldsFormTask task = fillFieldsFormTaskRepository.findById(taskId).orElse(null);
    return processTasksMapper.fillFieldsFormTaskToFillFieldsFormDto(task);
  }

  public TaskDto getValidationFormTaskDetails(Long taskId) {
    ValidationFieldsFormTask task = validationFieldsFormTaskRepository.findById(taskId).orElse(null);
    return processTasksMapper.validationFieldsFormTaskToValidationFieldsFormTaskDto(task);
  }

  public TaskDto getDealValidationTaskDetails(Long taskId) {
    TaskOpportunityValidation task = taskOpportunityValidationRepository.findById(taskId).orElse(null);
    return taskOpportunityMapper.taskOpportunityValidationToTaskOpportunityValidationDto(task);
  }

  public TaskDto getDealEvaluationTaskDetails(Long taskId) {
    TaskOpportunityEvaluation task = taskOpportunityEvaluationRepository.findById(taskId).orElse(null);
    return taskOpportunityMapper.taskOpportunityEvaluationToTaskOpportunityEvaluationDto(task);
  }

  public TaskDto getMissionRequestValidationTaskDetails(Long taskId) {
    MissionTask task = missionTaskRepository.findById(taskId).orElse(null);
    return task != null ? taskMapper.missionTaskToMissionTaskDto(task) : new TaskDto();
  }

  public TaskDto getUploadArtifactTaskDetailsDto(Long taskId) {
    TaskDto detailsDto;
    UploadArtifactTask uploadArtifactTask = uploadArtifactTaskRepository.findById(taskId)
        .orElse(null);
    List<UploadArtifactTask> tasks = uploadArtifactTaskRepository.findActiveByUserAndReachedStep(
        sessionBean.getUser(),
        uploadArtifactTask.getProcessInstanceReachedArtifact().getProcessInstanceReachedStep());
    detailsDto = processTasksMapper.uploadArtifactTaskListToUploadArtifactTaskGroupHeaderDtoList(
        tasks).get(0);
    return detailsDto;
  }

  public TaskDto getValidationCheckListTaskDetailsDto(Long taskId) {
    TaskDto detailsDto;
    ValidationChecklistTask validationChecklistTask = validationChecklistTaskRepository.findById(
        taskId).orElse(null);
    ValidationChecklistTaskDto validationChecklistTaskDto = processTasksMapper.validationChecklistTaskToValidationChecklistTaskDto(
        validationChecklistTask);
    if (validationChecklistTask.getChecklistTask().getChecklistData() != null) {
      validationChecklistTaskDto.setChecklistDataDto(

          customChecklistMapper.checklistDataToChecklistDataDto(
              validationChecklistTask.getChecklistTask().getChecklistData()));
    }
    detailsDto = validationChecklistTaskDto;
    return detailsDto;
  }

  public TaskDto getCheckListTaskDetailsDto(Long taskId) {
    TaskDto detailsDto;
    ChecklistTask checklistTask = checklistTaskRepository.findById(taskId).orElse(null);
    ChecklistTaskDto checklistTaskDto = processTasksMapper.checklistTaskToCheckListTaskDto(
        checklistTask);
    if (Boolean.TRUE.equals(checklistTask.getFromRejection())) {
      checklistTaskDto.setChecklistDataDto(
          customChecklistMapper.checklistDataToChecklistDataDto(
              checklistTask.getChecklistData()));
    } else {
      if (checklistTask.getSavedChecklistData() != null) {
        checklistTaskDto.setChecklistDataDto(
            customChecklistMapper.checklistDataToChecklistDataDto(
                checklistTask.getSavedChecklistData()));
      } else {
        checklistTaskDto.setChecklistDataDto(getChecklistData(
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
        ));
      }
    }

    detailsDto = checklistTaskDto;
    return detailsDto;
  }


  public List<Task> extractTasksByTypeAndUser(SpecificTaskTypeEnum type, AIUser user, List<Date>... dateInterval) {
    List<Task> tasks = new ArrayList<>();
    boolean withDateRestrictions = dateInterval.length > 0;
    Date startDate = withDateRestrictions ? dateInterval[0].get(0) : null;
    Date endDate = withDateRestrictions ? dateInterval[0].get(1) : null;

    switch (type) {
      case DYNAMIC_VALIDATION_REQUEST:
        tasks.addAll(getDynamicValidationRequestTasks(user, withDateRestrictions, startDate, endDate));
        break;
      case DYNAMIC_MORE_INFORMATION_REQUEST:
        tasks.addAll(getDynamicMoreInformationRequestTasks(user, withDateRestrictions, startDate, endDate));
        break;
      case RBAC, DELETE, MANUAL:
        tasks.addAll(getManualTasks(user, withDateRestrictions, startDate, endDate));
        break;
      case DELIVERABLE_TASK_DISPATCH:
        tasks.addAll(getDeliverableTaskDispatchTasks(user, withDateRestrictions, startDate, endDate));
        break;
      case DELIVERABLE_TASK_INSTANCE:
        tasks.addAll(getDeliverableTaskInstanceTasks(user, withDateRestrictions, startDate, endDate));
        break;
      case DELIVERABLE_TASK_INSTANCE_VALIDATION:
        tasks.addAll(getDeliverableTaskInstanceValidationTasks(user, withDateRestrictions, startDate, endDate));
        break;
      case UPLOAD_ARTIFACT_TASK:
        tasks.addAll(getUploadArtifactTasks(user, withDateRestrictions, startDate, endDate));
        break;
      case VALIDATION_ARTIFACT_TASK:
        tasks.addAll(getValidationArtifactTasks(user, withDateRestrictions, startDate, endDate));
        break;
      case VALIDATION_STEP_TASK:
        tasks.addAll(getValidationStepTasks(user, withDateRestrictions, startDate, endDate));
        break;
      case UPDATE_DOCUMENT_REQUEST:
        tasks.addAll(getUpdateDocumentRequestTasks(user, withDateRestrictions, startDate, endDate));
        break;
      case UPDATE_DOCUMENT:
        tasks.addAll(updateTaskRepository.findActiveByUser(user.getId()));
        break;
      case FILL_MANDATORY_FIELDS_FORM_TASK:
        tasks.addAll(fillFieldsFormTaskRepository.findActiveByUser(user));
        break;
      case VALIDATION_FORM_TASK:
        tasks.addAll(validationFieldsFormTaskRepository.findActiveByUser(user));
        break;
      case CHECKLIST_TASK:
        tasks.addAll(checklistTaskRepository.findActiveByUser(user));
        break;
      case VALIDATION_CHECKLIST_TASK:
        tasks.addAll(validationChecklistTaskRepository.findActiveByUser(user));
        break;
      case MISSION_REQUEST_VALIDATION_TASK:
        tasks.addAll(missionTaskRepository.findByUser(user.getId()));
        break;
      case EXPENSE_TASK:
        tasks.addAll(expenseTaskRepository.findByUser(user.getId()));
        break;
      case GRANT_UPLOAD_DOCUMENT_TASK, GRANT_ORDER_GENERATION_TASK, GRANT_CHECKLIST_TASK, GRANT_VALIDATION_TASK:
        tasks.addAll(getGrantTasks(user, type));
        break;
      case DEAL_VALIDATION_TASK:
        tasks.addAll(taskOpportunityValidationRepository.findByConcernedUserIdAndStatus(user.getId(), TaskStatusEnum.NOT_ANSWERED));
        break;
      case DEAL_EVALUATION_TASK:
        tasks.addAll(taskOpportunityEvaluationRepository.findByConcernedUserIdAndStatus(user.getId(), TaskStatusEnum.NOT_ANSWERED));
        break;
      default:
        break;
    }
    return tasks;
  }

  public List<DeliverableTaskInstance> getDeliverableTaskInstanceTasks(AIUser user, boolean withDateRestrictions, Date startDate,
      Date endDate) {
    return withDateRestrictions ?
        deliverableTaskInstanceRepository.findByValidatorIdAndStatusAndNotArchivedByUserIdAndCreationDateBetween(
            user.getId(), TaskStatusEnum.NOT_ANSWERED, startDate, endDate) :
        deliverableTaskInstanceRepository.findByValidatorIdAndStatusAndNotArchivedByUserId(user.getId(), TaskStatusEnum.NOT_ANSWERED);
  }

  public List<DeliverableTaskInstanceValidation> getDeliverableTaskInstanceValidationTasks(AIUser user, boolean withDateRestrictions,
      Date startDate, Date endDate) {
    return withDateRestrictions ?
        deliverableTaskInstanceValidationRepository.findByValidatorIdAndStatusAndNotArchivedByUserIdAndCreationDateBetween(
            user.getId(), TaskStatusEnum.NOT_ANSWERED, startDate, endDate) :
        deliverableTaskInstanceValidationRepository.findByValidatorIdAndStatusAndNotArchivedByUserId(user.getId(),
            TaskStatusEnum.NOT_ANSWERED);
  }

  public List<ValidationArtifactTask> getValidationArtifactTasks(AIUser user, boolean withDateRestrictions, Date startDate, Date endDate) {
    return withDateRestrictions ?
        validationArtifactTaskRepository.findActiveByUserAndCreationDateBetween(user, startDate, endDate) :
        validationArtifactTaskRepository.findActiveByUser(user);
  }

  public List<ValidationStepTask> getValidationStepTasks(AIUser user, boolean withDateRestrictions, Date startDate, Date endDate) {
    return withDateRestrictions ?
        validationStepTaskRepository.findActiveByUserAndCreationDateBetween(user, startDate, endDate) :
        validationStepTaskRepository.findActiveByUser(user);
  }

  public List<UpdateDocumentRequest> getUpdateDocumentRequestTasks(AIUser user, boolean withDateRestrictions, Date startDate,
      Date endDate) {
    return withDateRestrictions ?
        updateDocumentRequestRepository.findActiveByUserAndCreationDateBetween(user, startDate, endDate) :
        updateDocumentRequestRepository.findActiveByUser(user);
  }

  public List<GrantTask> getGrantTasks(AIUser user, SpecificTaskTypeEnum type) {
    return grantTaskRepository.findByConcernedUser_IdAndSpecificTypeAndStatus(
        user.getId(), type, TaskStatusEnum.NOT_ANSWERED);
  }

  public List<DeliverableTaskDispatch> getDeliverableTaskDispatchTasks(AIUser user, boolean withDateRestrictions, Date startDate,
      Date endDate) {
    return withDateRestrictions
        ? deliverableTaskDispatchRepository.findByTaskOwnerIdAndStatusAndNotArchivedByUserIdAndCreationDateBetween(
        user.getId(), TaskStatusEnum.NOT_ANSWERED, startDate, endDate)
        : deliverableTaskDispatchRepository.findByTaskOwnerIdAndStatusAndNotArchivedByUserId(
            user.getId(), TaskStatusEnum.NOT_ANSWERED);
  }

  public List<ManualTask> getManualTasks(AIUser user, boolean withDateRestrictions, Date startDate, Date endDate) {
    return withDateRestrictions
        ? manualTaskRepository.findByAssigneeIdAndStatusAndCreationDateBetween(user.getId(),
        TaskStatusEnum.NOT_ANSWERED, startDate, endDate)
        : manualTaskRepository.findByAssigneeIdAndStatus(user.getId(),
            TaskStatusEnum.NOT_ANSWERED);
  }

  public List<DynamicMoreInformationRequest> getDynamicMoreInformationRequestTasks(AIUser user, boolean withDateRestrictions,
      Date startDate,
      Date endDate) {
    List<DynamicMoreInformationRequest> dynamicMoreInformationRequests = new ArrayList<>();
    dynamicMoreInformationRequests.addAll(withDateRestrictions
        ? dynamicMoreInformationRequestRepository.findByConcernedAndAnswerIsNullAndCreationDateBetween(
        user, startDate, endDate)
        : dynamicMoreInformationRequestRepository.findByConcernedAndAnswerIsNull(user));
    dynamicMoreInformationRequests.addAll(withDateRestrictions
        ? dynamicMoreInformationRequestRepository.findByCreatedByAndAnswerIsNotNullAndCurrentMoreInformationRequestTrueAndDynamicValidationRequestStatusAndCreationDateBetween(
        user, TaskStatusEnum.NOT_ANSWERED, startDate, endDate)
        : dynamicMoreInformationRequestRepository
            .findByCreatedByAndAnswerIsNotNullAndCurrentMoreInformationRequestTrueAndDynamicValidationRequestStatus(
                user, TaskStatusEnum.NOT_ANSWERED));
    return dynamicMoreInformationRequests;
  }

  public List<DynamicValidationRequest> getDynamicValidationRequestTasks(AIUser user, boolean withDateRestrictions,
      Date startDate, Date endDate) {

    return withDateRestrictions ?
        dynamicValidationRequestRepository
            .findByValidatorIdAndStatusAndHasMoreInformationRequestFalseAndCreationDateBetween(
                user.getId(),
                TaskStatusEnum.NOT_ANSWERED,
                startDate,
                endDate)
        : dynamicValidationRequestRepository
            .findByValidatorIdAndStatusAndHasMoreInformationRequestFalseOrderByCreationDateDesc(
                user.getId(),
                TaskStatusEnum.NOT_ANSWERED);
  }

  public List<Task> getUploadArtifactTasks(AIUser user, boolean withDateRestrictions, Date startDate, Date endDate) {
    List<Task> uploadArtifactTasks = new ArrayList<>();
    List<UploadArtifactTask> uploadArtifactTaskList = withDateRestrictions
        ? uploadArtifactTaskRepository.findActiveByUserAndCreationDateBetween(user, startDate,
        endDate) : uploadArtifactTaskRepository.findActiveByUser(user);
    Map<ProcessInstanceReachedStep, List<UploadArtifactTask>> stepToArtifacts = processUploadTasksService.getProcessInstanceReachedStepToUploadArtifactMap(
        uploadArtifactTaskList);
    for (Map.Entry<ProcessInstanceReachedStep, List<UploadArtifactTask>> entry : stepToArtifacts.entrySet()) {
      if (entry.getValue().get(0).getProcessInstanceReachedArtifact()
          .getProcessInstanceReachedStep()
          .getProcessInstance().getDeal() == null) {
        System.out.println("THIS PROCESS INSTANCE" + entry.getValue().get(0)
            .getProcessInstanceReachedArtifact()
            .getProcessInstanceReachedStep().getProcessInstance().getId() + "HAS NO DEAL");
        continue;
      }
      uploadArtifactTasks.add(entry.getValue().get(0));
    }
    return uploadArtifactTasks;
  }

  @Override
  public List<Task> getAllTasksByTypeAndUserBetweenDates(SpecificTaskTypeEnum specificType,
      AIUser currentUser, Date startDate, Date endDate) {
    return extractTasksByTypeAndUser(specificType, currentUser,
        Arrays.asList(startDate, endDate));
  }

  @Override
  public EventCalendarDto toEventCalendarDto(Task task) {
    EventCalendarDto event = new EventCalendarDto();
    if (task.getCreationDate() != null) {
      event.setStart(task.getCreationDate());
    }
    if (task.getDeadline() != null) {
      event.setEnd(task.getDeadline());
    } else {
      event.setEnd(task.getCreationDate());
    }
    if (task.getSubject() != null) {
      event.setTitle(task.getSubject());
    }
    event.setType(getEventTypeByTaskSpecificType(task.getSpecificType()));
    return event;
  }

  public EventCalendarCategoryEnum getEventTypeByTaskSpecificType(SpecificTaskTypeEnum taskType) {
    return switch (taskType) {
      case DYNAMIC_VALIDATION_REQUEST:
      case DYNAMIC_MORE_INFORMATION_REQUEST:
        yield EventCalendarCategoryEnum.WORKFLOW;
      case MANUAL:
      case RBAC:
      case DELETE:
        yield EventCalendarCategoryEnum.MANUAL;
      case DELIVERABLE_TASK_INSTANCE:
      case DELIVERABLE_TASK_DISPATCH:
      case DELIVERABLE_TASK_INSTANCE_VALIDATION:
        yield EventCalendarCategoryEnum.DELIVERABLE_TASK;
      case UPLOAD_ARTIFACT_TASK:
      case VALIDATION_ARTIFACT_TASK:
      case VALIDATION_STEP_TASK:
      case UPDATE_DOCUMENT_REQUEST:
      case FILL_MANDATORY_FIELDS_FORM_TASK:
      case VALIDATION_FORM_TASK:
      case CHECKLIST_TASK:
      case VALIDATION_CHECKLIST_TASK:
        yield EventCalendarCategoryEnum.PROCESS_TASK;
      default:
        yield null;
    };
  }

  public void changeUpdateTaskActive(Long taskId) {
    updateTaskRepository.setUpdateTaskActive(taskId);

  }

  public ChecklistDataDto getChecklistData(WorkflowInstance workflowInstance,
      ChecklistInstance checklistInstance) {
    ChecklistData checklistData = getLastCheckListData(workflowInstance, checklistInstance);
    if (checklistData != null) {
      return customChecklistMapper.checklistDataToChecklistDataDto(checklistData);
    } else {
      return new ChecklistDataDto();
    }
  }

  public ChecklistData getLastCheckListData(
      WorkflowInstance workflowInstance,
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
}
