package com.africinvest.erp.service.impl.roleBasedAccessManagemet;

import com.africinvest.erp.converters.mappers.AIUserMapper;
import com.africinvest.erp.converters.mappers.RoleBasedAccessConfigurationMapper;
import com.africinvest.erp.converters.mappers.RoleMapper;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.parameter.Office;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.rbac.DynamicRoleBasedAccessConfiguration;
import com.africinvest.erp.domain.rbac.RoleBasedAccessConfiguration;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.userManagement.Role;
import com.africinvest.erp.dto.configuration.DynamicRoleBasedAccessConfigurationDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.enumerations.OperationTypeEnum;
import com.africinvest.erp.enumerations.RoleTypeEnum;
import com.africinvest.erp.repository.rbac.DynamicRoleBasedAccessConfigurationRepository;
import com.africinvest.erp.repository.rbac.RoleBasedAccessConfigurationRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.repository.userManagement.RoleRepository;
import com.africinvest.erp.service.UserManagement.IUserManagementService;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@SuppressWarnings("unused")
@Service
@RequiredArgsConstructor
public class RoleBasedAccessManagementUtilsService {

  private final AIUserRepository userRepository;
  private final RoleBasedAccessConfigurationMapper roleBasedAccessConfigurationMapper;
  private final RoleBasedAccessConfigurationRepository roleBasedAccessConfigurationRepository;
  private final DynamicRoleBasedAccessConfigurationRepository dynamicRoleBasedAccessConfigurationRepository;
  private final RoleMapper roleMapper;
  private final AIUserMapper aiUserMapper;
  private final RoleRepository roleRepository;

  @Lazy
  @Autowired
  private IUserManagementService userManagementService;

  @Transactional
  public DynamicRoleBasedAccessConfiguration generateRoleBasedConfigurationByOperation(
      DynamicRoleBasedAccessConfiguration dynamicConfiguration,
      DynamicRoleBasedAccessConfigurationDto configurationDto) {
    List<RoleBasedAccessConfiguration> configs = new ArrayList<>();
    DynamicRoleBasedAccessConfiguration savedDynamicConfiguration = dynamicRoleBasedAccessConfigurationRepository.save(
        dynamicConfiguration);
    configurationDto.getConfigurationByOperation().forEach(config -> {
      Set<AIUser> distinctUsers = new HashSet<>();
      RoleBasedAccessConfiguration configuration = roleBasedAccessConfigurationMapper.authorizedUsersByOperationDtoToRoleBasedAccessConfiguration(
          config);
      if (config.getId() != null) {
        roleBasedAccessConfigurationRepository.deleteOperationConfigurationRoles(config.getId());
        roleBasedAccessConfigurationRepository.deleteOperationConfigurationWhiteListUsers(
            config.getId());
        roleBasedAccessConfigurationRepository.deleteOperationConfigurationBlackListUsers(
            config.getId());
      }
      config.getAuthorizedRoles().forEach(roleDto -> {
        List<AIUser> users = userManagementService.extractUsersByRole(roleDto);
        distinctUsers.addAll(users);
      });
      Optional<Set<AIUser>> distinctUserSet = Optional.of(distinctUsers);
      if (((dynamicConfiguration.getRelatedDeal() != null && !dynamicConfiguration.getRelatedDeal()
          .getConfidential()) || (dynamicConfiguration.getRelatedTo() != null && (
          (dynamicConfiguration.getRelatedTo() instanceof Company company
              && !company.isConfidential()) || (
              dynamicConfiguration.getRelatedTo() instanceof Investor investor
                  && !investor.isConfidential())))) && (
          config.getOperation().equals(OperationTypeEnum.VIEW) || config.getOperation()
              .equals(OperationTypeEnum.VIEW_CONTACTS))) {
        distinctUserSet = Optional.of(new HashSet<AIUser>(userRepository.findAllActive()));
      }
      List<Long> authorizedIds = distinctUserSet.get().stream().mapToLong(AIUser::getId).boxed()
          .collect(Collectors.toList());
      List<AIUserDto> blackListUsersDto = config.getBlackListUsers().stream()
          .filter(user -> authorizedIds.contains(user.getId())).collect(Collectors.toList());
      List<AIUserDto> whiteListUsersDto = config.getWhiteListUsers().stream()
          .filter(user -> !authorizedIds.contains(user.getId())).collect(Collectors.toList());
      configuration.setRoles(
          config.getAuthorizedRoles().stream().map(roleMapper::roleDtoToRole)
              .collect(Collectors.toList()));
      configuration.setBlackListUsers(
          blackListUsersDto.stream().map(aiUserMapper::aiUserDtoToAIUser)
              .collect(Collectors.toList()));
      configuration.setWhiteListUsers(
          whiteListUsersDto.stream().map(aiUserMapper::aiUserDtoToAIUser)
              .collect(Collectors.toList()));
      configuration.setRelatedConfiguration(savedDynamicConfiguration);
      configs.add(configuration);
    });
    roleBasedAccessConfigurationRepository.saveAll(configs);
    return savedDynamicConfiguration;
  }

  public List<AIUser> getUsersByDynamicRole(Role role) {
    List<AIUser> usersByRole = new ArrayList<>();
    if (role.getRoleType().equals(RoleTypeEnum.STATIC)) {
      usersByRole = userRepository.findAllActiveUsersByStaticRole(role.getId());
    } else {
      Role dynamicRole = roleRepository.findById(role.getId()).orElse(null);
      List<Long> officeIds = dynamicRole.getOffices().stream().mapToLong(Office::getId).boxed()
          .collect(Collectors.toList());
      List<Long> roleIds = dynamicRole.getRoles().stream().mapToLong(Role::getId).boxed()
          .collect(Collectors.toList());
      List<Long> fundIds = dynamicRole.getFunds().stream().mapToLong(AfricinvestEntity::getId).boxed()
          .collect(Collectors.toList());
      List<Long> dealIds = dynamicRole.getDeals().stream().mapToLong(Deal::getId).boxed()
          .collect(Collectors.toList());
      List<Long> positionIds = dynamicRole.getPositions().stream().mapToLong(Parameter::getId).boxed()
          .collect(Collectors.toList());
      if (!officeIds.isEmpty() || !fundIds.isEmpty() || !roleIds.isEmpty() || !dealIds.isEmpty()
          || !positionIds.isEmpty()) {
        usersByRole = (List<AIUser>) userRepository.findAuthorizedUsersByRoleCriteria(officeIds,
            fundIds, roleIds, dealIds, positionIds).getResults();
      }
    }
    return usersByRole;
  }

}
