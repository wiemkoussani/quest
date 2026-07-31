package com.africinvest.erp.service.impl.roleBasedAccessManagemet;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.RoleBasedAccessConfigurationMapper;
import com.africinvest.erp.converters.mappers.RoleMapper;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.parameter.EntityConfiguration;
import com.africinvest.erp.domain.rbac.DynamicRoleBasedAccessConfiguration;
import com.africinvest.erp.domain.rbac.FundDocumentAccessConfig;
import com.africinvest.erp.domain.rbac.FundDocumentCategoryAccess;
import com.africinvest.erp.domain.task.ManualTask;
import com.africinvest.erp.domain.task.MessageNotification;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.userManagement.Role;
import com.africinvest.erp.dto.configuration.DynamicRoleBasedAccessConfigurationDto;
import com.africinvest.erp.dto.fund.FundDocumentAccessConfigDto;
import com.africinvest.erp.dto.task.ManualTaskFactoryWrapper;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.QuestAppTypeEnum;
import com.africinvest.erp.enumerations.SpecificTaskTypeEnum;
import com.africinvest.erp.exception.TaskValidatedException;
import com.africinvest.erp.exception.UnrequiredDeleteValidationException;
import com.africinvest.erp.exception.UserNotFoundException;
import com.africinvest.erp.repository.commons.AfricinvestEntityRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.parameter.EntityConfigurationRepository;
import com.africinvest.erp.repository.rbac.FundDocumentAccessConfigRepository;
import com.africinvest.erp.repository.task.ManualTaskRepository;
import com.africinvest.erp.repository.task.MessageNotificationRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.service.Commons.IPushNotificationService;
import com.africinvest.erp.service.impl.Commons.TaskFactory;
import com.africinvest.erp.service.impl.Commons.TaskFactoryService;
import com.africinvest.erp.service.roleBasedAccessManagemet.IRoleBasedAccessManagementTasksService;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RoleBasedAccessManagementTasksServiceImpl implements IRoleBasedAccessManagementTasksService {


  private final AIUserRepository userRepository;
  private final RoleBasedAccessConfigurationMapper roleBasedAccessConfigurationMapper;
  private final DealRepository dealRepository;
  private final FundDocumentAccessConfigRepository fundDocumentAccessConfigRepository;
  private final AfricinvestEntityRepository africinvestEntityRepository;
  private final SessionBean sessionBean;
  private final EntityConfigurationRepository entityConfigurationRepository;
  private final ManualTaskRepository manualTaskRepository;
  private final IPushNotificationService pushNotificationService;
  private final MessageNotificationRepository messageNotificationRepository;
  private final TaskFactoryService taskFactoryService;
  private final RoleMapper roleMapper;
  private final RoleBasedAccessManagementUtilsService roleBasedAccessManagementUtilsService;
  private final RoleBasedDocumentAccessManagementConfigurationServiceImpl roleBasedDocumentAccessManagementConfigurationService;

  @Override
  @Transactional
  public void createConfigurationTask(Long entityId,
      DynamicRoleBasedAccessConfigurationDto configurationDto)
      throws UserNotFoundException, TaskValidatedException, UnrequiredDeleteValidationException {
    AfricinvestEntity entity = africinvestEntityRepository.findById(entityId).orElse(null);
    AIUser currentUser = sessionBean.getUser();
    EntityConfiguration rbacConfiguration = null;
    String entityString = "";
    String shortName = "";
    if (entity instanceof Fund fund) {
      rbacConfiguration = entityConfigurationRepository.findByRelatedEntityType(
          AfricinvestEntityEnumType.FUND);
      entityString = "Fund";
      shortName = fund.getShortName();
    }
    if (rbacConfiguration == null || !rbacConfiguration.getAccessRightValidationRequired()) {
      throw new UnrequiredDeleteValidationException();
    }
    if (currentUser == null || (rbacConfiguration.getAccessRightValidationRequired()
        && rbacConfiguration.getAccessRightReferredUsers().isEmpty())) {
      throw new UserNotFoundException();
    }
    if (rbacConfiguration.getAccessRightValidationRequired() && (
        rbacConfiguration.getAccessRightReferredUsers().contains(currentUser)
            || userRepository.countByIdAndSuperAdminTrue(currentUser.getId()) > 0)) {
      throw new TaskValidatedException();
    }
    manualTaskRepository.validateDuplicateAccessRightTasks(entity, SpecificTaskTypeEnum.RBAC);
    List<AIUser> assignees = new ArrayList<>(rbacConfiguration.getAccessRightReferredUsers());
    if (rbacConfiguration.getIncludeSuperAdminForRbacValidation()) {
      assignees.addAll(userRepository.findBySuperAdminTrueAndDisabledFalse());
    }
    ManualTaskFactoryWrapper wrapper = new ManualTaskFactoryWrapper(
        entityString + " : " + shortName, currentUser, assignees);
    TaskFactory<ManualTaskFactoryWrapper> taskFactory = new TaskFactory<>(
        taskFactoryService);
    ManualTask newConfigTask = (ManualTask) taskFactory.createTask(SpecificTaskTypeEnum.RBAC,
        wrapper);
    newConfigTask.setRelatedEntity(entity);
    DynamicRoleBasedAccessConfiguration dynamicConfiguration = roleBasedAccessConfigurationMapper.dynamicRoleBasedAccessConfigurationDtoToDynamicRoleBasedAccessConfiguration(
        configurationDto);
    dynamicConfiguration.setId(null);
    DynamicRoleBasedAccessConfiguration savedDynamicConfiguration = roleBasedAccessManagementUtilsService.generateRoleBasedConfigurationByOperation(
        dynamicConfiguration, configurationDto);
    newConfigTask.setRelatedAccessRightConfiguration(savedDynamicConfiguration);
    ManualTask savedTask = manualTaskRepository.save(newConfigTask);
    List<MessageNotification> msgNotifications = new ArrayList<>();
    for (AIUser receiver : savedTask.getAssignees()) {
      msgNotifications.add(new MessageNotification(receiver, savedTask));
      this.pushNotificationService.pushToUserAfterTransactionCommit(receiver.getId() + QuestAppTypeEnum.ERP.toString(), "newTask",
          "New Task Received");
    }
    messageNotificationRepository.saveAll(msgNotifications);
  }

  @Override
  @Transactional
  public void createDealConfigurationTask(Long dealId,
      DynamicRoleBasedAccessConfigurationDto configurationDto)
      throws UserNotFoundException, TaskValidatedException, UnrequiredDeleteValidationException {
    Deal deal = dealRepository.findById(dealId).orElse(null);
    AIUser currentUser = sessionBean.getUser();
    EntityConfiguration rbacConfiguration = entityConfigurationRepository.findByRelatedEntityType(
        AfricinvestEntityEnumType.DEAL);
    String entityString = "Deal";
    String shortName = deal.getDealShortName();
    if (rbacConfiguration == null || !rbacConfiguration.getAccessRightValidationRequired()) {
      throw new UnrequiredDeleteValidationException();
    }
    if (currentUser == null || (rbacConfiguration.getAccessRightValidationRequired()
        && rbacConfiguration.getAccessRightReferredUsers().isEmpty())) {
      throw new UserNotFoundException();
    }
    if (rbacConfiguration.getAccessRightValidationRequired() && (
        rbacConfiguration.getAccessRightReferredUsers().contains(currentUser)
            || userRepository.countByIdAndSuperAdminTrue(currentUser.getId()) > 0)) {
      throw new TaskValidatedException();
    }
    manualTaskRepository.validateDuplicateDealTasks(deal, SpecificTaskTypeEnum.RBAC);
    List<AIUser> assignees = new ArrayList<>(rbacConfiguration.getAccessRightReferredUsers());
    if (rbacConfiguration.getIncludeSuperAdminForRbacValidation()) {
      assignees.addAll(userRepository.findBySuperAdminTrueAndDisabledFalse());
    }
    ManualTaskFactoryWrapper wrapper = new ManualTaskFactoryWrapper(
        entityString + " : " + shortName, currentUser, assignees);
    TaskFactory<ManualTaskFactoryWrapper> taskFactory = new TaskFactory<>(
        taskFactoryService);
    ManualTask newConfigTask = (ManualTask) taskFactory.createTask(SpecificTaskTypeEnum.RBAC,
        wrapper);
    newConfigTask.setRelatedDeal(deal);
    DynamicRoleBasedAccessConfiguration dynamicConfiguration = roleBasedAccessConfigurationMapper.dynamicRoleBasedAccessConfigurationDtoToDynamicRoleBasedAccessConfiguration(
        configurationDto);
    dynamicConfiguration.setId(null);
    DynamicRoleBasedAccessConfiguration savedDynamicConfiguration = roleBasedAccessManagementUtilsService.generateRoleBasedConfigurationByOperation(
        dynamicConfiguration, configurationDto);
    newConfigTask.setRelatedAccessRightConfiguration(savedDynamicConfiguration);
    ManualTask savedTask = manualTaskRepository.save(newConfigTask);
    List<MessageNotification> msgNotifications = new ArrayList<>();
    for (AIUser receiver : savedTask.getAssignees()) {
      msgNotifications.add(new MessageNotification(receiver, savedTask));
      this.pushNotificationService.pushToUserAfterTransactionCommit(receiver.getId() + QuestAppTypeEnum.ERP.toString(), "newTask",
          "New Task Received");
    }
    messageNotificationRepository.saveAll(msgNotifications);
  }

  @Override
  @Transactional
  public void createDealDocumentConfigurationTask(Long dealId,
      FundDocumentAccessConfigDto fundDocumentAccessConfigDto)
      throws UserNotFoundException, TaskValidatedException, UnrequiredDeleteValidationException {
    Deal deal = dealRepository.findById(dealId).orElse(null);
    AIUser currentUser = sessionBean.getUser();
    EntityConfiguration deleteConfiguration = entityConfigurationRepository.findByRelatedEntityType(
        AfricinvestEntityEnumType.DEAL_DOCUMENTS);
    String entityString = "Deal";
    String shortName = deal.getDealShortName();
    if (deleteConfiguration == null || !deleteConfiguration.getAccessRightValidationRequired()) {
      throw new UnrequiredDeleteValidationException();
    }
    if (currentUser == null || (deleteConfiguration.getAccessRightValidationRequired()
        && deleteConfiguration.getAccessRightReferredUsers().isEmpty())) {
      throw new UserNotFoundException();
    }
    if (deleteConfiguration.getAccessRightValidationRequired()
        && deleteConfiguration.getAccessRightReferredUsers().contains(currentUser)) {
      throw new TaskValidatedException();
    }
    ManualTaskFactoryWrapper wrapper = new ManualTaskFactoryWrapper(
        "the document of the " + entityString + " : " + shortName, currentUser,
        deleteConfiguration.getAccessRightReferredUsers());
    TaskFactory<ManualTaskFactoryWrapper> taskFactory = new TaskFactory<>(
        taskFactoryService);
    ManualTask newConfigTask = (ManualTask) taskFactory.createTask(SpecificTaskTypeEnum.RBAC,
        wrapper);
    newConfigTask.setRelatedDeal(deal);

    FundDocumentAccessConfig fundDocumentAccessConfig = new FundDocumentAccessConfig();

    List<FundDocumentCategoryAccess> categories = new ArrayList<>();

    fundDocumentAccessConfigDto.getCategories().forEach(e -> {

      List<AIUser> users = new ArrayList<>();
      List<Role> authRoles = new ArrayList<>();
      List<AIUser> bl = new ArrayList<>();

      categories.add(roleBasedDocumentAccessManagementConfigurationService.saveFundDocumentCategoryAccess(e, authRoles, users, bl));

    });
    List<Role> roleList = new ArrayList<>();
    fundDocumentAccessConfigDto.getRelatedRoles().forEach(role ->
        roleList.add(roleMapper.roleDtoToRole(role)));
    List<Role> authRole = new ArrayList<>();
    fundDocumentAccessConfigDto.getAuthRoles().forEach(role ->
        authRole.add(roleMapper.roleDtoToRole(role)));
    List<AIUser> whiteList = new ArrayList<>();
    fundDocumentAccessConfigDto.getWhiteList().forEach(aiUser ->
        whiteList.add(userRepository.findById(aiUser.getId()).orElse(null)));
    List<AIUser> blackList = new ArrayList<>();
    fundDocumentAccessConfigDto.getWhiteList().forEach(aiUser ->
        blackList.add(userRepository.findById(aiUser.getId()).orElse(null)));
    fundDocumentAccessConfig.setBlackList(blackList);
    fundDocumentAccessConfig.setWhiteList(whiteList);
    fundDocumentAccessConfig.setAuthRoles(authRole);
    fundDocumentAccessConfig.setRelatedRoles(roleList);
    fundDocumentAccessConfig.setCategories(categories);
    FundDocumentAccessConfig res = fundDocumentAccessConfigRepository.save(
        fundDocumentAccessConfig);
    newConfigTask.setDocumentAccessConfig(res);
    ManualTask savedTask = manualTaskRepository.save(newConfigTask);
    List<MessageNotification> msgNotifications = new ArrayList<>();
    for (AIUser receiver : savedTask.getAssignees()) {
      msgNotifications.add(new MessageNotification(receiver, savedTask));
      this.pushNotificationService.pushToUserAfterTransactionCommit(receiver.getId() + QuestAppTypeEnum.ERP.toString(), "newTask",
          "New Task Received");
    }
    messageNotificationRepository.saveAll(msgNotifications);
  }
}
