package com.africinvest.erp.service.impl.accessRights;

import com.africinvest.erp.domain.accessRights.AccessRightsSection;
import com.africinvest.erp.domain.accessRights.Privilege;
import com.africinvest.erp.domain.accessRights.SharingRule;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.complianceRule.ComplianceRule;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.enumerations.AccessRightsModuleEnum;
import com.africinvest.erp.enumerations.AccessRightsStaticSectionEnum;
import com.africinvest.erp.repository.accessRights.SharingRuleRepository;
import com.africinvest.erp.service.accessRights.IAccessRightsSharingRuleService;
import com.africinvest.erp.service.impl.ComplianceRule.ComplianceRuleService;
import com.africinvest.erp.views.SharingRuleView;
import com.africinvest.utils.constants.PrivilegeLevelsConstants;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
@AllArgsConstructor
public class AccessRightSharingRuleServiceImpl implements IAccessRightsSharingRuleService {

  private static ConcurrentMap<Long, Set<Long>> entityIdsByRuleId = new ConcurrentHashMap<>();
  private static ConcurrentMap<Long, Set<Long>> userIdsByRuleId = new ConcurrentHashMap<>();

  private SharingRuleRepository sharingRuleRepository;
  private ComplianceRuleService complianceRuleService;

  @Override
  @Transactional
  public void updateAccessRights(SharingRule rule) {
    if (rule.getUserRule() != null) {
      this.updateComplianceUserRules(rule.getUserRule());
    }
    if (rule.getEntityRule() != null) {
      this.updateComplianceEntityRules(rule.getEntityRule());
    }
  }

  @Override
  @Transactional
  public void updateAccessRights(SharingRuleView rule) {
    if (rule.getUserRule() != null) {
      this.updateComplianceUserRules(rule.getUserRule());
    }
    if (rule.getEntityRule() != null) {
      this.updateComplianceEntityRules(rule.getEntityRule());
    }
  }

  @Transactional
  public void updateComplianceUserRules(ComplianceRule complianceRule) {
    Long userRuleId = complianceRule.getId();
    Set<Long> userIds = complianceRuleService.getIdsFromRule(complianceRule);
    userIdsByRuleId.put(userRuleId, new HashSet<>(userIds));
  }

  @Transactional
  public void updateComplianceEntityRules(ComplianceRule complianceRule) {
    Long entityRuleId = complianceRule.getId();
    Set<Long> entityIds = complianceRuleService.getIdsFromRule(complianceRule);
    entityIdsByRuleId.put(entityRuleId, new HashSet<>(entityIds));
  }

  @Transactional
  public void updateAccessRightsForEntity(SharingRule rule, Long entityId) {
    if (rule.getEntityRule() != null) {
      Long entityRuleId = rule.getEntityRule().getId();
      Boolean isEntityIdInRuleScope = complianceRuleService.isEntityIdInRuleScope(rule.getEntityRule(), entityId);
      if (isEntityIdInRuleScope) {
        entityIdsByRuleId.computeIfAbsent(entityRuleId, k -> ConcurrentHashMap.newKeySet()).add(entityId);
      }
    }
  }


  @Override
  public Set<Long> getEntityIdsUserCanAccess(Long userId, Long level, AccessRightsModuleEnum moduleName) {
    Set<Long> entityIds = new HashSet<>();
    List<SharingRule> sharingRules = sharingRuleRepository.findSharingRuleByModuleNameAndPrivilegeLevelGreaterThanEqual(moduleName, level);
    for (SharingRule sharingRule : sharingRules) {
      Set<Long> ruleUserIds = getRuleUserIds(sharingRule);
      if (ruleUserIds.contains(userId)) {
        entityIds.addAll(getRuleEntityIds(sharingRule));
      }
    }
    return entityIds;
  }

  @Override
  public Map<Long, Set<Long>> getLevelMapUsingSection(Long userId, AccessRightsStaticSectionEnum section) {
    Map<Long, Set<Long>> levelMap = new HashMap<>();
    for (Long level = PrivilegeLevelsConstants.FULL_ACCESS; level > PrivilegeLevelsConstants.NO_ACCESS; level--) {
      levelMap.put(level, new HashSet<>());
    }
    List<SharingRule> sharingRules = sharingRuleRepository.findSharingRuleByModuleName(section.getAccessRightsModuleEnum());
    for (SharingRule sharingRule : sharingRules) {
      Set<Long> ruleUserIds = getRuleUserIds(sharingRule);
      if (ruleUserIds.contains(userId)) {
        Privilege privilege = sharingRule.getPrivilege();
        if (privilege.getEditSections().stream().map(AccessRightsSection::getSectionName).collect(Collectors.toSet())
            .contains(section.toString())) {
          levelMap.putIfAbsent(privilege.getLevel(), new HashSet<>());
          levelMap.get(privilege.getLevel()).addAll(getRuleEntityIds(sharingRule));
        } else if (privilege.getViewSections().stream().map(AccessRightsSection::getSectionName).collect(Collectors.toSet())
            .contains(section.toString())) {
          levelMap.putIfAbsent(PrivilegeLevelsConstants.VIEW_ACCESS, new HashSet<>());
          levelMap.get(PrivilegeLevelsConstants.VIEW_ACCESS).addAll(getRuleEntityIds(sharingRule));
        } else {
          levelMap.putIfAbsent(PrivilegeLevelsConstants.LIST_ACCESS, new HashSet<>());
          levelMap.get(PrivilegeLevelsConstants.LIST_ACCESS).addAll(getRuleEntityIds(sharingRule));
        }
      }
    }
    return levelMap;
  }

  @Override
  public Map<Long, Set<Long>> getLevelMapUsingSection(Long userId, String module, String section) {
    Map<Long, Set<Long>> levelMap = new HashMap<>();
    for (Long level = PrivilegeLevelsConstants.FULL_ACCESS; level > PrivilegeLevelsConstants.NO_ACCESS; level--) {
      levelMap.put(level, new HashSet<>());
    }
    List<SharingRule> sharingRules = sharingRuleRepository.findSharingRuleByModuleNameAsStringAndPrivilegeViewSections(
        module, section);
    for (SharingRule sharingRule : sharingRules) {
      Set<Long> ruleUserIds = getRuleUserIds(sharingRule);
      if (ruleUserIds.contains(userId)) {
        Privilege privilege = sharingRule.getPrivilege();
        if (privilege.getEditSections().stream().map(AccessRightsSection::getSectionName).collect(Collectors.toSet())
            .contains(section.toString())) {
          levelMap.putIfAbsent(privilege.getLevel(), new HashSet<>());
          levelMap.get(privilege.getLevel()).addAll(getRuleEntityIds(sharingRule));
        } else if (privilege.getViewSections().stream().map(AccessRightsSection::getSectionName).collect(Collectors.toSet())
            .contains(section.toString())) {
          levelMap.putIfAbsent(PrivilegeLevelsConstants.VIEW_ACCESS, new HashSet<>());
          levelMap.get(PrivilegeLevelsConstants.VIEW_ACCESS).addAll(getRuleEntityIds(sharingRule));
        } else {
          levelMap.putIfAbsent(PrivilegeLevelsConstants.LIST_ACCESS, new HashSet<>());
          levelMap.get(PrivilegeLevelsConstants.LIST_ACCESS).addAll(getRuleEntityIds(sharingRule));
        }
      }
    }
    return levelMap;
  }

  @Override
  public Set<Long> getEntityIdsUserCanAccessByStaticSectionForView(Long userId, AccessRightsStaticSectionEnum section) {
    Set<Long> entityIds = new HashSet<>();
    List<SharingRule> sharingRules = sharingRuleRepository.findSharingRuleByModuleNameAndPrivilegeViewSections(
        section.getAccessRightsModuleEnum(), section.toString());
    for (SharingRule sharingRule : sharingRules) {
      Set<Long> ruleUserIds = getRuleUserIds(sharingRule);
      if (ruleUserIds.contains(userId)) {
        entityIds.addAll(getRuleEntityIds(sharingRule));
      }
    }
    return entityIds;
  }

  @Override
  public Set<Long> getEntityIdsUserCanAccessByDynamicSectionForView(Long userId, String moduleName, String sectionName) {
    Set<Long> entityIds = new HashSet<>();
    List<SharingRule> sharingRules = sharingRuleRepository.findSharingRuleByModuleNameAsStringAndPrivilegeViewSections(
        moduleName, sectionName);
    for (SharingRule sharingRule : sharingRules) {
      Set<Long> ruleUserIds = getRuleUserIds(sharingRule);
      if (ruleUserIds.contains(userId)) {
        entityIds.addAll(getRuleEntityIds(sharingRule));
      }
    }
    return entityIds;
  }

  @Override
  public Set<Long> getEntityIdsUserCanAccessByStaticSectionForEdit(Long userId, AccessRightsStaticSectionEnum section) {
    Set<Long> entityIds = new HashSet<>();
    List<SharingRule> sharingRules = sharingRuleRepository.findSharingRuleByModuleNameAndPrivilegeEditSections(
        section.getAccessRightsModuleEnum(), section.toString());
    for (SharingRule sharingRule : sharingRules) {
      Set<Long> ruleUserIds = getRuleUserIds(sharingRule);
      if (ruleUserIds.contains(userId)) {
        entityIds.addAll(getRuleEntityIds(sharingRule));
      }
    }
    return entityIds;
  }

  @Override
  public Privilege getEntityPrivilege(Long userId, AccessRightsModuleEnum scope, Long entityId) {
    Privilege privilege = new Privilege();
    privilege.setLevel(0L);
    List<SharingRule> sharingRules = sharingRuleRepository.findSharingRuleByModuleNameAndPrivilegeLevelGreaterThanEqual(scope,
        PrivilegeLevelsConstants.VIEW_ACCESS);
    for (SharingRule sharingRule : sharingRules) {
      Set<Long> ruleUserIds = getRuleUserIds(sharingRule);
      Set<Long> ruleEntityIds = getRuleEntityIds(sharingRule);
      if (ruleUserIds.contains(userId) && ruleEntityIds.contains(entityId)) {
        privilege.setLevel(Math.max(sharingRule.getPrivilege().getLevel(), privilege.getLevel()));
        privilege.getViewSections().addAll(sharingRule.getPrivilege().getViewSections());
        if (sharingRule.getPrivilege().getLevel() > PrivilegeLevelsConstants.VIEW_ACCESS) {
          privilege.getEditSections().addAll(sharingRule.getPrivilege().getEditSections());
        }
      }
    }

    return privilege;
  }

  @Scheduled(fixedRate = 1000 * 1 * 15)
  @Transactional(isolation = Isolation.READ_UNCOMMITTED)
  public void updateAccessRightsForAllSHaringRules() {
    sharingRuleRepository.findAllProjectedBy().forEach(rule -> {
      try {
        updateAccessRights(rule);
      } catch (Exception e) {
        log.error("Failed to update access rights for sharing rule {}. Skipping it for this cycle.",
            rule != null ? rule.getId() : null, e);
      }
    });
  }

  @Override
  @Transactional
  public void updateAccessRightsForSharingRuleByModule(AccessRightsModuleEnum module, Long entityId) {
    sharingRuleRepository.findSharingRuleByModuleName(module).forEach(sharingRule -> {
      updateAccessRightsForEntity(sharingRule, entityId);
    });
  }

  public Set<Long> getRuleUserIds(SharingRule sharingRule) {
    Set<Long> ruleUserIds = sharingRule.getUserRule() != null ? Optional.ofNullable(userIdsByRuleId.get(sharingRule.getUserRule().getId()))
        .orElse(Collections.emptySet()) : sharingRule.getUserSet().stream().map(AfricinvestEntity::getId).collect(Collectors.toSet());
    return ruleUserIds;
  }

  public Set<Long> getRuleEntityIds(SharingRule sharingRule) {
    Set<Long> ruleEntityIds;
    if (sharingRule.getEntityRule() != null) {
      ruleEntityIds = Optional.ofNullable(entityIdsByRuleId.get(sharingRule.getEntityRule().getId()))
          .orElse(Collections.emptySet());
    } else if (!sharingRule.getDealSet().isEmpty()) {
      ruleEntityIds = sharingRule.getDealSet().stream().map(Deal::getId).collect(Collectors.toSet());
    } else {
      ruleEntityIds = sharingRule.getEntitySet().stream().map(AfricinvestEntitySummary::getId).collect(Collectors.toSet());
    }
    return ruleEntityIds;
  }

}
