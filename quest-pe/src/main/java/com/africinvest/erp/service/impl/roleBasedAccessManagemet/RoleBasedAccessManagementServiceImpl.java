package com.africinvest.erp.service.impl.roleBasedAccessManagemet;


import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.AIUserMapper;
import com.africinvest.erp.converters.mappers.RoleMapper;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.rbac.DynamicRoleBasedAccessConfiguration;
import com.africinvest.erp.domain.rbac.FundDocumentAccessConfig;
import com.africinvest.erp.domain.rbac.FundDocumentCategoryAccess;
import com.africinvest.erp.domain.rbac.RoleBasedAccessConfiguration;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.userManagement.Role;
import com.africinvest.erp.dto.configuration.AccessConfigurationUserVariationDto;
import com.africinvest.erp.dto.configuration.AccessManagementParametersDto;
import com.africinvest.erp.dto.configuration.AuthorizedUsersByOperationDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.dto.userManagement.RoleDto;
import com.africinvest.erp.enumerations.OperationTypeEnum;
import com.africinvest.erp.enumerations.RoleTypeEnum;
import com.africinvest.erp.repository.commons.AfricinvestEntityRepository;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.investor.InvestorRepository;
import com.africinvest.erp.repository.rbac.DynamicRoleBasedAccessConfigurationRepository;
import com.africinvest.erp.repository.rbac.FundDocumentAccessConfigRepository;
import com.africinvest.erp.repository.rbac.FundDocumentCategoryAccessRepository;
import com.africinvest.erp.repository.rbac.RoleBasedAccessConfigurationRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.repository.userManagement.RoleRepository;
import com.africinvest.erp.service.UserManagement.IUserManagementService;
import com.africinvest.erp.service.roleBasedAccessManagemet.IRoleBasedAccessManagementService;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RoleBasedAccessManagementServiceImpl implements IRoleBasedAccessManagementService {

  public static final long DEFAULT_ROLE_ID = 35L;
  private final AIUserRepository userRepository;
  private final FundRepository fundRepository;
  private final RoleBasedAccessConfigurationRepository roleBasedAccessConfigurationRepository;
  private final DealRepository dealRepository;
  private final FundDocumentAccessConfigRepository fundDocumentAccessConfigRepository;
  private final AfricinvestEntityRepository africinvestEntityRepository;
  private final FundDocumentCategoryAccessRepository fundDocumentCategoryAccessRepository;
  private final RoleRepository roleRepository;
  private final DynamicRoleBasedAccessConfigurationRepository dynamicRoleBasedAccessConfigurationRepository;
  private final SessionBean sessionBean;
  private final CompanyRepository companyRepository;
  private final InvestorRepository investorRepository;
  private final RoleMapper roleMapper;
  private final AIUserMapper aiUserMapper;
  @Lazy
  @Autowired
  private IUserManagementService userManagementService;

  @Override
  public AuthorizedUsersByOperationDto extractAuthorizedUsersByOperation(
      AuthorizedUsersByOperationDto dto, Long... dynamicConfigurationId) {
    AuthorizedUsersByOperationDto authorizedUsersDto = new AuthorizedUsersByOperationDto();
    HashMap<RoleDto, List<AIUser>> usersByRole = new HashMap<>();
    Set<AIUser> distinctUsers = new HashSet<>();
    dto.getAuthorizedRoles().forEach(roleDto -> {
      List<AIUser> users = userManagementService.extractUsersByRole(roleDto);
      usersByRole.put(roleDto, users);
    });
    usersByRole.entrySet().forEach(entry ->
        distinctUsers.addAll(entry.getValue()));
    Optional<Set<AIUser>> distinctUserSet = Optional.of(distinctUsers);
    if (dynamicConfigurationId.length > 0 && dynamicConfigurationId[0] != null && (
        dto.getOperation().equals(OperationTypeEnum.VIEW) || dto.getOperation()
            .equals(OperationTypeEnum.VIEW_CONTACTS))) {
      DynamicRoleBasedAccessConfiguration dynamicConfiguration = dynamicRoleBasedAccessConfigurationRepository.findById(
          dynamicConfigurationId[0]).orElse(null);
      if ((dynamicConfiguration.getRelatedDeal() != null && !dynamicConfiguration.getRelatedDeal()
          .getConfidential()) || (dynamicConfiguration.getRelatedTo() != null && (
          (dynamicConfiguration.getRelatedTo() instanceof Company company
              && !company.isConfidential()) || (
              dynamicConfiguration.getRelatedTo() instanceof Investor investor
                  && !investor.isConfidential())))) {
        List<AIUser> allActiveUsers = userRepository.findAllActive();
        authorizedUsersDto.setBlackListUsersChoiceList(
            allActiveUsers.stream().filter(user -> !user.isSuperAdmin())
                .map(aiUserMapper::aiUsertoAIUserDto).collect(Collectors.toList()));
        distinctUserSet = Optional.of(new HashSet<AIUser>(allActiveUsers));
      } else {
        authorizedUsersDto.setBlackListUsersChoiceList(
            distinctUsers.stream().filter(user -> !user.isSuperAdmin())
                .map(aiUserMapper::aiUsertoAIUserDto).collect(Collectors.toList()));
      }

    } else {
      authorizedUsersDto.setBlackListUsersChoiceList(
          distinctUsers.stream().filter(user -> !user.isSuperAdmin())
              .map(aiUserMapper::aiUsertoAIUserDto).collect(Collectors.toList()));
    }
    List<Long> authorizedIds = distinctUserSet.get().stream().mapToLong(AIUser::getId).boxed()
        .collect(Collectors.toList());
    authorizedUsersDto.setBlackListUsers(
        dto.getBlackListUsers().stream().filter(user -> authorizedIds.contains(user.getId()))
            .collect(Collectors.toList()));
    authorizedUsersDto.setWhiteListUsers(
        dto.getWhiteListUsers().stream().filter(user -> !authorizedIds.contains(user.getId()))
            .collect(Collectors.toList()));
    List<Long> blackListedIds = dto.getBlackListUsers().stream().mapToLong(AIUserDto::getId).boxed()
        .collect(Collectors.toList());
    authorizedUsersDto.setAuthorizedUsers(
        distinctUserSet.get().stream().filter(user -> !blackListedIds.contains(user.getId()))
            .map(aiUserMapper::aiUsertoAIUserDto).collect(Collectors.toList()));
    authorizedUsersDto.getAuthorizedUsers().addAll(authorizedUsersDto.getWhiteListUsers());
    return authorizedUsersDto;
  }

  @Override
  public AccessManagementParametersDto getParameters() {
    AccessManagementParametersDto params = new AccessManagementParametersDto();
    List<AIUser> allActiveUsers = userRepository.findAllActive();
    params.setUsers(allActiveUsers.stream().map(aiUserMapper::aiUsertoAIUserDto)
        .collect(Collectors.toList()));
    return params;
  }


  @Override
  @Transactional
  public void generateDynamicFundTeamOnCreation(Fund fund) {
    DynamicRoleBasedAccessConfiguration dynamicConfiguration = new DynamicRoleBasedAccessConfiguration();
    List<Role> dynamicRoles = new ArrayList<>();
    dynamicConfiguration.setRelatedTo(fund);
    Role fundTeamRole = new Role();
    fundTeamRole.setRole("FT_" + fund.getShortName());
    fundTeamRole.setCreationDate(new Date());
    fundTeamRole.setFunds(new ArrayList<>(Arrays.asList(fund)));
    fundTeamRole.setRoleType(RoleTypeEnum.DYNAMIC);
    fundTeamRole = roleRepository.save(fundTeamRole);
    dynamicRoles.add(fundTeamRole);
    dynamicConfiguration.setRoles(dynamicRoles);
    dynamicConfiguration.setGeneratedRole(fundTeamRole);
    dynamicConfiguration = dynamicRoleBasedAccessConfigurationRepository.save(dynamicConfiguration);
    RoleBasedAccessConfiguration viewConfiguration = new RoleBasedAccessConfiguration();
    viewConfiguration.setRoles(new ArrayList<>(Arrays.asList(fundTeamRole)));
    viewConfiguration.setOperation(OperationTypeEnum.VIEW);
    viewConfiguration.setRelatedConfiguration(dynamicConfiguration);
    roleBasedAccessConfigurationRepository.save(viewConfiguration);
    RoleBasedAccessConfiguration updateConfiguration = new RoleBasedAccessConfiguration();
    updateConfiguration.setRoles(new ArrayList<>(Arrays.asList(fundTeamRole)));
    updateConfiguration.setOperation(OperationTypeEnum.UPDATE);
    updateConfiguration.setRelatedConfiguration(dynamicConfiguration);
    roleBasedAccessConfigurationRepository.save(updateConfiguration);
    saveFundDocumentRBACConfig(fund, fundTeamRole);
  }

  @Override
  @Transactional
  public void generateDynamicDealTeamOnCreation(Deal deal) {
    DynamicRoleBasedAccessConfiguration dynamicConfiguration = new DynamicRoleBasedAccessConfiguration();
    List<Role> dynamicRoles = new ArrayList<>();
    dynamicConfiguration.setRelatedDeal(deal);
    Role dealTeamRole = new Role();
    dealTeamRole.setRole("DT_" + deal.getDealShortName());
    dealTeamRole.setCreationDate(new Date());
    dealTeamRole.setDeals(new ArrayList<>(Arrays.asList(deal)));
    dealTeamRole.setRoleType(RoleTypeEnum.DYNAMIC);
    dealTeamRole = roleRepository.save(dealTeamRole);
    dynamicRoles.add(dealTeamRole);
    dynamicConfiguration.setRoles(dynamicRoles);
    dynamicConfiguration.setGeneratedRole(dealTeamRole);
    dynamicConfiguration = dynamicRoleBasedAccessConfigurationRepository.save(dynamicConfiguration);
    RoleBasedAccessConfiguration viewConfiguration = new RoleBasedAccessConfiguration();
    viewConfiguration.setRoles(new ArrayList<>(Arrays.asList(dealTeamRole)));
    viewConfiguration.setOperation(OperationTypeEnum.VIEW);
    viewConfiguration.setRelatedConfiguration(dynamicConfiguration);
    roleBasedAccessConfigurationRepository.save(viewConfiguration);
    RoleBasedAccessConfiguration updateConfiguration = new RoleBasedAccessConfiguration();
    updateConfiguration.setRoles(new ArrayList<>(Arrays.asList(dealTeamRole)));
    updateConfiguration.setOperation(OperationTypeEnum.UPDATE);
    updateConfiguration.setRelatedConfiguration(dynamicConfiguration);
    roleBasedAccessConfigurationRepository.save(updateConfiguration);
    saveDealDocumentRBACConfig(deal, dealTeamRole);
  }


  private void saveDealDocumentRBACConfig(Deal deal, Role role) {
    FundDocumentAccessConfig fundDocumentAccessConfig = new FundDocumentAccessConfig();
    fundDocumentAccessConfig.setDeal(deal);
    List<Role> roles = new ArrayList<>();
    roles.add(role);
    fundDocumentAccessConfig.setAuthRoles(roles);
    fundDocumentAccessConfig.setRelatedRoles(new ArrayList<>());
    if (!deal.getConfidential()) {
      fundDocumentAccessConfig.setWhiteList(userRepository.findAllActive());
    }
    fundDocumentAccessConfigRepository.save(fundDocumentAccessConfig);
  }

  private void saveFundDocumentRBACConfig(Fund fund, Role role) {
    FundDocumentAccessConfig fundDocumentAccessConfig = new FundDocumentAccessConfig();
    fundDocumentAccessConfig.setFund(fund);
    List<Role> roles = new ArrayList<>();
    roles.add(role);
    fundDocumentAccessConfig.setAuthRoles(roles);
    fundDocumentAccessConfig.setRelatedRoles(new ArrayList<>());
    fundDocumentAccessConfigRepository.save(
        fundDocumentAccessConfig);
  }

  @Override
  @Transactional
  public AccessConfigurationUserVariationDto extractUserVariationBetweenConfiguration(
      List<AuthorizedUsersByOperationDto> configurations) {
    AccessConfigurationUserVariationDto dto = new AccessConfigurationUserVariationDto();
    AuthorizedUsersByOperationDto currentConfiguration = configurations.get(0);
    AuthorizedUsersByOperationDto newConfiguration = configurations.get(configurations.size() - 1);
    currentConfiguration = extractAuthorizedUsersByOperation(currentConfiguration);
    newConfiguration = extractAuthorizedUsersByOperation(newConfiguration);
    List<AIUserDto> currentConfigAuthorizedUsers = currentConfiguration.getAuthorizedUsers();
    List<AIUserDto> newConfigAuthorizedUsers = newConfiguration.getAuthorizedUsers();
    List<AIUserDto> addedUsers = newConfigAuthorizedUsers.stream()
        .filter(user -> !currentConfigAuthorizedUsers.contains(user)).collect(Collectors.toList());
    List<AIUserDto> deletedUsers = currentConfigAuthorizedUsers.stream()
        .filter(user -> !newConfigAuthorizedUsers.contains(user)).collect(Collectors.toList());
    dto.setAddedUsers(addedUsers);
    dto.setDeletedUsers(deletedUsers);
    return dto;
  }


  @Override
  public List<RoleDto> getAllDynamicRoles() {
    List<Role> dynamicRoles = roleRepository.findAllActiveDynamicRoles();
    return dynamicRoles.stream().map(roleMapper::roleToRoleDto)
        .collect(Collectors.toList());
  }

  @Override
  public RoleDto getRelatedDynamicRole(Long id) {
    Deal deal = dealRepository.findById(id).orElse(null);
    Role role = roleRepository.findDynamicRoleByName("DT_" + deal.getDealShortName());
    ;
    return role != null ? roleMapper.roleToRoleDto(role) : null;
  }

  @Override
  @Transactional
  public boolean hasEntityAccessByOperation(Long entityId, OperationTypeEnum operationType) {
    AIUser currentUser = sessionBean.getUser();
    boolean hasUpdateAccess = false;
    if (currentUser == null) {
      return false;
    }
    if (currentUser.isSuperAdmin()) {
      return true;
    }
    AfricinvestEntity entity = africinvestEntityRepository.findById(entityId).orElse(null);
    if (entity instanceof Fund fund && fund.getFundOwners() != null
        && fund.getFundOwners().contains(currentUser)) {
      return true;
    }
    if (entity instanceof Investor investor && investor.getInvestorOwners() != null
        && investor.getInvestorOwners().contains(currentUser)) {
      return true;
    }
    if (entity instanceof Company company && company.getCompanyOwners() != null
        && company.getCompanyOwners().contains(currentUser)) {
      return true;
    }
    if (entity.getDynamicRoleBasedAccessConfiguration() != null) {
      RoleBasedAccessConfiguration updateConfig = entity.getDynamicRoleBasedAccessConfiguration()
          .getRoleBasedAccessConfiguration().stream()
          .filter(config -> config.getOperation().equals(operationType)).findFirst().orElse(null);
      if (updateConfig != null) {
        hasUpdateAccess = !updateConfig.getBlackListUsers().contains(currentUser) && (
            updateConfig.getWhiteListUsers().contains(currentUser)
                || this.currentUserMemberOfAuthorizedUsersByRoles(updateConfig.getRoles(),
                currentUser));
      }
    }
    return hasUpdateAccess;
  }

  private boolean currentUserMemberOfAuthorizedUsersByRoles(List<Role> roles, AIUser currentUser) {
    List<AIUser> authorizedUsers = new ArrayList<>();
    roles.stream().forEach(role -> {
      authorizedUsers.addAll(
          userManagementService.extractUsersByRole(roleMapper.roleToRoleDto(role)));
    });
    return authorizedUsers.contains(currentUser);
  }

  @Override
  @Transactional
  public boolean hasDealAccessByOperation(Long dealId, OperationTypeEnum operationType) {
    AIUser currentUser = sessionBean.getUser();
    boolean hasUpdateAccess = false;
    if (currentUser == null) {
      return false;
    }
    if (currentUser.isSuperAdmin()) {
      return true;
    }
    Deal deal = dealRepository.findById(dealId).orElse(null);
    if (deal.getDealOwners() != null && deal.getDealOwners().contains(currentUser)) {
      return true;
    }
    if (deal.getDynamicRoleBasedAccessConfiguration() != null) {
      RoleBasedAccessConfiguration updateConfig = deal.getDynamicRoleBasedAccessConfiguration()
          .getRoleBasedAccessConfiguration().stream()
          .filter(config -> config.getOperation().equals(operationType)).findFirst().orElse(null);
      if (updateConfig != null) {
        hasUpdateAccess = !updateConfig.getBlackListUsers().contains(currentUser) && (
            updateConfig.getWhiteListUsers().contains(currentUser)
                || this.currentUserMemberOfAuthorizedUsersByRoles(updateConfig.getRoles(),
                currentUser));
      }
    }
    return hasUpdateAccess;
  }

  @Override
  @Transactional
  public void migrateConfigurations() {
    List<DynamicRoleBasedAccessConfiguration> configs = (List<DynamicRoleBasedAccessConfiguration>) dynamicRoleBasedAccessConfigurationRepository.findAll();
    configs.stream().filter(c -> c.getRelatedDeal() != null || c.getRelatedTo() != null)
        .forEach(config -> {
          if (config.getRelatedTo() != null) {
            Fund fund = fundRepository.findById(config.getRelatedTo().getId()).orElse(null);
            if (fund != null) {
              Role role = roleRepository.findDynamicRoleByName("FT_" + fund.getShortName());
              config.setGeneratedRole(role);
            }
          }
          if (config.getRelatedDeal() != null) {
            Deal deal = dealRepository.findById(config.getRelatedDeal().getId()).orElse(null);
            if (deal != null) {
              Role role = roleRepository.findDynamicRoleByName("DT_" + deal.getDealShortName());
              config.setGeneratedRole(role);
            }
          }
        });
    dynamicRoleBasedAccessConfigurationRepository.saveAll(configs);
  }

  @Override
  @Transactional
  public void migrateDocumentConfigurations() {
    //fund configs
    List<Fund> funds = fundRepository.findAll();
    funds.forEach(fund -> {
      List<FundDocumentAccessConfig> fundDocumentAccessConfigList = fundDocumentAccessConfigRepository.findByFundId(
          fund.getId());
      FundDocumentAccessConfig fundDocumentAccessConfig =
          !fundDocumentAccessConfigList.isEmpty() ? fundDocumentAccessConfigList.get(0) : null;
      if (fundDocumentAccessConfig != null) {
        fundDocumentAccessConfig.setRelatedRoles(new ArrayList<>());
        Role role = roleRepository.findById(DEFAULT_ROLE_ID).get();
        List<Role> authRoles = fundDocumentAccessConfig.getAuthRoles();
        authRoles.remove(role);
        fundDocumentAccessConfig.setAuthRoles(authRoles);

        if (fundDocumentAccessConfig.getCategories() != null
            && !fundDocumentAccessConfig.getCategories().isEmpty()) {
          List<FundDocumentCategoryAccess> fundDocumentCategoryAccesses = new ArrayList<>();
          fundDocumentAccessConfig.getCategories().forEach(cat -> {
            List<Role> authRoles1 = cat.getRoles();
            authRoles1.remove(role);
            cat.setRoles(authRoles1);
            fundDocumentCategoryAccesses.add(cat);
          });
          fundDocumentCategoryAccessRepository.saveAll(fundDocumentCategoryAccesses);
        }
        fundDocumentAccessConfigRepository.save(fundDocumentAccessConfig);
      }
    });
    //deal configs
    List<Deal> deals = dealRepository.findAllDeals();
    deals.forEach(deal -> {
      List<FundDocumentAccessConfig> fundDocumentAccessConfigList = fundDocumentAccessConfigRepository.findByDealId(
          deal.getId());
      FundDocumentAccessConfig fundDocumentAccessConfig =
          !fundDocumentAccessConfigList.isEmpty() ? fundDocumentAccessConfigList.get(0) : null;
      if (fundDocumentAccessConfig != null) {
        if (!deal.getConfidential()) {
          fundDocumentAccessConfig.setWhiteList(userRepository.findAllActive());
        }

        fundDocumentAccessConfig.setRelatedRoles(new ArrayList<>());
        Role role = roleRepository.findById(DEFAULT_ROLE_ID).get();
        List<Role> authRoles = fundDocumentAccessConfig.getAuthRoles();
        authRoles.remove(role);
        fundDocumentAccessConfig.setAuthRoles(authRoles);

        if (fundDocumentAccessConfig.getCategories() != null
            && !fundDocumentAccessConfig.getCategories().isEmpty()) {
          List<FundDocumentCategoryAccess> fundDocumentCategoryAccesses = new ArrayList<>();
          fundDocumentAccessConfig.getCategories().forEach(cat -> {
            List<Role> authRoles1 = cat.getRoles();
            authRoles1.remove(role);
            cat.setRoles(authRoles1);
            fundDocumentCategoryAccesses.add(cat);
          });
          fundDocumentCategoryAccessRepository.saveAll(fundDocumentCategoryAccesses);
        }

        fundDocumentAccessConfigRepository.save(fundDocumentAccessConfig);
      }
    });
  }


  @Override
  @Transactional
  public void updateGeneratedRole(
      DynamicRoleBasedAccessConfiguration dynamicRoleBasedAccessConfiguration, String name) {
    if (dynamicRoleBasedAccessConfiguration != null) {
      Role generatedRole = dynamicRoleBasedAccessConfiguration.getGeneratedRole();
      if (generatedRole != null) {
        generatedRole.setRole(name);
        roleRepository.save(generatedRole);
      }
    }
  }

  @Override
  @Transactional
  public void generateAfricinvestEntityDynamicRoleBasedConfiguration(AfricinvestEntity entity) {
    DynamicRoleBasedAccessConfiguration dynamicConfiguration = new DynamicRoleBasedAccessConfiguration();
    dynamicConfiguration.setRelatedTo(entity);
    dynamicConfiguration = dynamicRoleBasedAccessConfigurationRepository.save(dynamicConfiguration);
    RoleBasedAccessConfiguration viewConfiguration = new RoleBasedAccessConfiguration();
    viewConfiguration.setOperation(OperationTypeEnum.VIEW);
    viewConfiguration.setRelatedConfiguration(dynamicConfiguration);
    roleBasedAccessConfigurationRepository.save(viewConfiguration);
    RoleBasedAccessConfiguration updateConfiguration = new RoleBasedAccessConfiguration();
    updateConfiguration.setOperation(OperationTypeEnum.UPDATE);
    updateConfiguration.setRelatedConfiguration(dynamicConfiguration);
    roleBasedAccessConfigurationRepository.save(updateConfiguration);
    if (entity.getEntitySubType() != null && entity.getEntitySubType().equals("Investor")) {
      RoleBasedAccessConfiguration contactViewConfiguration = new RoleBasedAccessConfiguration();
      contactViewConfiguration.setOperation(OperationTypeEnum.VIEW_CONTACTS);
      contactViewConfiguration.setRelatedConfiguration(dynamicConfiguration);
      roleBasedAccessConfigurationRepository.save(contactViewConfiguration);
    }
  }

  @Override
  @Transactional
  public void addDynamicRoleToOldInvestorsAndCompanies() {
    List<Company> companies = findCompaniesWithoutDynamicRole();
    companies.forEach(this::generateAfricinvestEntityDynamicRoleBasedConfiguration);
    List<Investor> investors = findAllInvestorsWithoutDynamicRole();
    investors.forEach(this::generateAfricinvestEntityDynamicRoleBasedConfiguration);
  }

  private List<Company> findCompaniesWithoutDynamicRole() {
    return companyRepository.findAllByDynamicRoleBasedAccessConfigurationIsNull();
  }

  private List<Investor> findAllInvestorsWithoutDynamicRole() {
    return investorRepository.findAllByDynamicRoleBasedAccessConfigurationIsNull();
  }


}
