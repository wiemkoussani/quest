package com.africinvest.erp.service.impl.Deliverables;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.TaskMapper;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.followUp.FollowUp;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.parameter.EdmCategory;
import com.africinvest.erp.domain.parameter.Office;
import com.africinvest.erp.domain.rbac.DynamicRoleBasedAccessConfiguration;
import com.africinvest.erp.domain.rbac.FundDocumentAccessConfig;
import com.africinvest.erp.domain.task.ManualTask;
import com.africinvest.erp.domain.task.MessageNotification;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.userManagement.Role;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.task.ManualTaskDto;
import com.africinvest.erp.enumerations.QuestAppTypeEnum;
import com.africinvest.erp.enumerations.SpecificTaskTypeEnum;
import com.africinvest.erp.enumerations.TaskStatusEnum;
import com.africinvest.erp.exception.*;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.repository.followUp.FollowUpRepository;
import com.africinvest.erp.repository.rbac.DynamicRoleBasedAccessConfigurationRepository;
import com.africinvest.erp.repository.rbac.FundDocumentAccessConfigRepository;
import com.africinvest.erp.repository.specification.ManualTaskSpecification;
import com.africinvest.erp.repository.task.ManualTaskRepository;
import com.africinvest.erp.repository.task.MessageNotificationRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.repository.userManagement.RoleRepository;
import com.africinvest.erp.service.Commons.IPushNotificationService;
import com.africinvest.erp.service.Deal.IDealService;
import com.africinvest.erp.service.Deliverables.IDeliverableManualTaskService;
import com.africinvest.erp.service.Fund.IFundService;
import com.africinvest.erp.service.edm.IEdmService;
import com.africinvest.erp.service.impl.Commons.TaskFactory;
import com.africinvest.erp.service.impl.Commons.TaskFactoryService;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DeliverableManualTaskServiceImpl implements IDeliverableManualTaskService {

  private final ManualTaskRepository manualTaskRepository;
  private final DocumentRepository documentRepository;
  private final TaskMapper taskMapper;
  private final SessionBean sessionBean;
  private final IPushNotificationService pushNotificationService;
  private final MessageNotificationRepository messageNotificationRepository;
  private final IDealService dealService;
  private final IEdmService edmService;
  private final DynamicRoleBasedAccessConfigurationRepository dynamicRoleBasedAccessConfigurationRepository;
  private final FundDocumentAccessConfigRepository fundDocumentAccessConfigRepository;
  private final TaskFactoryService taskFactoryService;
  private final RoleRepository roleRepository;
  private final AIUserRepository userRepository;
  private final IFundService fundService;
  private final FollowUpRepository followUpRepository;

  @Override
  @Transactional
  public ManualTaskDto saveManualTask(ManualTaskDto task) {
    ManualTask taskDom = null;
    ManualTask retrivedTask = null;
    TaskFactory<ManualTaskDto> taskFactory = new TaskFactory<>(taskFactoryService);
    if (task.getId() != null && task.getId() != 0) {
      retrivedTask = manualTaskRepository.findById(task.getId()).orElse(null);
      taskDom = (ManualTask) taskFactory.createTask(SpecificTaskTypeEnum.MANUAL, task);
      taskDom.setCreationDate(retrivedTask.getCreationDate());
    } else {
      taskDom = (ManualTask) taskFactory.createTask(SpecificTaskTypeEnum.MANUAL, task);
    }
    Long followUpId = task.getFollowUp().getId();
    if (followUpId != null && followUpId != 0) {
      FollowUp followUp = followUpRepository.findById(followUpId).orElse(null);
      followUp.setAuditField(!Boolean.TRUE.equals(followUp.getAuditField()));
      followUpRepository.save(followUp);
    }
    ManualTask savedTask = manualTaskRepository.save(taskDom);
    List<MessageNotification> msgNotifications = new ArrayList<>();
    for (AIUser receiver : savedTask.getAssignees()) {
      msgNotifications.add(new MessageNotification(receiver, savedTask));
      this.pushNotificationService.pushToUserAfterTransactionCommit(receiver.getId() + QuestAppTypeEnum.ERP.toString(), "newTask",
          "New Task Received");
    }
    messageNotificationRepository.saveAll(msgNotifications);
    return taskMapper.manualTaskToManualTaskDto(savedTask);
  }


  @Override
  @Transactional
  public ResultListWrapper<ManualTaskDto> getManualTasksPage(PageRequest pageRequest,
      SpecificationConfig specificationConfig, Long followUpId) {
    specificationConfig.setSearchFields(
        Arrays.asList("description", "subject", "deadline", "assignees.firstName",
            "assignees.lastName"));
    Specification<ManualTask> specification = Specification.where(
        new EntitySpecification<ManualTask>(
            new ManualTaskSpecification(sessionBean.getUser(), followUpId), specificationConfig));
    List<ManualTask> tasks = manualTaskRepository.findAll(specification, pageRequest).getContent();
    List<ManualTaskDto> tasksDto = new ArrayList<>();
    for (ManualTask task : tasks) {
      tasksDto.add(taskMapper.manualTaskToManualTaskDto(task));
    }
    Long count = manualTaskRepository.count(specification);
    return new ResultListWrapper<>(count, tasksDto);
  }

  @Override
  @Transactional
  public List<ManualTaskDto> getInboxManualTasks() {
    List<ManualTask> tasks = manualTaskRepository.findByAssigneesContainsAndStatus(
        sessionBean.getUser(),
        TaskStatusEnum.NOT_ANSWERED);
    List<ManualTaskDto> tasksDto = new ArrayList<>();
    for (ManualTask task : tasks) {
      tasksDto.add(taskMapper.manualTaskToManualTaskDto(task));
    }
    return tasksDto;
  }

  @Override
  @Transactional
  public void validateManualTask(Long id)
      throws UserNotFoundException, ValidationRequestNotFoundException,
      OperationNotAuthorizedException, DocumentNotFoundException, TaskValidatedException {

    AIUser user = sessionBean.getUser();
    if (user == null) {
      throw new UserNotFoundException();
    }
    ManualTask task = manualTaskRepository.findById(id).orElse(null);
    if (task == null) {
      throw new ValidationRequestNotFoundException();
    }
    if (!task.getAssignees().contains(user)) {
      throw new OperationNotAuthorizedException();
    }
    if (!task.getStatus().equals(TaskStatusEnum.NOT_ANSWERED)) {
      throw new TaskValidatedException();
    }

    if (task.getSpecificType().equals(SpecificTaskTypeEnum.DELETE)) {
      if (task.getRelatedDeal() != null) {
        manualTaskRepository.validateDuplicateDealDeleteTasks(task.getRelatedDeal(),
            SpecificTaskTypeEnum.DELETE);
        dealService.deleteDeal(task.getRelatedDeal().getId());
        task.setRelatedDeal(null);
      } else if (task.getRelatedDocument() != null) {
        manualTaskRepository.validateDuplicateDealDocumentDeleteTasks(task.getRelatedDocument(),
            SpecificTaskTypeEnum.DELETE);
        edmService.removeDocument(task.getRelatedDocument().getId());
        task.setRelatedDocument(null);
      } else {
        manualTaskRepository.validateDuplicateDeleteTasks(task.getRelatedEntity(),
            SpecificTaskTypeEnum.DELETE);
        handleDeleteTaskOperation(task);
        task.setRelatedEntity(null);
      }
    }
    if (task.getSpecificType().equals(SpecificTaskTypeEnum.RBAC)) {
      if (task.getDocumentAccessConfig() == null) {
        DynamicRoleBasedAccessConfiguration config = task.getRelatedAccessRightConfiguration();
        if (task.getRelatedEntity() != null) {
          dynamicRoleBasedAccessConfigurationRepository.deleteByEntityId(
              task.getRelatedEntity().getId());
          AfricinvestEntity entity = task.getRelatedEntity();
          config.setRelatedTo(entity);
          task.setRelatedEntity(null);
        } else {
          dynamicRoleBasedAccessConfigurationRepository.deleteByDealId(
              task.getRelatedDeal().getId());
          Deal deal = task.getRelatedDeal();
          config.setRelatedDeal(deal);
          task.setRelatedDeal(null);
        }
        task.setRelatedAccessRightConfiguration(null);
        dynamicRoleBasedAccessConfigurationRepository.save(config);
      } else {
        List<FundDocumentAccessConfig> fundDocumentAccessConfigList = fundDocumentAccessConfigRepository
            .findByDealId(task.getRelatedDeal().getId());
        FundDocumentAccessConfig documentAccessConfig = fundDocumentAccessConfigList.size() != 0
            ? fundDocumentAccessConfigList.get(0)
            : null;
        Long documentAccessConfigId = task.getDocumentAccessConfig().getId();
        documentAccessConfig.setDeal(null);
        fundDocumentAccessConfigRepository.save(documentAccessConfig);
        FundDocumentAccessConfig fundDocumentAccessConfig = fundDocumentAccessConfigRepository
            .findById(documentAccessConfigId).orElse(null);
        fundDocumentAccessConfig.setDeal(task.getRelatedDeal());
        fundDocumentAccessConfig = fundDocumentAccessConfigRepository.save(
            fundDocumentAccessConfig);
        updateDealDocumentConfig(task.getRelatedDeal(), fundDocumentAccessConfig);
      }
    }
    task.setStatus(TaskStatusEnum.VALIDATED);
    task = manualTaskRepository.save(task);
    messageNotificationRepository.markTaskSeenByTask(task);
  }

  @Override
  @Transactional
  public void archiveManualTask(Long id, Boolean changeToCurrentTasks)
      throws UserNotFoundException, OperationNotAuthorizedException, ValidationRequestNotFoundException {

    AIUser user = sessionBean.getUser();
    if (user == null) {
      throw new UserNotFoundException();
    }
    ManualTask task = manualTaskRepository.findById(id).orElse(null);
    if (task == null) {
      throw new ValidationRequestNotFoundException();
    }
    if (!task.getAssignees().contains(user)) {
      throw new OperationNotAuthorizedException();
    }
    task.setArchived(changeToCurrentTasks);
    manualTaskRepository.save(task);
  }

  @Override
  @Transactional
  public void rejectManualTask(Long id)
      throws UserNotFoundException, ValidationRequestNotFoundException, OperationNotAuthorizedException {

    AIUser user = sessionBean.getUser();
    if (user == null) {
      throw new UserNotFoundException();
    }

    ManualTask task = manualTaskRepository.findById(id).orElse(null);
    if (task == null) {
      throw new ValidationRequestNotFoundException();
    }

    if (!task.getAssignees().contains(user)) {
      throw new OperationNotAuthorizedException();
    }

    task.setStatus(TaskStatusEnum.REJECTED);
    task = manualTaskRepository.save(task);
    messageNotificationRepository.markTaskSeenByTask(task);
  }

  private void updateDealDocumentConfig(Deal deal,
      FundDocumentAccessConfig fundDocumentAccessConfig) {
    List<Document> documents = documentRepository.findByCompany(deal.getCompany());
    List<Long> categoryIds = new ArrayList<>();
    fundDocumentAccessConfig.getCategories().forEach(e -> {
      categoryIds.add(e.getId());
      List<AIUser> users = new ArrayList<>();
      List<Role> authRoles = new ArrayList<>();
      if (e.getRoles() != null) {
        e.getRoles().forEach(r -> {
          authRoles.add(r);
          getUsersByDynamicRole(r).forEach(user -> {
            if (e.getBlackListUsers() != null && !e.getBlackListUsers().contains(user)) {
              users.add(user);
            }
          });
        });
      }
      List<AIUser> wl = new ArrayList<>();
      if (e.getWhiteListUsers() != null) {
        e.getWhiteListUsers().forEach(u -> {
          AIUser user = userRepository.findById(u.getId()).orElse(null);
          wl.add(user);
          users.add(user);
        });
      }
      List<AIUser> bl = new ArrayList<>();
      if (e.getBlackListUsers() != null) {
        e.getBlackListUsers().forEach(r -> bl.add(userRepository.findById(r.getId()).orElse(null)));
      }
      documents.forEach(document -> {
        if (document.getCategories() != null && !document.getCategories().isEmpty() && document.getCategories().stream()
            .anyMatch(edmCategory -> edmCategory.getId().equals(e.getId()))) {
          document.setAuthorizedUsers(users);
          document.setAuthorizedRoles(authRoles);
          documentRepository.save(document);
        }
      });
    });
    List<Role> roleList = new ArrayList<>();
    fundDocumentAccessConfig.getRelatedRoles().forEach(roleList::add);
    List<Role> authRole = new ArrayList<>();
    fundDocumentAccessConfig.getAuthRoles().forEach(authRole::add);
    List<AIUser> whiteList = new ArrayList<>();
    fundDocumentAccessConfig.getWhiteList().forEach(aiUser -> whiteList.add(userRepository.findById(aiUser.getId()).orElse(null)));
    List<AIUser> blackList = new ArrayList<>();
    fundDocumentAccessConfig.getWhiteList().forEach(aiUser -> blackList.add(userRepository.findById(aiUser.getId()).orElse(null)));
    documents.forEach(document -> {
      boolean containsCategory = documents.stream()
          .flatMap(doc -> doc.getCategories().stream())
          .map(EdmCategory::getId)
          .anyMatch(categoryIds::contains);
      if (document.getCategories() != null && !document.getCategories().isEmpty() && !containsCategory) {
        document.setAuthorizedRoles(authRole);
        authRole.forEach(role -> {
          List<AIUser> usersByRole = new ArrayList<>();
          List<AIUser> users = new ArrayList<>();
          usersByRole.addAll(getUsersByDynamicRole(role));
          usersByRole.forEach(user -> {
            if (!blackList.contains(user)) {
              users.add(user);
            }
          });
          users.addAll(whiteList);
          document.setAuthorizedUsers(users);
        });
        documentRepository.save(document);
      }
      if (document.getCategories() == null || document.getCategories().isEmpty()) {
        document.getAuthorizedUsers()
            .addAll(new ArrayList<>(fundDocumentAccessConfig.getWhiteList()));
        document.setAuthorizedRoles(new ArrayList<>(fundDocumentAccessConfig.getAuthRoles()));
        document.setBlackListedUsers(new ArrayList<>(fundDocumentAccessConfig.getBlackList()));
      }
    });
  }

  private List<AIUser> getUsersByDynamicRole(Role role) {
    List<AIUser> usersByRole;
    Role dynamicRole = roleRepository.findById(role.getId()).orElse(null);
    List<Long> officeIds = dynamicRole.getOffices().stream().mapToLong(Office::getId).boxed()
        .collect(Collectors.toList());
    List<Long> roleIds = dynamicRole.getRoles().stream().mapToLong(Role::getId).boxed()
        .collect(Collectors.toList());
    List<Long> fundIds = dynamicRole.getFunds().stream().mapToLong(AfricinvestEntity::getId).boxed()
        .collect(Collectors.toList());
    List<Long> dealIds = dynamicRole.getDeals().stream().mapToLong(Deal::getId).boxed()
        .collect(Collectors.toList());
    List<Long> positionsIds = dynamicRole.getPositions().stream().mapToLong(r -> r.getId()).boxed()
        .collect(Collectors.toList());
    usersByRole = (List<AIUser>) userRepository
        .findAuthorizedUsersByRoleCriteria(officeIds, fundIds, roleIds, dealIds, positionsIds)
        .getResults();
    return usersByRole;
  }

  @Transactional
  public void handleDeleteTaskOperation(ManualTask task) {
    if (task.getRelatedEntity() instanceof Fund) {
      fundService.deleteFund(task.getRelatedEntity().getId());
    }
  }
}
