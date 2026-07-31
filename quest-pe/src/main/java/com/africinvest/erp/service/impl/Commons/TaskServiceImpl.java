package com.africinvest.erp.service.impl.Commons;

import static com.africinvest.erp.enumerations.MissionRequestStatusEnum.SUBMITTED;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.AIUserMapper;
import com.africinvest.erp.converters.mappers.TaskMapper;
import com.africinvest.erp.converters.mappers.WorkflowDefinitionMapper;
import com.africinvest.erp.domain.mission.Expense;
import com.africinvest.erp.domain.mission.Mission;
import com.africinvest.erp.domain.mission.MissionRequest;
import com.africinvest.erp.domain.task.*;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.*;
import com.africinvest.erp.dto.commons.TaskRetrievalDependencies;
import com.africinvest.erp.dto.fundRaising.EventCalendarDto;
import com.africinvest.erp.dto.task.*;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.enumerations.GenericTaskTypeEnum;
import com.africinvest.erp.enumerations.NotificationTaskTypeEnum;
import com.africinvest.erp.enumerations.QuestAppTypeEnum;
import com.africinvest.erp.enumerations.SpecificTaskTypeEnum;
import com.africinvest.erp.exception.*;
import com.africinvest.erp.repository.grantmanagement.GrantTaskRepository;
import com.africinvest.erp.repository.mission.ExpenseRepository;
import com.africinvest.erp.repository.mission.MissionRepository;
import com.africinvest.erp.repository.mission.MissionRequestRepository;
import com.africinvest.erp.repository.task.*;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.repository.workflow.*;
import com.africinvest.erp.service.Commons.IGlobalTaskService;
import com.africinvest.erp.service.Commons.IPushNotificationService;
import com.africinvest.erp.service.Commons.ITaskService;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ForkJoinPool;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TaskServiceImpl implements ITaskService {

  private final UpdateTaskRepository updateTaskRepository;

  private final ManualTaskRepository manualTaskRepository;

  private final DynamicValidationRequestRepository dynamicValidationRequestRepository;

  private final DynamicMoreInformationRequestRepository dynamicMoreInformationRequestRepository;

  private final MissionRequestRepository missionRequestRepository;

  private final MissionRepository missionRepository;

  private final ExpenseRepository expenseRepository;

  private final MissionTaskRepository missionTaskRepository;

  private final ExpenseTaskRepository expenseTaskRepository;

  private final TaskMapper taskMapper;

  @Lazy
  private final WorkflowDefinitionMapper workflowDefinitionMapper;

  private final SessionBean sessionBean;

  private final DelegationTaskRepository delegationTaskRepository;

  private final IPushNotificationService pushNotificationService;

  private final MessageNotificationRepository messageNotificationRepository;

  private final DeliverableTaskInstanceRepository deliverableTaskInstanceRepository;

  private final DeliverableTaskDispatchRepository deliverableTaskDispatchRepository;

  private final DeliverableTaskInstanceValidationRepository deliverableTaskInstanceValidationRepository;

  private final ValidationStepTaskRepository validationStepTaskRepository;

  private final ValidationArtifactTaskRepository validationArtifactTaskRepository;

  private final UploadArtifactTaskRepository uploadArtifactTaskRepository;

  private final AIUserRepository userRepository;

  private final TaskFactoryService taskFactoryService;

  private final TaskRepository taskRepository;

  private final UpdateDocumentRequestRepository updateDocumentRequestRepository;

  private final IGlobalTaskService globalTaskService;

  private final FillFieldsFormTaskRepository fillFieldsFormTaskRepository;

  private final ChecklistTaskRepository checklistTaskRepository;

  private final ValidationChecklistTaskRepository validationChecklistTaskRepository;

  private final AIUserMapper aiUserMapper;

  private final ValidationFieldsFormTaskRepository validationFieldsFormTaskRepository;

  private final GrantTaskRepository grantTaskRepository;


  @Override
  @Transactional
  public List<EventCalendarDto> getTasksBetweenDates(Date startDate, Date endDate) {
    List<EventCalendarDto> eventsDto;
    AIUser currentUser = sessionBean.getUser();
    ForkJoinPool pool = new ForkJoinPool();
    CalendarTaskEventRetrieval taskRetrieval = new CalendarTaskEventRetrieval(
        new TaskRetrievalDependencies(GenericTaskTypeEnum.ALL, globalTaskService, currentUser,
            startDate, endDate));
    List<Task> calendarTaskEvents = pool.invoke(taskRetrieval);
    pool.shutdown();
    eventsDto = calendarTaskEvents.stream().map(task -> globalTaskService.toEventCalendarDto(task))
        .collect(Collectors.toList());
    return eventsDto;
  }


  @Override
  @Transactional
  public void forwardTask(DelegationTaskDto delegationTask)
      throws UserNotFoundException, ValidationRequestNotFoundException, MoreInformationRequestNotFoundException,
      ManualTaskNotFoundException, DeliverableTaskNotFoundException {
    AIUser user = delegationTask.getSender() != null ? userRepository.findById(
        delegationTask.getSender().getId()).orElse(null) : sessionBean.getUser();
    AIUser sender = sessionBean.getUser();
    if (user == null || sender == null) {
      throw new UserNotFoundException();
    }
    TaskAndNotificationType taskAndNotificationType = null;
    MessageNotification msgNotification = null;
    SpecificTaskTypeEnum taskType = delegationTask.getSpecificType();
    if (taskType.getGenericType().equals(GenericTaskTypeEnum.MANUAL_TASK)) {
      taskAndNotificationType = forwardManualTask(delegationTask, user);
    } else if (taskType.getGenericType().equals(GenericTaskTypeEnum.WORKFLOW_TASK)) {
      taskAndNotificationType = forwardWorkflowTask(delegationTask, taskType);
    } else if (taskType.getGenericType().equals(GenericTaskTypeEnum.DELIVERABLE_TASK)) {
      taskAndNotificationType = forwardDeliverableTask(delegationTask, taskType, user, taskAndNotificationType);
    } else if (taskType.getGenericType().equals(GenericTaskTypeEnum.PROCESS_TASK)) {
      taskAndNotificationType = forwardProcessTask(delegationTask, taskType, user);
    } else if (taskType.equals(SpecificTaskTypeEnum.UPDATE_DOCUMENT)) {
      taskAndNotificationType = forwardUpdateDocumentTask(delegationTask, user);

    }
    Task task = taskAndNotificationType.task();
    NotificationTaskTypeEnum notificationType = taskAndNotificationType.notificationType();
    taskAndNotificationType.task.setDelegated(true);
    taskRepository.save(task);
    msgNotification = new MessageNotification(aiUserMapper.aiUserDtoToSimpleAIUser(delegationTask.getDelegate()),
        notificationType, task.getId());
    this.pushNotificationService.pushToUserAfterTransactionCommit(
        delegationTask.getDelegate().getId() + QuestAppTypeEnum.ERP.toString(), "newTask", "New Task Received");
    messageNotificationRepository.save(msgNotification);
    DelegationTask delegation = taskMapper.delegationTaskDtoToDelegationTask(delegationTask);
    delegation.setSender(sender);
    delegation.setCreationDate(new Date());
    delegationTaskRepository.save(delegation);
  }

  public TaskAndNotificationType forwardUpdateDocumentTask(DelegationTaskDto delegationTask, AIUser user) {
    TaskAndNotificationType taskAndNotificationType;
    System.out.println("m in update  document task ");
    UpdateTask updateDocumentTask = updateTaskRepository.findById(delegationTask.getTaskId())
        .orElse(null);
    updateDocumentTask.getConcernedUsers()
        .add(aiUserMapper.aiUserDtoToAIUser(delegationTask.getDelegate()));
    updateDocumentTask.getConcernedUsers().removeIf(e -> e.getId().equals(user.getId()));
    taskAndNotificationType = new TaskAndNotificationType(updateDocumentTask,
        null);
    return taskAndNotificationType;
  }

  public TaskAndNotificationType forwardManualTask(DelegationTaskDto delegationTask, AIUser user)
      throws ManualTaskNotFoundException {
    TaskAndNotificationType taskAndNotificationType;
    ManualTask manualTask = manualTaskRepository.findById(delegationTask.getTaskId())
        .orElse(null);
    if (manualTask == null) {
      throw new ManualTaskNotFoundException();
    }
    manualTask.getAssignees().removeIf(e -> e.getId().equals(user.getId()));
    manualTask.getAssignees().add(aiUserMapper.aiUserDtoToAIUser(delegationTask.getDelegate()));
    taskAndNotificationType = new TaskAndNotificationType(manualTask, NotificationTaskTypeEnum.MANUAL_TASK);
    return taskAndNotificationType;
  }

  public TaskAndNotificationType forwardProcessTask(DelegationTaskDto delegationTask, SpecificTaskTypeEnum taskType, AIUser user) {
    TaskAndNotificationType taskAndNotificationType;
    if (taskType.equals(SpecificTaskTypeEnum.UPLOAD_ARTIFACT_TASK)) {
      UploadArtifactTask uploadTask = uploadArtifactTaskRepository.findById(
          delegationTask.getTaskId()).orElse(null);
      uploadTask.setDelegateUser(aiUserMapper.aiUserDtoToAIUser(delegationTask.getDelegate()));
      taskAndNotificationType = new TaskAndNotificationType(uploadTask,
          NotificationTaskTypeEnum.PROCESS_UPLOAD_ARTIFACT);

    } else if (taskType.equals(SpecificTaskTypeEnum.VALIDATION_ARTIFACT_TASK)) {
      ValidationArtifactTask validationTask = validationArtifactTaskRepository.findById(
          delegationTask.getTaskId()).orElse(null);
      validationTask.setDelegateUser(
          aiUserMapper.aiUserDtoToAIUser(delegationTask.getDelegate()));
      taskAndNotificationType = new TaskAndNotificationType(validationTask,
          NotificationTaskTypeEnum.PROCESS_VALIDATION_ARTIFACT);

    } else if (taskType.equals(SpecificTaskTypeEnum.VALIDATION_STEP_TASK)) {
      ValidationStepTask stepTask = validationStepTaskRepository.findById(
          delegationTask.getTaskId()).orElse(null);
      stepTask.setDelegateUser(aiUserMapper.aiUserDtoToAIUser(delegationTask.getDelegate()));
      taskAndNotificationType = new TaskAndNotificationType(stepTask,
          NotificationTaskTypeEnum.PROCESS_VALIDATION_STEP);

    } else if (taskType.equals(SpecificTaskTypeEnum.FILL_MANDATORY_FIELDS_FORM_TASK)) {
      FillFieldsFormTask fillFieldsFormTask = fillFieldsFormTaskRepository.findById(
          delegationTask.getTaskId()).orElse(null);
      fillFieldsFormTask.setDelegateUser(
          aiUserMapper.aiUserDtoToAIUser(delegationTask.getDelegate()));
      taskAndNotificationType = new TaskAndNotificationType(fillFieldsFormTask,
          NotificationTaskTypeEnum.PROCESS_FILL_MANDATORY_FIELDS_FORM);

    } else if (taskType.equals(SpecificTaskTypeEnum.CHECKLIST_TASK)) {
      ChecklistTask checklistTask = checklistTaskRepository.findById(
          delegationTask.getTaskId()).orElse(null);
      checklistTask.setDelegateUser(aiUserMapper.aiUserDtoToAIUser(delegationTask.getDelegate()));
      taskAndNotificationType = new TaskAndNotificationType(checklistTask,
          NotificationTaskTypeEnum.PROCESS_CHECKLIST);

    } else {
      UpdateDocumentRequest updateTask = updateDocumentRequestRepository.findById(
          delegationTask.getTaskId()).orElse(null);
      updateTask.getConcernedUsers()
          .add(aiUserMapper.aiUserDtoToAIUser(delegationTask.getDelegate()));
      updateTask.getConcernedUsers().removeIf(e -> e.getId().equals(user.getId()));
      taskAndNotificationType = new TaskAndNotificationType(updateTask,
          NotificationTaskTypeEnum.PROCESS_UPDATE_DOCUMENT);

    }
    return taskAndNotificationType;
  }

  public TaskAndNotificationType forwardDeliverableTask(DelegationTaskDto delegationTask, SpecificTaskTypeEnum taskType, AIUser user,
      TaskAndNotificationType taskAndNotificationType) {
    if (taskType.equals(SpecificTaskTypeEnum.DELIVERABLE_TASK_DISPATCH)) {
      DeliverableTaskDispatch taskDispatch = deliverableTaskDispatchRepository
          .findById(delegationTask.getTaskId()).orElse(null);
      taskDispatch.getUsersValidators()
          .add(aiUserMapper.aiUserDtoToAIUser(delegationTask.getDelegate()));
      taskDispatch.getUsersValidators().removeIf(e -> e.getId().equals(user.getId()));
      taskAndNotificationType = new TaskAndNotificationType(taskDispatch,
          NotificationTaskTypeEnum.DELIVERABLE_BEFORE_VALIDATION);

    } else if (taskType.equals(SpecificTaskTypeEnum.DELIVERABLE_TASK_INSTANCE)) {
      DeliverableTaskInstance taskInstance = deliverableTaskInstanceRepository.findById(
          delegationTask.getTaskId()).orElse(null);
      taskInstance.getUserValidators()
          .add(aiUserMapper.aiUserDtoToAIUser(delegationTask.getDelegate()));
      taskInstance.getUserValidators().removeIf(e -> e.getId().equals(user.getId()));
      taskAndNotificationType = new TaskAndNotificationType(taskInstance,
          NotificationTaskTypeEnum.DELIVERABLE_VALIDATION);

    } else if (taskType.equals(SpecificTaskTypeEnum.DELIVERABLE_TASK_INSTANCE_VALIDATION)) {
      DeliverableTaskInstanceValidation taskInstanceValidation = deliverableTaskInstanceValidationRepository.findById(
          delegationTask.getTaskId()).orElse(null);
      taskInstanceValidation.setConcernedUser(aiUserMapper.aiUserDtoToAIUser(delegationTask.getDelegate()));
      taskAndNotificationType = new TaskAndNotificationType(taskInstanceValidation,
          NotificationTaskTypeEnum.DELIVERABLE_AFTER_VALIDATION);

    }
    return taskAndNotificationType;
  }

  public TaskAndNotificationType forwardWorkflowTask(DelegationTaskDto delegationTask, SpecificTaskTypeEnum taskType)
      throws ValidationRequestNotFoundException, MoreInformationRequestNotFoundException {
    TaskAndNotificationType taskAndNotificationType;
    if (taskType.equals(SpecificTaskTypeEnum.DYNAMIC_VALIDATION_REQUEST)) {
      DynamicValidationRequest validationRequest = dynamicValidationRequestRepository
          .findById(delegationTask.getTaskId()).orElse(null);
      if (validationRequest == null) {
        throw new ValidationRequestNotFoundException();
      }
      validationRequest.setValidator(
          aiUserMapper.aiUserDtoToAIUser(delegationTask.getDelegate()));
      taskAndNotificationType = new TaskAndNotificationType(validationRequest, NotificationTaskTypeEnum.WORKFLOW_VALIDATION_REQUEST);

    } else {
      DynamicMoreInformationRequest answeredIValidationRequest = dynamicMoreInformationRequestRepository
          .findById(delegationTask.getTaskId()).orElse(null);
      if (answeredIValidationRequest == null) {
        throw new MoreInformationRequestNotFoundException();
      }
      answeredIValidationRequest.setConcerned(
          aiUserMapper.aiUserDtoToAIUser(delegationTask.getDelegate()));
      taskAndNotificationType = new TaskAndNotificationType(answeredIValidationRequest,
          NotificationTaskTypeEnum.WORKFLOW_MORE_INFORMATON_REQUEST);

    }
    return taskAndNotificationType;
  }

  @Override
  public MissionTaskDto submit(Long request_id, AIUserDto validatorDto) {
    MissionRequest missionRequest = missionRequestRepository.getReferenceById(request_id);
    missionRequest.setMissionRequestStatus(SUBMITTED);
    AIUser validator = aiUserMapper.aiUserDtoToAIUser(validatorDto);
    missionRequest.setValidator(validator);
    missionRequestRepository.save(missionRequest);
    TaskFactory<MissionTaskWrapper> taskFactory = new TaskFactory<>(
        taskFactoryService);
    MissionTask missionTask = new MissionTask(missionRequest, validator, null);
    MissionTaskWrapper missionTaskWrapper = new MissionTaskWrapper(missionTask, validator);
    MissionTask missionTaskCreated = (MissionTask) taskFactory.createTask(SpecificTaskTypeEnum.MISSION_REQUEST_VALIDATION_TASK,
        missionTaskWrapper);
    MissionTask savedTask = missionTaskRepository.save(missionTaskCreated);
    messageNotificationRepository.save(new MessageNotification(validator, savedTask));
    return (taskMapper.missionTaskToMissionTaskDto(savedTask));
  }

  ;

  @Override
  public ExpenseTaskDto saveExpenseTask(Long expenseId, AIUserDto validatorDto) {
    ExpenseTask savedTask;
    Expense expense = expenseRepository.getReferenceById(expenseId);
    expense.setStatus(SUBMITTED);
    AIUser validator = aiUserMapper.aiUserDtoToAIUser(validatorDto);
    expense.setValidator(validator);
    expenseRepository.save(expense);
    TaskFactory<ExpenseTaskWrapper> taskFactory = new TaskFactory<>(
        taskFactoryService);
    ExpenseTask expenseTask = new ExpenseTask(expense, validator);
    ExpenseTaskWrapper expenseTaskWrapper = new ExpenseTaskWrapper(expenseTask, validator);
    ExpenseTask task = expenseTaskRepository.findByExpense(expenseId);
    if (task != null) {
      expenseTaskRepository.delete(task);
    }
    savedTask = expenseTaskRepository.save((ExpenseTask) taskFactory.createTask(SpecificTaskTypeEnum.EXPENSE_TASK, expenseTaskWrapper));
    messageNotificationRepository.save(new MessageNotification(validator, savedTask));
    return (taskMapper.expenseTaskToExpenseTaskDto(expenseTask));
  }

  @Override
  public MissionTaskDto submitMission(Long idMission, AIUserDto validatorDto) {
    Mission mission = missionRepository.getReferenceById(idMission);
    AIUser validator = aiUserMapper.aiUserDtoToAIUser(validatorDto);
    mission.setValidator(validator);
    Mission savedMission = missionRepository.save(mission);
    System.out.println(savedMission.getLabel());
    TaskFactory<MissionTaskWrapper> taskFactory = new TaskFactory<>(
        taskFactoryService);
    MissionTask missionTask = new MissionTask(null, validator, savedMission);
    MissionTaskWrapper missionTaskWrapper = new MissionTaskWrapper(missionTask, validator);
    MissionTask missionTaskCreated = (MissionTask) taskFactory.createTask(SpecificTaskTypeEnum.MISSION_REQUEST_VALIDATION_TASK,
        missionTaskWrapper);
    MissionTask savedTask = missionTaskRepository.save(missionTaskCreated);
    messageNotificationRepository.save(new MessageNotification(validator, savedTask));
    return (taskMapper.missionTaskToMissionTaskDto(savedTask));
  }

  @Override
  public Long getNewTasksCount() {
    return dynamicMoreInformationRequestRepository.countAllBySeenIsFalseAndConcerned(
        sessionBean.getUser())
        + dynamicValidationRequestRepository.countAllBySeenIsFalseAndValidator(
        sessionBean.getUser())
        + validationStepTaskRepository.countAllBySeenIsFalseAndValidator_ConcreteUser(
        sessionBean.getUser())
        + validationArtifactTaskRepository
        .countAllBySeenIsFalseAndConcernedUser_ConcreteUser(sessionBean.getUser())
        + uploadArtifactTaskRepository.countNewTasks(sessionBean.getUser())
        + messageNotificationRepository
        .countAllBySeenFalseAndReceiverAndManualTaskNotNull(sessionBean.getUser())
        + messageNotificationRepository.countAllBySeenFalseAndReceiverAndMissionTaskNotNull(
        sessionBean.getUser())
        + messageNotificationRepository.countAllBySeenFalseAndReceiverAndExpenseTaskNotNull(
        sessionBean.getUser())
        + messageNotificationRepository.countAllBySeenFalseAndReceiverAndNotificationTypeIsNot(
        sessionBean.getUser(), NotificationTaskTypeEnum.MESSAGE_NOTIFICATION)
        + messageNotificationRepository.countAllBySeenFalseAndReceiverAndNotificationTypeIsNotIn(
        sessionBean.getUser(),
        new ArrayList<>(Arrays.asList(NotificationTaskTypeEnum.MESSAGE_NOTIFICATION,
            NotificationTaskTypeEnum.CHAT_MESSAGE_NOTIFICATION)))
        + updateDocumentRequestRepository.countAllBySeenIsFalseAndConcernedUsersContains(
        sessionBean.getUser())
        + deliverableTaskDispatchRepository.countAllByTaskOwnersContainsAndSeenIsFalse(
        sessionBean.getUser())
        + deliverableTaskInstanceRepository.countAllByUserValidatorsContainsAndSeenIsFalse(
        sessionBean.getUser())
        + deliverableTaskInstanceValidationRepository.countAllByConcernedUserIdAndSeenIsFalse(
        sessionBean.getUserId())
        + fillFieldsFormTaskRepository.countNewTasks(sessionBean.getUser())
        + validationFieldsFormTaskRepository.countAllBySeenIsFalseAndConcernedUser_ConcreteUser(
        sessionBean.getUser())
        + checklistTaskRepository.countNewTasks(sessionBean.getUser())
        + validationChecklistTaskRepository.countAllBySeenIsFalseAndConcernedUser_ConcreteUser(
        sessionBean.getUser())
        + grantTaskRepository.countAllBySeenIsFalseAndConcernedUser(sessionBean.getUser());

  }

  @Override
  @Transactional
  public void markTasksAsSeen() {
    dynamicValidationRequestRepository.markSeenByUser(sessionBean.getUser());
    dynamicMoreInformationRequestRepository.markSeenByUser(sessionBean.getUser());
    validationArtifactTaskRepository.markSeenByUser(sessionBean.getUser());
    validationStepTaskRepository.markSeenByUser(sessionBean.getUser());
    uploadArtifactTaskRepository.markSeenByUser(sessionBean.getUser());
    messageNotificationRepository.markTaskSeenByUser(sessionBean.getUser());
    updateDocumentRequestRepository.markTaskSeenByUser(sessionBean.getUser());
    deliverableTaskDispatchRepository.markTaskSeenByUser(sessionBean.getUser());
    deliverableTaskInstanceRepository.markTaskSeenByUser(sessionBean.getUser());
    deliverableTaskInstanceValidationRepository.markTaskSeenByUser(sessionBean.getUserId());
    fillFieldsFormTaskRepository.markSeenByUser(sessionBean.getUser());
    validationFieldsFormTaskRepository.markSeenByUser(sessionBean.getUser());
    checklistTaskRepository.markSeenByUser(sessionBean.getUser());
    validationChecklistTaskRepository.markSeenByUser(sessionBean.getUser());
    grantTaskRepository.markSeenByUser(sessionBean.getUser());
    missionTaskRepository.markSeenByUser(sessionBean.getUser());
  }

  @Override
  public void deleteMissionRequestTask(Long id) {
    missionTaskRepository.deleteById(id);
  }

  public record TaskAndNotificationType(Task task, NotificationTaskTypeEnum notificationType) {

  }
}
