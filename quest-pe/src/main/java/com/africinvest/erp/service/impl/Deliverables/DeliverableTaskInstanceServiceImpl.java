package com.africinvest.erp.service.impl.Deliverables;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.dealAndCompanyOpportunity.CompanyOpportunity;
import com.africinvest.erp.domain.deliverable.DeliverablePeriodIdentifier;
import com.africinvest.erp.domain.deliverable.DeliverablePeriodTaskInstance;
import com.africinvest.erp.domain.deliverable.Template;
import com.africinvest.erp.domain.deliverable.TemplateData;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.task.*;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.userManagement.CompanyPortalUser;
import com.africinvest.erp.dto.deliverables.DeliverableTaskInstanceRejectedDto;
import com.africinvest.erp.dto.task.TaskInstanceFactoryWrapper;
import com.africinvest.erp.dto.task.TaskInstanceValidationFactoryWrapper;
import com.africinvest.erp.enumerations.*;
import com.africinvest.erp.exception.DeliverableConflictFoundException;
import com.africinvest.erp.exception.TaskValidatedException;
import com.africinvest.erp.repository.deliverable.DeliverablePeriodTaskInstanceRepository;
import com.africinvest.erp.repository.task.DeliverableTaskInstanceRepository;
import com.africinvest.erp.repository.task.DeliverableTaskInstanceValidationRepository;
import com.africinvest.erp.repository.task.DeliverableTaskInstanceValidationStatusHistoryRepository;
import com.africinvest.erp.repository.task.TaskOpportunityNotificationRepository;
import com.africinvest.erp.repository.userManagement.CompanyPortalUserRepository;
import com.africinvest.erp.service.Commons.IPushNotificationService;
import com.africinvest.erp.service.Deliverables.IDeliverableTaskInstanceService;
import com.africinvest.erp.service.Deliverables.IDeliverableTaskMetricsService;
import com.africinvest.erp.service.impl.Commons.TaskFactory;
import com.africinvest.erp.service.impl.Commons.TaskFactoryService;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DeliverableTaskInstanceServiceImpl implements IDeliverableTaskInstanceService {


  private final DeliverableTaskInstanceRepository deliverableTaskInstanceRepository;
  private final DeliverablePeriodTaskInstanceRepository deliverablePeriodTaskInstanceRepository;
  private final DeliverableTaskInstanceValidationRepository deliverableTaskInstanceValidationRepository;
  private final TaskFactoryService taskFactoryService;
  private final CompanyPortalUserRepository companyPortalUserRepository;
  private final TaskOpportunityNotificationRepository taskOpportunityNotificationRepository;
  private final IPushNotificationService pushNotificationService;
  private final DeliverableTasksUtil deliverableTasksUtil;

  private final DeliverableTaskInstanceValidationStatusHistoryRepository deliverableTaskInstanceValidationStatusHistoryRepository;

  private final IDeliverableTaskMetricsService deliverableTasksMetricsService;


  @Override
  public void sendTaskInstances(DeliverableTaskDispatch taskDispatch) {
    for (Company company : taskDispatch.getCompaniesValidators()) {
      List<Company> sicarCompanies = getSicarCompanies(company);
      sicarCompanies.forEach(sicar -> createDeliverableTaskInstance(company, sicar, taskDispatch));
      createDeliverableTaskInstance(company, null, taskDispatch);
    }
  }

  public void createDeliverableTaskInstance(Company company, Company sicar,
      DeliverableTaskDispatch taskDispatch) {
    List<Template> templates = deliverableTasksMetricsService.applyTemplateFetchStrategy(company, taskDispatch);
    if (templates.isEmpty()) {
      return;
    }
    TaskInstanceFactoryWrapper taskInstanceWrapper = new TaskInstanceFactoryWrapper(taskDispatch,
        company, sicar, DeliverableTaskValidationTypeEnum.VALIDATION);
    TaskFactory<TaskInstanceFactoryWrapper> taskFactory = new TaskFactory<>(
        taskFactoryService);
    DeliverableTaskInstance taskInstance = (DeliverableTaskInstance) taskFactory
        .createTask(SpecificTaskTypeEnum.DELIVERABLE_TASK_INSTANCE, taskInstanceWrapper);
    deliverableTaskInstanceRepository.save(taskInstance);
    taskDispatch.getTaskInstanceList().add(taskInstance);

    List<DeliverablePeriodTaskInstance> deliverablePeriodTaskInstances = createSubTaskList(
        taskInstance,
        taskDispatch);
    taskInstance.getPeriodTaskInstanceList().addAll(deliverablePeriodTaskInstances);
    taskInstance.getUserValidators()
        .addAll(taskDispatch.getDeliverableTaskRequest().getIncludedUsers());
    new HashSet<>(taskInstance.getUserValidators()).forEach(aiUser ->
        this.pushNotificationService.pushToUserAfterTransactionCommit(
            aiUser.getId() + QuestAppTypeEnum.ERP.toString(), "newTask", "New Task Received"));

    pushNotificationForCompanyPortalUsers(company, sicar, "newTask", "New Task Received",
        "You have received a new metric task " + taskInstance.getTaskDispatch().getDeliverableTaskRequest().getName()
            + " that needs to be filled.", "New Metric Task");


  }

  public List<Company> getSicarCompanies(Company companyValidator) {
    List<Company> sicarCompanies = new ArrayList<>();
    if (companyValidator != null) {
      List<CompanyOpportunity> companyOpportunities = companyValidator.getCompanyOpportunities();
      companyOpportunities.forEach(companyOpportunity -> sicarCompanies.add(companyOpportunity.getSicarCompany()));
    }
    return sicarCompanies;
  }

  public List<DeliverablePeriodTaskInstance> createSubTaskList(
      DeliverableTaskInstance taskInstance,
      DeliverableTaskDispatch taskDispatch) {
    List<DeliverablePeriodTaskInstance> result = new ArrayList<>();
    List<Template> templates = deliverableTasksMetricsService.applyTemplateFetchStrategy(taskInstance.getCompanyValidator(),
        taskDispatch);
    for (Template template : templates) {
      for (DeliverablePeriodIdentifier identifier : taskDispatch.getPeriodList()) {
        DeliverablePeriodTaskInstance subTask = createSubTask(taskInstance, template, identifier);
        deliverablePeriodTaskInstanceRepository.save(subTask);
        result.add(subTask);
      }
    }
    return result;
  }


  public DeliverablePeriodTaskInstance createSubTask(DeliverableTaskInstance taskInstance,
      Template template,
      DeliverablePeriodIdentifier identifier) {
    DeliverablePeriodTaskInstance result = new DeliverablePeriodTaskInstance();
    TemplateData templateData = deliverableTasksMetricsService.initEmptyTemplateData(template);
    result.setTemplateData(templateData);
    result.setPeriodIdentifier(identifier);
    result.setTaskInstance(taskInstance);
    return result;
  }

  @Override
  public void rejectTask(DeliverableTaskInstanceRejectedDto deliverableTaskInstanceRejectedDto) {
    DeliverableTaskInstanceValidation task = deliverableTaskInstanceValidationRepository.findById(
        deliverableTaskInstanceRejectedDto.getId()).orElse(null);

    DeliverableTaskInstanceValidationStatusHistory deliverableTaskInstanceValidationStatusHistory = new DeliverableTaskInstanceValidationStatusHistory(
        null,
        task.getDeliverableTaskInstance(),
        null,
        deliverableTaskInstanceRejectedDto.getComment(),
        new Date()
    );

    deliverableTaskInstanceValidationStatusHistoryRepository.save(deliverableTaskInstanceValidationStatusHistory);

    if (deliverableTaskInstanceRejectedDto.getIsReSend()) {
      task.getDeliverableTaskInstance().setStatus(TaskStatusEnum.REVALIDATION);
      deliverableTaskInstanceValidationStatusHistory.setStatus(TaskStatusEnum.REVALIDATION);
      deliverableTaskInstanceValidationRepository.deleteAll(task.getDeliverableTaskInstance().getTaskInstanceValidations());
    } else {
      deliverableTaskInstanceValidationStatusHistory.setStatus(TaskStatusEnum.REJECTED);
      for (DeliverableTaskInstanceValidation deliverableTaskInstanceValidation : task.getDeliverableTaskInstance()
          .getTaskInstanceValidations()) {
        if (deliverableTaskInstanceValidation.getStatus().equals(TaskStatusEnum.NOT_ANSWERED)) {
          deliverableTaskInstanceValidation.setStatus(TaskStatusEnum.REJECTED);
        }
      }
    }
    pushNotificationForCompanyPortalUsers(task.getDeliverableTaskInstance().getCompanyValidator(),
        task.getDeliverableTaskInstance().getSicarCompany(), "rejectedTask", "The task is rejected",
        "The metric task " + task.getDeliverableTaskInstance().getTaskDispatch().getDeliverableTaskRequest().getName()
            + " has been rejected.", "Rejected Metric Task");

  }


  public void pushNotificationForCompanyPortalUsers(Company company, Company sicar, String eventType, String message, String description,
      String title) {
    List<CompanyPortalUser> companyPortalUsers;

    if (sicar != null) {
      companyPortalUsers = companyPortalUserRepository.findAllByCompanyId(sicar.getId());
    } else {
      companyPortalUsers = companyPortalUserRepository.findAllByCompanyId(company.getId());
    }

    List<TaskOpportunityNotification> taskOpportunityNotifications = createTaskNotifications(companyPortalUsers,
        NotificationStatusEnum.INFORMATION, description, title);

    companyPortalUsers.forEach(companyPortalUser -> this.pushNotificationService.pushToUserAfterTransactionCommit(
        companyPortalUser.getId() + QuestAppTypeEnum.COMPANY.toString(), eventType, message));

    taskOpportunityNotificationRepository.saveAll(taskOpportunityNotifications);
  }

  @Transactional
  @Override
  public void terminateTask(Long taskId, int overwriteConflicts)
      throws DeliverableConflictFoundException {
    DeliverableTaskInstanceValidation task = deliverableTaskInstanceValidationRepository.findById(
        taskId).orElse(null);
    if (!isValidationTaskCompleted(task)) {
      if (task.getIsIncludedUsersAfterSending()) {
        for (DeliverableTaskInstanceValidation taskInstanceValidation : task
            .getDeliverableTaskInstance()
            .getTaskInstanceValidations()) {
          if (taskInstanceValidation.getIsIncludedUsersAfterSending()
              && !taskInstanceValidation.getId().equals(task.getId())) {
            deliverableTaskInstanceValidationRepository.deleteById(taskInstanceValidation.getId());
          }
        }
      } else {
        for (DeliverableTaskInstanceValidation taskInstanceValidation : task
            .getDeliverableTaskInstance()
            .getTaskInstanceValidations()) {
          if (!taskInstanceValidation.getIsIncludedUsersAfterSending()
              && !taskInstanceValidation.getId().equals(task.getId())) {
            taskInstanceValidation
                .getCategoriesToValidate()
                .removeAll(task.getCategoriesToValidate());
          }
          if (taskInstanceValidation.getCategoriesToValidate().isEmpty()) {
            deliverableTaskInstanceValidationRepository.deleteById(taskInstanceValidation.getId());
          }
        }
      }
      task.setStatus(TaskStatusEnum.VALIDATED);
      return;
    } else {
      for (DeliverableTaskInstanceValidation taskInstanceValidation : task
          .getDeliverableTaskInstance()
          .getTaskInstanceValidations()) {
        if (!taskInstanceValidation.getId().equals(task.getId())
            && taskInstanceValidation.getStatus().equals(TaskStatusEnum.NOT_ANSWERED)) {
          deliverableTaskInstanceValidationRepository.deleteById(taskInstanceValidation.getId());
        }
      }
    }
    deliverableTasksMetricsService.saveTaskMetrics(overwriteConflicts, task);
    task.setStatus(TaskStatusEnum.VALIDATED);

    DeliverableTaskInstanceValidationStatusHistory deliverableTaskInstanceValidationStatusHistory = new DeliverableTaskInstanceValidationStatusHistory(
        null,
        task.getDeliverableTaskInstance(),
        TaskStatusEnum.VALIDATED,
        null,
        new Date()
    );
    deliverableTaskInstanceValidationStatusHistoryRepository.save(deliverableTaskInstanceValidationStatusHistory);

  }


  public boolean isValidationTaskCompleted(DeliverableTaskInstanceValidation deliverableTaskInstanceValidation) {
    if (deliverableTaskInstanceValidation.getIsIncludedUsersAfterSending()) {
      return isValidationTaskCompletedForIncludedUser(deliverableTaskInstanceValidation);
    } else {
      return isValidationTaskCompletedForResponsible(deliverableTaskInstanceValidation);
    }
  }

  public boolean isValidationTaskCompletedForIncludedUser(DeliverableTaskInstanceValidation deliverableTaskInstanceValidation) {
    for (DeliverableTaskInstanceValidation taskInstanceValidation : deliverableTaskInstanceValidation
        .getDeliverableTaskInstance()
        .getTaskInstanceValidations()) {
      if (!taskInstanceValidation.getIsIncludedUsersAfterSending()
          && taskInstanceValidation.getStatus().equals(TaskStatusEnum.NOT_ANSWERED)) {
        return false;
      }
    }
    return true;
  }

  public boolean isValidationTaskCompletedForResponsible(DeliverableTaskInstanceValidation deliverableTaskInstanceValidation) {
    for (DeliverableTaskInstanceValidation taskInstanceValidation : deliverableTaskInstanceValidation
        .getDeliverableTaskInstance()
        .getTaskInstanceValidations()) {
      if (taskInstanceValidation.getStatus().equals(TaskStatusEnum.NOT_ANSWERED)
          && taskInstanceValidation.getIsIncludedUsersAfterSending()) {
        return false;
      } else if (taskInstanceValidation.getStatus().equals(TaskStatusEnum.NOT_ANSWERED)
          && !taskInstanceValidation.getIsIncludedUsersAfterSending()
          && !deliverableTaskInstanceValidation.getId().equals(taskInstanceValidation.getId())
          && !containsSameElements(taskInstanceValidation.getCategoriesToValidate(),
          deliverableTaskInstanceValidation.getCategoriesToValidate())) {
        return false;
      }
    }
    return true;
  }

  public boolean containsSameElements(Collection<Parameter> collection1, Collection<Parameter> collection2) {
    if (collection1.size() != collection2.size()) {
      return false;
    }

    for (Parameter param : collection1) {
      if (!collection2.contains(param)) {
        return false;
      }
    }

    return true;
  }

  @Override
  public List<AIUser> extractTaskValidators(DeliverableTaskInstance taskInstance) {
    List<AIUser> result = new ArrayList<>();
    for (Deal deal : taskInstance.getCompanyValidator().getDeals()) {
      if (deal.getDynamicDealTeam() != null) {
        result.addAll(deliverableTasksUtil.extractValidatorsByUserProfile(deal.getDynamicDealTeam(),
            taskInstance.getTaskDispatch().getDeliverableTaskRequest().getAfterValidators()));
      }
    }
    if (!taskInstance.getTaskDispatch().getDeliverableTaskRequest().getIncludedUsersAfterSending()
        .isEmpty()) {
      result.addAll(taskInstance.getTaskDispatch().getDeliverableTaskRequest()
          .getIncludedUsersAfterSending());
    }
    if (taskInstance.getTaskDispatch().getDeliverableTaskRequest()
        .isValidationResponsiblesChecked()) {
      result.addAll(deliverableTasksMetricsService.getCompanyMetricResponsiblesByCompanyIdAndTemplates(
          taskInstance.getTaskDispatch().getTemplateList(),
          taskInstance.getCompanyValidator().getId()));
    }
    Set<AIUser> usersSet = new LinkedHashSet<>(result);
    result.clear();
    result.addAll(usersSet);
    return result;
  }

  public DeliverableTaskInstance validateTaskInstance(Long taskInstanceId)
      throws TaskValidatedException {
    DeliverableTaskInstance taskInstance = deliverableTaskInstanceRepository.findById(
        taskInstanceId).orElse(null);
    if (taskInstance.getStatus().equals(TaskStatusEnum.VALIDATED)) {
      throw new TaskValidatedException();
    }
    taskInstance.setStatus(TaskStatusEnum.VALIDATED);
    deliverableTaskInstanceRepository.save(taskInstance);
    return taskInstance;
  }

  @Transactional
  @Override
  public void submitTask(Long taskInstanceId) throws TaskValidatedException {
    DeliverableTaskInstance taskInstance = validateTaskInstance(taskInstanceId);
    List<DeliverableTaskInstanceValidation> taskInstanceValidations = createTaskInstanceValidation(
        taskInstance);

    DeliverableTaskInstanceValidationStatusHistory deliverableTaskInstanceValidationStatusHistory = new DeliverableTaskInstanceValidationStatusHistory(
        null,
        taskInstance,
        TaskStatusEnum.NOT_ANSWERED,
        null,
        new Date()
    );

    deliverableTaskInstanceValidationStatusHistoryRepository.save(deliverableTaskInstanceValidationStatusHistory);

    deliverableTaskInstanceValidationRepository.saveAll(taskInstanceValidations);
  }

  public List<DeliverableTaskInstanceValidation> createTaskInstanceValidation(
      DeliverableTaskInstance taskInstance) {
    List<DeliverableTaskInstanceValidation> validationTasks = new ArrayList<>();

    TaskFactory<TaskInstanceValidationFactoryWrapper> taskFactory = new TaskFactory<>(taskFactoryService);

    Map<AIUser, List<Parameter>> validators = extractValidatorsCategory(taskInstance);

    for (Map.Entry<AIUser, List<Parameter>> responsible : validators.entrySet()) {
      TaskInstanceValidationFactoryWrapper taskInstanceValidationFactoryWrapper = new TaskInstanceValidationFactoryWrapper(
          responsible.getKey(), responsible.getValue(), taskInstance);
      validationTasks.add(
          (DeliverableTaskInstanceValidation) taskFactory.createTask(SpecificTaskTypeEnum.DELIVERABLE_TASK_INSTANCE_VALIDATION,
              taskInstanceValidationFactoryWrapper));
    }
    return validationTasks;
  }


  public Map<AIUser, List<Parameter>> extractValidatorsCategory(DeliverableTaskInstance taskInstance) {
    Map<AIUser, List<Parameter>> validators = new HashMap<>();
    Map<AIUser, List<Parameter>> responsibleValidators = new HashMap<>();

    if (taskInstance.getTaskDispatch().getDeliverableTaskRequest().getIncludedUsersAfterSending()
        != null) {
      List<Parameter> categories = new ArrayList<>();
      taskInstance.getTaskDispatch().
          getTemplateList().forEach(template -> categories.add(template.getCategoryParam()));
      Set<Parameter> categoriesSet = new LinkedHashSet<>(categories);
      categories.clear();
      categories.addAll(categoriesSet);
      taskInstance.getTaskDispatch().getDeliverableTaskRequest().getIncludedUsersAfterSending()
          .forEach(aiUser -> validators.put(aiUser, categories));
    }
    if (taskInstance.getTaskDispatch().getDeliverableTaskRequest().isValidationResponsiblesChecked()) {
      List<Long> categoryIds = taskInstance.getTaskDispatch()
          .getTemplateList()
          .stream()
          .map(template -> template.getCategoryParam().getId())
          .collect(Collectors.toList());
      responsibleValidators = deliverableTasksMetricsService.createResponsibleToCategoryMapByCompanyIdAndCategoryIds(
          taskInstance.getCompanyValidator().getId(),
          categoryIds);

    }
    for (Map.Entry<AIUser, List<Parameter>> entry : responsibleValidators.entrySet()) {
      AIUser key = entry.getKey();
      List<Parameter> value = entry.getValue();
      if (!validators.containsKey(key)) {
        validators.put(key, value);
      }
    }

    return validators;
  }

  public List<TaskOpportunityNotification> createTaskNotifications(List<CompanyPortalUser> companyPortalUsers,
      NotificationStatusEnum status, String description, String title) {
    List<TaskOpportunityNotification> taskOpportunityNotifications = new ArrayList<>();
    companyPortalUsers.forEach(
        companyPortalUser -> taskOpportunityNotifications.add(
            new TaskOpportunityNotification(title, status, companyPortalUser, description, new Date()
            )
        )
    );
    return taskOpportunityNotifications;
  }


}
