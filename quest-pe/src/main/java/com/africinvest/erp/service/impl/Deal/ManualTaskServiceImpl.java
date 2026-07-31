package com.africinvest.erp.service.impl.Deal;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.parameter.EntityConfiguration;
import com.africinvest.erp.domain.task.ManualTask;
import com.africinvest.erp.domain.task.MessageNotification;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.task.ManualTaskFactoryWrapper;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.QuestAppTypeEnum;
import com.africinvest.erp.enumerations.SpecificTaskTypeEnum;
import com.africinvest.erp.enumerations.TaskStatusEnum;
import com.africinvest.erp.exception.TaskValidatedException;
import com.africinvest.erp.exception.UnrequiredDeleteValidationException;
import com.africinvest.erp.exception.UserNotFoundException;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.repository.parameter.EntityConfigurationRepository;
import com.africinvest.erp.repository.task.ManualTaskRepository;
import com.africinvest.erp.repository.task.MessageNotificationRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.service.Commons.IPushNotificationService;
import com.africinvest.erp.service.Deal.IManualTaskService;
import com.africinvest.erp.service.impl.Commons.TaskFactory;
import com.africinvest.erp.service.impl.Commons.TaskFactoryService;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ManualTaskServiceImpl implements IManualTaskService {


  public static final int DAYS_TO_ADD = 7;
  private final DealRepository dealRepository;
  private final AIUserRepository userRepository;
  private final SessionBean sessionBean;
  private final DocumentRepository documentRepository;
  private final EntityConfigurationRepository deleteConfigurationReferredUserRepository;
  private final ManualTaskRepository manualTaskRepository;
  private final IPushNotificationService pushNotificationService;
  private final MessageNotificationRepository messageNotificationRepository;
  private final TaskFactoryService taskFactoryService;


  @Override
  @Transactional
  public void createDeleteManualTask(Long dealId)
      throws UserNotFoundException, TaskValidatedException, UnrequiredDeleteValidationException {
    Deal deal = dealRepository.findById(dealId).orElse(null);
    AIUser currentUser = sessionBean.getUser();
    EntityConfiguration deleteConfiguration = deleteConfigurationReferredUserRepository
        .findByRelatedEntityType(AfricinvestEntityEnumType.DEAL);
    if (deleteConfiguration == null || !deleteConfiguration.getDeleteValidationRequired()) {
      throw new UnrequiredDeleteValidationException();
    }
    if (currentUser == null || (deleteConfiguration.getDeleteValidationRequired()
        && deleteConfiguration.getDeletionReferredUsers().isEmpty())) {
      throw new UserNotFoundException();
    }
    if (deleteConfiguration.getDeleteValidationRequired()
        && (deleteConfiguration.getDeletionReferredUsers().contains(currentUser)
        || userRepository.countByIdAndSuperAdminTrue(currentUser.getId()) > 0)) {
      throw new TaskValidatedException();
    }
    ManualTask deleteTask = manualTaskRepository.findByRelatedDealAndCreatedByAndStatusAndSpecificType(
        deal,
        currentUser, TaskStatusEnum.NOT_ANSWERED, SpecificTaskTypeEnum.DELETE);
    if (deleteTask != null) {
      Calendar cal = Calendar.getInstance();
      deleteTask.setCreationDate(cal.getTime());
      cal.add(Calendar.DATE, DAYS_TO_ADD);
      deleteTask.setDeadline(cal.getTime());
    } else {
      List<AIUser> assignees = new ArrayList<>(
          deleteConfiguration.getDeletionReferredUsers());
      if (deleteConfiguration.getIncludeSuperAdminForDeleteValidation()) {
        assignees.removeIf(AIUser::isSuperAdmin);
        assignees.addAll(userRepository.findBySuperAdminTrueAndDisabledFalse());
      }
      ManualTaskFactoryWrapper wrapper = new ManualTaskFactoryWrapper(deal, currentUser,
          assignees);
      TaskFactory<ManualTaskFactoryWrapper> taskFactory = new TaskFactory<>(
          taskFactoryService);
      deleteTask = (ManualTask) taskFactory.createTask(SpecificTaskTypeEnum.DELETE, wrapper);
      deleteTask.setRelatedDeal(deal);
    }
    ManualTask savedTask = manualTaskRepository.save(deleteTask);
    List<MessageNotification> msgNotifications = new ArrayList<>();
    for (AIUser receiver : savedTask.getAssignees()) {
      msgNotifications.add(new MessageNotification(receiver, savedTask));
      this.pushNotificationService.pushToUserAfterTransactionCommit(receiver.getId() + QuestAppTypeEnum.ERP.toString(),
          "newTask",
          "New Task Received");
    }
    messageNotificationRepository.saveAll(msgNotifications);
  }

  @Override
  @Transactional
  public void createDeleteDocumentManualTask(Long documentId)
      throws UserNotFoundException, TaskValidatedException, UnrequiredDeleteValidationException {
    Document document = documentRepository.findById(documentId).orElse(null);
    AIUser currentUser = sessionBean.getUser();
    EntityConfiguration deleteConfiguration = deleteConfigurationReferredUserRepository
        .findByRelatedEntityType(AfricinvestEntityEnumType.DEAL_DOCUMENTS);
    if (deleteConfiguration == null || !deleteConfiguration.getDeleteValidationRequired()) {
      throw new UnrequiredDeleteValidationException();
    }
    if (currentUser == null || (deleteConfiguration.getDeleteValidationRequired()
        && deleteConfiguration.getDeletionReferredUsers().isEmpty())) {
      throw new UserNotFoundException();
    }
    if (deleteConfiguration.getDeleteValidationRequired()
        && deleteConfiguration.getDeletionReferredUsers().contains(currentUser)) {
      throw new TaskValidatedException();
    }
    ManualTask deleteTask = manualTaskRepository.findByRelatedDocumentAndCreatedByAndStatusAndSpecificType(
        document,
        currentUser, TaskStatusEnum.NOT_ANSWERED, SpecificTaskTypeEnum.DELETE);
    if (deleteTask != null) {
      Calendar cal = Calendar.getInstance();
      deleteTask.setCreationDate(cal.getTime());
      cal.add(Calendar.DATE, DAYS_TO_ADD);
      deleteTask.setDeadline(cal.getTime());
    } else {
      List<AIUser> assignees = new ArrayList<>(
          deleteConfiguration.getDeletionReferredUsers());
      if (deleteConfiguration.getIncludeSuperAdminForDeleteValidation()) {
        assignees.removeIf(AIUser::isSuperAdmin);
        assignees.addAll(userRepository.findBySuperAdminTrueAndDisabledFalse());
      }
      ManualTaskFactoryWrapper wrapper = new ManualTaskFactoryWrapper(document, currentUser,
          assignees);
      TaskFactory<ManualTaskFactoryWrapper> taskFactory = new TaskFactory<>(
          taskFactoryService);
      deleteTask = (ManualTask) taskFactory.createTask(SpecificTaskTypeEnum.DELETE, wrapper);
      deleteTask.setRelatedDocument(document);
    }
    ManualTask savedTask = manualTaskRepository.save(deleteTask);
    List<MessageNotification> msgNotifications = new ArrayList<>();
    for (AIUser receiver : savedTask.getAssignees()) {
      msgNotifications.add(new MessageNotification(receiver, savedTask));
      this.pushNotificationService.pushToUserAfterTransactionCommit(receiver.getId() + QuestAppTypeEnum.ERP.toString(),
          "newTask",
          "New Task Received");
    }
    messageNotificationRepository.saveAll(msgNotifications);
  }
}
