package com.africinvest.erp.service.impl.accessRights;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.AccessRightsMapper;
import com.africinvest.erp.domain.accessRights.*;
import com.africinvest.erp.domain.accessRights.Module;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.formBuilder.CustomSection;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.fund.FundCashflow;
import com.africinvest.erp.domain.fund.FundRaising;
import com.africinvest.erp.domain.loan.Loan;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.accessRights.PrivilegeDto;
import com.africinvest.erp.enumerations.AccessRightsModuleEnum;
import com.africinvest.erp.enumerations.AccessRightsStaticSectionEnum;
import com.africinvest.erp.enumerations.CustomFormModulesEnum;
import com.africinvest.erp.enumerations.LoanCategoryEnum;
import com.africinvest.erp.repository.accessRights.AccessRightsSectionRepository;
import com.africinvest.erp.repository.accessRights.ModuleRepository;
import com.africinvest.erp.repository.accessRights.PrivilegeRepository;
import com.africinvest.erp.repository.committee.CommitteeMeetingRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.formBuilder.CustomSectionRepository;
import com.africinvest.erp.repository.fund.FundCashflowRepository;
import com.africinvest.erp.repository.fund.FundRaisingRepository;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.loan.LoanRepository;
import com.africinvest.erp.service.accessRights.*;
import com.africinvest.erp.service.impl.accessRights.PrivilegeStrategies.PrivilegeStrategy;
import com.africinvest.erp.service.impl.accessRights.PrivilegeStrategies.PrivilegeStrategyFactory;
import com.africinvest.utils.constants.PrivilegeLevelsConstants;
import java.util.*;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@AllArgsConstructor
@Service
public class AccessRightsDefaultServiceImpl implements IAccessRightsDefaultService {


  private final ModuleRepository moduleRepository;
  private final ITeamMapService teamMapService;
  private final SessionBean sessionBean;
  private final ISharingRuleService sharingRuleService;
  private final IPrivilegeService privilegeService;
  private final DealRepository dealRepository;
  private final FundRepository fundRepository;
  private final CommitteeMeetingRepository committeeMeetingRepository;
  private final LoanRepository loanRepository;
  private final FundCashflowRepository fundCashflowRepository;
  private final FundRaisingRepository fundRaisingRepository;
  private final IAccessRightsUtils accessRightsUtils;
  private final IAccessRightsSharingRuleService accessRightsSharingRuleService;
  private final AccessRightsMapper accessRightsMapper;
  private final AccessRightsSectionRepository accessRightsSectionRepository;
  private final CustomSectionRepository customSectionRepository;
  private final PrivilegeRepository privilegeRepository;


  @Override
  public Set<Long> getPermittedEntitiesOwnersIds(Long id, AccessRightsModuleEnum moduleName, Long level) {
    Set<Long> ownerIds = new HashSet<>();
    Module module = moduleRepository.findModuleByName(moduleName);
    if (module.getPublicPrivilege().getLevel() >= level) {
      return null;
    }

    if (module.getFundTeamPrivilege().getLevel() >= level || module.getDealTeamPrivilege().getLevel() >= level) {
      if (module.getFundTeamPrivilege().getLevel() >= level) {
        Set<Long> teamIds = teamMapService.getFundTeammatesById(id);
        ownerIds.addAll(teamIds);
      }
      if (module.getDealTeamPrivilege().getLevel() >= level) {
        Set<Long> teamIds = teamMapService.getDealTeammatesById(id);
        ownerIds.addAll(teamIds);
      }

    } else if (module.getOwnerPrivilege().getLevel() >= level) {
      ownerIds.add(id);
    }
    return ownerIds;
  }

  @Override
  public List<DefaultPermissionType> getPermissionType(AccessRightsModuleEnum moduleName, Long level) {
    Module module = moduleRepository.findModuleByName(moduleName);
    List<DefaultPermissionType> permissionTypes = new ArrayList<>();
    if (module.getPublicPrivilege().getLevel() >= level) {
      permissionTypes.add(DefaultPermissionType.PUBLIC);
    }

    if (module.getFundTeamPrivilege().getLevel() >= level) {
      permissionTypes.add(DefaultPermissionType.FUND_TEAM);
    }

    if (module.getDealTeamPrivilege().getLevel() >= level) {
      permissionTypes.add(DefaultPermissionType.DEAL_TEAM);
    }

    if (module.getOwnerPrivilege().getLevel() >= level) {
      permissionTypes.add(DefaultPermissionType.OWNER);
    }
    return permissionTypes;
  }


  @Override
  @Transactional(readOnly = true)
  public List<DefaultPermissionType> getDefaultPermissionTypeByStaticSectionForView(AccessRightsStaticSectionEnum section) {
    Module module = moduleRepository.findModuleByName(section.getAccessRightsModuleEnum());
    List<DefaultPermissionType> permissionTypes = new ArrayList<>();
    if (module.getPublicPrivilege().getViewSections().stream().map(AccessRightsSection::getSectionName).collect(Collectors.toSet())
        .contains(section.toString())) {
      permissionTypes.add(DefaultPermissionType.PUBLIC);
    }

    if (module.getFundTeamPrivilege().getViewSections().stream().map(AccessRightsSection::getSectionName).collect(Collectors.toSet())
        .contains(section.toString())) {
      permissionTypes.add(DefaultPermissionType.FUND_TEAM);
    }

    if (module.getDealTeamPrivilege().getViewSections().stream().map(AccessRightsSection::getSectionName).collect(Collectors.toSet())
        .contains(section.toString())) {
      permissionTypes.add(DefaultPermissionType.DEAL_TEAM);
    }

    if (module.getOwnerPrivilege().getViewSections().stream().map(AccessRightsSection::getSectionName).collect(Collectors.toSet())
        .contains(section.toString())) {
      permissionTypes.add(DefaultPermissionType.OWNER);
    }
    return permissionTypes;
  }

  @Override
  public List<DefaultPermissionType> getDefaultPermissionTypeByDynamicSectionForView(String moduleName, String sectionName) {
    Module module = moduleRepository.findByName(moduleName);
    List<DefaultPermissionType> permissionTypes = new ArrayList<>();
    if (module.getPublicPrivilege().getViewSections().stream().map(AccessRightsSection::getSectionName).collect(Collectors.toSet())
        .contains(sectionName)) {
      permissionTypes.add(DefaultPermissionType.PUBLIC);
    }

    if (module.getFundTeamPrivilege().getViewSections().stream().map(AccessRightsSection::getSectionName).collect(Collectors.toSet())
        .contains(sectionName)) {
      permissionTypes.add(DefaultPermissionType.FUND_TEAM);
    }

    if (module.getDealTeamPrivilege().getViewSections().stream().map(AccessRightsSection::getSectionName).collect(Collectors.toSet())
        .contains(sectionName)) {
      permissionTypes.add(DefaultPermissionType.DEAL_TEAM);
    }

    if (module.getOwnerPrivilege().getViewSections().stream().map(AccessRightsSection::getSectionName).collect(Collectors.toSet())
        .contains(sectionName)) {
      permissionTypes.add(DefaultPermissionType.OWNER);
    }
    return permissionTypes;
  }

  @Override
  public List<DefaultPermissionType> getDefaultPermissionTypeByStaticSectionForEdit(AccessRightsStaticSectionEnum section) {
    Module module = moduleRepository.findModuleByName(section.getAccessRightsModuleEnum());
    List<DefaultPermissionType> permissionTypes = new ArrayList<>();
    if (module.getPublicPrivilege().getEditSections().stream().map(AccessRightsSection::getSectionName).collect(Collectors.toSet())
        .contains(section.toString())) {
      permissionTypes.add(DefaultPermissionType.PUBLIC);
    }

    if (module.getFundTeamPrivilege().getEditSections().stream().map(AccessRightsSection::getSectionName).collect(Collectors.toSet())
        .contains(section.toString())) {
      permissionTypes.add(DefaultPermissionType.FUND_TEAM);
    }

    if (module.getDealTeamPrivilege().getEditSections().stream().map(AccessRightsSection::getSectionName).collect(Collectors.toSet())
        .contains(section.toString())) {
      permissionTypes.add(DefaultPermissionType.DEAL_TEAM);
    }

    if (module.getOwnerPrivilege().getEditSections().stream().map(AccessRightsSection::getSectionName).collect(Collectors.toSet())
        .contains(section.toString())) {
      permissionTypes.add(DefaultPermissionType.OWNER);
    }
    return permissionTypes;
  }

  @Override
  @Transactional(readOnly = true)
  public Set<Long> getPermittedEntitiesOwnersIdsByStaticSectionForView(Long id, AccessRightsStaticSectionEnum section) {
    Set<Long> ownerIds = new HashSet<>();
    Module module = moduleRepository.findModuleByName(section.getAccessRightsModuleEnum());
    if (module.getPublicPrivilege().getViewSections().stream().map(AccessRightsSection::getSectionName).collect(Collectors.toSet())
        .contains(section.toString())) {
      return null;
    }
    if (module.getFundTeamPrivilege().getViewSections().stream().map(AccessRightsSection::getSectionName).collect(Collectors.toSet())
        .contains(section.toString()) || module.getDealTeamPrivilege().getViewSections().stream().map(AccessRightsSection::getSectionName)
        .collect(Collectors.toSet()).contains(section.toString())) {
      if (module.getFundTeamPrivilege().getViewSections().stream().map(AccessRightsSection::getSectionName).collect(Collectors.toSet())
          .contains(section.toString())) {
        Set<Long> teamIds = teamMapService.getFundTeammatesById(id);
        ownerIds.addAll(teamIds);
      }
      if (module.getDealTeamPrivilege().getViewSections().stream().map(AccessRightsSection::getSectionName).collect(Collectors.toSet())
          .contains(section.toString())) {
        Set<Long> teamIds = teamMapService.getDealTeammatesById(id);
        ownerIds.addAll(teamIds);
      }
    } else if (module.getOwnerPrivilege().getViewSections().stream().map(AccessRightsSection::getSectionName).collect(Collectors.toSet())
        .contains(section.toString())) {
      ownerIds.add(id);
    }
    return ownerIds;
  }

  @Override
  public Set<Long> getPermittedEntitiesOwnersIdsByDynamicSectionForView(Long id, String moduleName, String sectionName) {
    Set<Long> ownerIds = new HashSet<>();
    Module module = moduleRepository.findByName(moduleName);
    if (module.getPublicPrivilege().getViewSections().stream().map(AccessRightsSection::getSectionName).collect(Collectors.toSet())
        .contains(sectionName)) {
      return null;
    }
    if (module.getFundTeamPrivilege().getViewSections().stream().map(AccessRightsSection::getSectionName).collect(Collectors.toSet())
        .contains(sectionName) || module.getDealTeamPrivilege().getViewSections().stream().map(AccessRightsSection::getSectionName)
        .collect(Collectors.toSet()).contains(sectionName)) {
      if (module.getFundTeamPrivilege().getViewSections().stream().map(AccessRightsSection::getSectionName).collect(Collectors.toSet())
          .contains(sectionName)) {
        Set<Long> teamIds = teamMapService.getFundTeammatesById(id);
        ownerIds.addAll(teamIds);
      }
      if (module.getDealTeamPrivilege().getViewSections().stream().map(AccessRightsSection::getSectionName).collect(Collectors.toSet())
          .contains(sectionName)) {
        Set<Long> teamIds = teamMapService.getDealTeammatesById(id);
        ownerIds.addAll(teamIds);
      }
    } else if (module.getOwnerPrivilege().getViewSections().stream().map(AccessRightsSection::getSectionName).collect(Collectors.toSet())
        .contains(sectionName)) {
      ownerIds.add(id);
    }
    return ownerIds;
  }

  @Override
  public Set<Long> getPermittedEntitiesOwnersIdsByStaticSectionForEdit(Long id, AccessRightsStaticSectionEnum section) {
    Set<Long> ownerIds = new HashSet<>();
    Module module = moduleRepository.findModuleByName(section.getAccessRightsModuleEnum());
    if (module.getPublicPrivilege().getEditSections().stream().map(AccessRightsSection::getSectionName).collect(Collectors.toSet())
        .contains(section.toString())) {
      return null;
    }
    if (module.getFundTeamPrivilege().getEditSections().stream().map(AccessRightsSection::getSectionName).collect(Collectors.toSet())
        .contains(section.toString()) || module.getDealTeamPrivilege().getEditSections().stream().map(AccessRightsSection::getSectionName)
        .collect(Collectors.toSet()).contains(section.toString())) {
      if (module.getFundTeamPrivilege().getEditSections().stream().map(AccessRightsSection::getSectionName).collect(Collectors.toSet())
          .contains(section.toString())) {
        Set<Long> teamIds = teamMapService.getFundTeammatesById(id);
        ownerIds.addAll(teamIds);
      }
      if (module.getDealTeamPrivilege().getEditSections().stream().map(AccessRightsSection::getSectionName).collect(Collectors.toSet())
          .contains(section.toString())) {
        Set<Long> teamIds = teamMapService.getDealTeammatesById(id);
        ownerIds.addAll(teamIds);
      }
    } else if (module.getOwnerPrivilege().getEditSections().stream().map(AccessRightsSection::getSectionName).collect(Collectors.toSet())
        .contains(section.toString())) {
      ownerIds.add(id);
    }
    return ownerIds;
  }

  public PrivilegeStrategy getPrivilegeStrategy(AccessRightsModuleEnum module) {
    PrivilegeStrategyFactory strategyFactory = new PrivilegeStrategyFactory(accessRightsUtils, dealRepository, committeeMeetingRepository,
        teamMapService, privilegeService, sessionBean, sharingRuleService);
    PrivilegeStrategy strategy = strategyFactory.getPrivilegeStrategy(module);
    return strategy;
  }

  @Override
  public PrivilegeDto getPrivilegeSet(String moduleName, Long entityId) {
    Privilege privilege = new Privilege();
    AccessRightsModuleEnum accessRightsModuleEnum = AccessRightsModuleEnum.valueOf(moduleName);
    PrivilegeStrategy strategy = getPrivilegeStrategy(accessRightsModuleEnum);
    Long userId = sessionBean.getUserId();
    Privilege defaultPrivilege = strategy.getPrivilege(entityId, userId, accessRightsModuleEnum);
    privilege.getViewSections().addAll(defaultPrivilege.getViewSections());
    privilege.getEditSections().addAll(defaultPrivilege.getEditSections());
    Privilege sharingRulePrivilege = accessRightsSharingRuleService.getEntityPrivilege(userId, accessRightsModuleEnum, entityId);
    if (sharingRulePrivilege.getViewSections() != null) {
      privilege.getViewSections().addAll(sharingRulePrivilege.getViewSections());
    }
    if (sharingRulePrivilege.getEditSections() != null) {
      privilege.getEditSections().addAll(sharingRulePrivilege.getEditSections());
    }
    privilege.setLevel(Math.max(defaultPrivilege.getLevel(), sharingRulePrivilege.getLevel()));
    return accessRightsMapper.privilegeToPrivilegeDto(privilege);

  }

  @Override
  public Map<Long, Long> getPrivilegeLevelMap(Set<OwnedEntity> ownedEntities, AccessRightsModuleEnum module) {
    PrivilegeStrategy strategy = getPrivilegeStrategy(module);
    return strategy.getPrivilegeLevelMap(ownedEntities, module);
  }

  @Override
  public Map<Long, Long> getPrivilegeLevelMapByStaticSection(Set<OwnedEntity> ownedEntities, AccessRightsStaticSectionEnum section) {
    PrivilegeStrategy strategy = getPrivilegeStrategy(section.getAccessRightsModuleEnum());
    return strategy.getPrivilegeLevelMapBySection(ownedEntities, section);
  }

  @Override
  public Map<Long, Long> getPrivilegeLevelMapBySection(Set<OwnedEntity> ownedEntities, String moduleName, String sectionName) {
    PrivilegeStrategy strategy = getPrivilegeStrategy(moduleName);
    return strategy.getPrivilegeLevelMapBySection(ownedEntities, moduleName, sectionName);
  }

  public PrivilegeStrategy getPrivilegeStrategy(String module) {
    PrivilegeStrategyFactory strategyFactory = new PrivilegeStrategyFactory(accessRightsUtils, dealRepository, committeeMeetingRepository,
        teamMapService, privilegeService, sessionBean, sharingRuleService);
    PrivilegeStrategy strategy = strategyFactory.getPrivilegeStrategy(module);
    return strategy;
  }

  @Override
  public Long getModuleRelatedDealPrivilegeLevel(Deal deal, long userId, AccessRightsStaticSectionEnum section) {
    Long privilegeLevel = PrivilegeLevelsConstants.NO_ACCESS;

    if (deal.getDealOwners() != null && !deal.getDealOwners().isEmpty()) {
      privilegeLevel = Math.max(privilegeLevel, sharingRuleService.getSharingRulePrivilege(deal.getId(),
          sharingRuleService.getEntityIdsUserCanAccessPerLevelBySection(userId, section)));
    }

    Set<Long> DealTeamIds = teamMapService.getDealTeamIds(deal.getId());
    privilegeLevel = Math.max(privilegeLevel, privilegeService.getPrivilegeLevelBySection(section,
        deal.getDealOwners().stream().map(AfricinvestEntity::getId).collect(Collectors.toList()), userId, DealTeamIds));

    return privilegeLevel;
  }

  private Long getModuleRelatedFundPrivilegeLevel(Fund fund, long userId, AccessRightsStaticSectionEnum section) {
    Long privilegeLevel = PrivilegeLevelsConstants.NO_ACCESS;

    if (fund.getFundOwners() != null) {
      privilegeLevel = Math.max(privilegeLevel, sharingRuleService.getSharingRulePrivilege(fund.getId(),
          sharingRuleService.getEntityIdsUserCanAccessPerLevelBySection(userId, section)));
    }

    Set<Long> fundTeamIds = teamMapService.getFundTeamIds(fund.getId());
    privilegeLevel = Math.max(privilegeLevel,
        privilegeService.getPrivilegeLevelBySection(section, fund.getFundOwners().stream().map(AIUser::getId).collect(Collectors.toList()),
            userId, fundTeamIds));

    return privilegeLevel;
  }

  @Override
  @Transactional(readOnly = true)
  public Map<Long, Long> getSecondLevelPrivilegeLevelMap(Set<OwnedEntityDealOrFundRelated> entities,
      AccessRightsStaticSectionEnum dealSection, AccessRightsStaticSectionEnum fundSection) {
    Map<Long, Long> result = new HashMap<>();
    long userId = sessionBean.getUserId();
    for (OwnedEntityDealOrFundRelated entity : entities) {
      Long privilegeLevel = PrivilegeLevelsConstants.NO_ACCESS;
      List<Deal> deals = entity.getDeals();
      List<Fund> funds = entity.getFunds();
      if (dealSection != null && deals != null) {
        for (Deal deal : deals) {
          privilegeLevel = Math.max(privilegeLevel, getModuleRelatedDealPrivilegeLevel(deal, userId, dealSection));
        }
      }
      if (fundSection != null && funds != null) {
        for (Fund fund : funds) {
          privilegeLevel = Math.max(privilegeLevel, getModuleRelatedFundPrivilegeLevel(fund, userId, fundSection));
        }
      }
      result.put(entity.getId(), privilegeLevel);
    }
    return result;
  }

  @Override
  public Map<Long, Long> getSecondLevelPrivilegeLevelMapLoan(List<Loan> entities, AccessRightsStaticSectionEnum dealSection,
      AccessRightsStaticSectionEnum fundSection) {
    Map<Long, Long> result = new HashMap<>();
    long userId = sessionBean.getUserId();
    for (Loan entity : entities) {
      Long privilegeLevel = PrivilegeLevelsConstants.NO_ACCESS;
      Set<Deal> deals = new HashSet<>();
      Set<Fund> funds = new HashSet<>();

      if (entity.getCategory().equals(LoanCategoryEnum.PORTFOLIO)) {
        Fund fund = fundRepository.getById(entity.getLender().getId());
        if (fund != null) {
          funds.add(fund);
        }
        Deal deal = dealRepository.findDealByFundIdAndCompanyId(entity.getLender().getId(), entity.getBeneficiary().getId());
        if (deal != null) {
          deals.add(deal);
        }
      } else {
        Fund fund = fundRepository.getById(entity.getBeneficiary().getId());
        if (fund != null) {
          funds.add(fund);
        }
      }
      if (dealSection != null && deals != null) {
        for (Deal deal : deals) {
          privilegeLevel = Math.max(privilegeLevel, getModuleRelatedDealPrivilegeLevel(deal, userId, dealSection));
        }
      }
      if (fundSection != null && funds != null) {
        for (Fund fund : funds) {
          privilegeLevel = Math.max(privilegeLevel, getModuleRelatedFundPrivilegeLevel(fund, userId, fundSection));
        }
      }
      result.put(entity.getId(), privilegeLevel);
    }
    return result;
  }

  @Override
  public Boolean canAccessFundSection(Long fundId, String sectionName, Long level) {
    Boolean hasPermission = false;
    AccessRightsStaticSectionEnum section = AccessRightsStaticSectionEnum.valueOf(sectionName.toUpperCase());
    if (section != null) {
      Fund fund = fundRepository.findById(fundId).orElse(null);
      if (fund != null) {
        Set<OwnedEntity> ownedEntitiy = new HashSet<>();
        ownedEntitiy.add(fund);
        Map<Long, Long> privilegeMap = getPrivilegeLevelMapByStaticSection(ownedEntitiy, section);
        hasPermission = level <= privilegeMap.getOrDefault(fundId, PrivilegeLevelsConstants.NO_ACCESS);
      }
    }

    return hasPermission;
  }

  @Override
  public Boolean canAccessLoan(Long loanId, Long level) {
    Loan loan = loanRepository.findById(loanId).orElse(null);
    if (loan == null) {
      return false;
    } else {
      Map<Long, Long> privilegeMap = getSecondLevelPrivilegeLevelMapLoan(Collections.singletonList(loan),
          AccessRightsStaticSectionEnum.PIPELINE_LOANS, AccessRightsStaticSectionEnum.FUND_PORTFOLIO_MANAGEMENT);
      return level <= privilegeMap.getOrDefault(loanId, PrivilegeLevelsConstants.NO_ACCESS);
    }
  }

  @Override
  public Boolean canAccessFundCashFlow(Long cashFlowId, Long level) {
    FundCashflow cashFlow = fundCashflowRepository.findById(cashFlowId).orElse(null);
    if (cashFlow == null) {
      return false;
    } else {
      Map<Long, Long> privilegeMap = getSecondLevelPrivilegeLevelMap(Collections.singleton(cashFlow),
          AccessRightsStaticSectionEnum.PIPELINE_INVESTMENT_CASHFLOW, AccessRightsStaticSectionEnum.FUND_PORTFOLIO_MANAGEMENT);
      return level <= privilegeMap.getOrDefault(cashFlowId, PrivilegeLevelsConstants.NO_ACCESS);
    }
  }

  @Override
  public Boolean canAccessFundRaising(Long fundRaisingId, Long level) {
    FundRaising fundRaising = fundRaisingRepository.findById(fundRaisingId).orElse(null);
    if (fundRaising == null) {
      return false;
    } else {
      Set<OwnedEntity> ownedEntitiesInvestor = new HashSet<>();
      Set<OwnedEntity> ownedEntitiesFund = new HashSet<>();
      ownedEntitiesInvestor.add(fundRaising.getInvestor());
      ownedEntitiesFund.add(fundRaising.getFundName());

      Map<Long, Long> invesotrPrivilegeMap = this.getPrivilegeLevelMapByStaticSection(ownedEntitiesInvestor,
          AccessRightsStaticSectionEnum.INVESTOR_FUND_RAISING);
      Map<Long, Long> fundPrivilegeMap = this.getPrivilegeLevelMapByStaticSection(ownedEntitiesFund,
          AccessRightsStaticSectionEnum.FUND_FUND_RAISING_AND_ACTIVITIES);

      Long privilegeLevel = Math.max(
          invesotrPrivilegeMap.getOrDefault(fundRaising.getInvestor().getId(), PrivilegeLevelsConstants.NO_ACCESS),
          fundPrivilegeMap.getOrDefault(fundRaising.getFundName().getId(), PrivilegeLevelsConstants.NO_ACCESS));
      return level <= privilegeLevel;
    }
  }

  @Override
  public Long getDealHistoryPrivilegeLevel(Long dealId) {
    Long permissionLevel = PrivilegeLevelsConstants.NO_ACCESS;
    Deal deal = dealRepository.findById(dealId).orElse(null);
    Set<OwnedEntity> ownedEntities = new HashSet<>();
    ownedEntities.add(deal);
    Map<Long, Long> privilegeHistoryMap = getPrivilegeLevelMapByStaticSection(ownedEntities,

        AccessRightsStaticSectionEnum.PIPELINE_HISTORY);
    if (deal != null) {
      permissionLevel = privilegeHistoryMap.getOrDefault(deal.getId(), PrivilegeLevelsConstants.NO_ACCESS);
    }

    return permissionLevel;
  }

  @Override
  @Transactional
  public void addCustomSectionAndUpdateCustomSectionOrder(CustomSection customSection) {
    if (customSection != null && customSection.getCustomFormModule().getModuleName().getAccessRightsModuleEnum() != null) {
      CustomFormModulesEnum customFormModulesEnum = customSection.getCustomFormModule().getModuleName();

      AccessRightsSection subModule = new AccessRightsSection(customFormModulesEnum.getAccessRightsModuleEnum(),
          customSection.getSectionName(), true, customSection.getSectionOrder());

      accessRightsSectionRepository.save(subModule);
      updateCustomSectionOrder(customSection);
    }
  }

  @Transactional
  @Override
  public void updateAccessRightsSectionAndUpdateCustomSectionOrder(CustomSection newCustomSection, String oldSectionName) {
    String sectionName = null;
    if (Boolean.FALSE.equals(newCustomSection.getIsDynamicSection())
        && newCustomSection.getCustomFormModule().getModuleName().getAccessRightsModuleEnum() != null) {
      AccessRightsStaticSectionEnum.getStaticAccessRightsSectionNameByVisibilityKeyAndModule(oldSectionName,
          newCustomSection.getCustomFormModule().getModuleName().getAccessRightsModuleEnum());
    } else {
      sectionName = oldSectionName;
    }

    if (sectionName != null) {
      AccessRightsSection section = accessRightsSectionRepository.findByModuleAndSectionName(
          newCustomSection.getCustomFormModule().getModuleName()
              .getAccessRightsModuleEnum(), sectionName).orElse(null);
      if (section == null) {
        throw new IllegalArgumentException("Access right section " + sectionName + " not found");
      }
      if (Boolean.TRUE.equals(newCustomSection.getIsDynamicSection())) {
        section.setSectionName(newCustomSection.getSectionName());
      }
      accessRightsSectionRepository.save(section);
      updateCustomSectionOrder(newCustomSection);
    }


  }


  @Override
  public void updateCustomSectionOrder(CustomSection newCustomSection) {
    if (newCustomSection.getCustomFormModule() == null || newCustomSection.getCustomFormModule().getModuleName() == null) {
      throw new IllegalArgumentException("CustomSection or its CustomFormModule cannot be null");

    }
    AccessRightsModuleEnum accessRightsModuleEnum = newCustomSection.getCustomFormModule().getModuleName().getAccessRightsModuleEnum();
    if (accessRightsModuleEnum != null) {
      List<CustomSection> customSections = customSectionRepository.findByCustomFormModule(
          newCustomSection.getCustomFormModule());

      Set<AccessRightsSection> sections = accessRightsSectionRepository.findByModule(
          accessRightsModuleEnum);

      sections.forEach(accessRightsSection -> customSections.stream()
          .filter(section -> Boolean.TRUE.equals(section.getIsDynamicSection()) ?
              section.getSectionName().equals(accessRightsSection.getSectionName())
              : isMatchedSubModuleNameAndVisibilityKeyByAccessRightsModule(accessRightsSection.getSectionName(), section.getSectionName(),
                  accessRightsModuleEnum))
          .findFirst()
          .ifPresent(customSection -> accessRightsSection.setRankOrder(customSection.getSectionOrder())));
      accessRightsSectionRepository.saveAll(sections);
    }

  }

  public boolean isMatchedSubModuleNameAndVisibilityKeyByAccessRightsModule(String subModuleName, String visibilityKey,
      AccessRightsModuleEnum accessRightsModuleEnum) {
    String section = AccessRightsStaticSectionEnum.getStaticAccessRightsSectionNameByVisibilityKeyAndModule(visibilityKey,
        accessRightsModuleEnum);

    return subModuleName != null && subModuleName.equals(section);
  }

  @Override
  @Transactional
  public void removeCustomSection(CustomSection customSection) {
    if (customSection == null || customSection.getCustomFormModule() == null || customSection.getCustomFormModule().getModuleName() == null
        || customSection.getCustomFormModule().getModuleName().getAccessRightsModuleEnum() == null || customSection.getSectionName() == null
        || customSection.getSectionName().isBlank()) {

      throw new IllegalArgumentException("Invalid CustomSection: One or more required fields are null or empty.");
    }

    AccessRightsModuleEnum moduleName = customSection.getCustomFormModule().getModuleName().getAccessRightsModuleEnum();
    String sectionName = customSection.getSectionName();

    Optional<AccessRightsSection> section = accessRightsSectionRepository.findByModuleAndSectionName(moduleName, sectionName);

    if (section.isPresent()) {
      AccessRightsSection entity = section.get();

      List<Privilege> privileges = privilegeRepository.findByViewSectionsContainingOrEditSectionsContaining(entity, entity);
      for (Privilege privilege : privileges) {
        privilege.getViewSections().remove(entity);
        privilege.getEditSections().remove(entity);
        privilegeRepository.save(privilege);
      }

      accessRightsSectionRepository.delete(entity);
    }
  }

}
