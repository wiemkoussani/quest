package com.africinvest.erp.service.impl.accessRights.PrivilegeStrategies;

import static com.africinvest.erp.service.impl.accessRights.AccessRightsUtils.determinePrivilegeLevel;
import static com.africinvest.erp.service.impl.accessRights.AccessRightsUtils.determinePrivilegeLevelDynamicSection;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.domain.accessRights.OwnedEntity;
import com.africinvest.erp.domain.accessRights.Privilege;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.enumerations.AccessRightsModuleEnum;
import com.africinvest.erp.enumerations.AccessRightsStaticSectionEnum;
import com.africinvest.erp.service.accessRights.IPrivilegeService;
import com.africinvest.erp.service.accessRights.ISharingRuleService;
import com.africinvest.erp.service.accessRights.ITeamMapService;
import com.africinvest.erp.service.impl.accessRights.IAccessRightsUtils;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class FundPrivilegeStrategy implements PrivilegeStrategy {


  private final IAccessRightsUtils accessRightsUtils;
  private final ITeamMapService teamMapService;
  private final IPrivilegeService privilegeService;
  private final SessionBean sessionBean;
  private final ISharingRuleService sharingRuleService;


  @Override
  public Privilege getPrivilege(Long entityId, Long userId, AccessRightsModuleEnum module) {
    Set<Long> fundTeamIds = teamMapService.getFundTeamIds(entityId);
    List<Long> ownerIds = accessRightsUtils.getOwnerIds(module, entityId);
    return privilegeService.getDealFundPrivilege(module, ownerIds, userId, fundTeamIds, new HashSet<>());
  }

  @Override
  public Map<Long, Long> getPrivilegeLevelMap(Set<OwnedEntity> ownedEntities, AccessRightsModuleEnum module) {
    Map<Long, Long> result = new HashMap<>();
    long userId = sessionBean.getUserId();
    Map<Long, Set<Long>> levelMap = sharingRuleService.getEntityIdsUserCanAccessPerLevel(userId, module);
    for (OwnedEntity ownedEntity : ownedEntities) {
      List<Long> ownerIds = ownedEntity.getOwnersSet().stream().map(AfricinvestEntity::getId).collect(Collectors.toList());
      Long privilegeLevel;
      Set<Long> fundTeamIds = teamMapService.getFundTeamIds(ownedEntity.getId());
      privilegeLevel = privilegeService.getPrivilege(module, ownerIds, userId, fundTeamIds, new HashSet<>()).getLevel();
      privilegeLevel = Math.max(privilegeLevel, sharingRuleService.getSharingRulePrivilege(ownedEntity.getId(), levelMap));
      result.put(ownedEntity.getId(), privilegeLevel);
    }
    return result;
  }

  @Override
  public Map<Long, Long> getPrivilegeLevelMapBySection(Set<OwnedEntity> ownedEntities,
      AccessRightsStaticSectionEnum section) {
    Map<Long, Long> result = new HashMap<>();
    long userId = sessionBean.getUserId();
    Set<Long> fundTeammatesById;
    Set<Long> dealTeammatesById = teamMapService.getDealTeammatesById(userId);
    Map<Long, Set<Long>> levelMap = sharingRuleService.getEntityIdsUserCanAccessPerLevelBySection(userId,
        section);
    for (OwnedEntity ownedEntity : ownedEntities) {
      List<Long> ownerIds = ownedEntity.getOwnersSet().stream().map(AfricinvestEntity::getId).collect(Collectors.toList());
      fundTeammatesById = teamMapService.getFundTeamIds(ownedEntity.getId());
      Privilege privilege;
      privilege = privilegeService.getPrivilege(section.getAccessRightsModuleEnum(), ownerIds, userId, fundTeammatesById,
          dealTeammatesById);
      Long level = determinePrivilegeLevel(privilege, section);
      level = Math.max(level, sharingRuleService.getSharingRulePrivilege(ownedEntity.getId(), levelMap));
      result.put(ownedEntity.getId(), level);
    }
    return result;
  }

  @Override
  public Map<Long, Long> getPrivilegeLevelMapBySection(Set<OwnedEntity> ownedEntities, String module, String section) {
    Map<Long, Long> result = new HashMap<>();
    long userId = sessionBean.getUserId();
    Set<Long> fundTeammatesById;
    Set<Long> dealTeammatesById = teamMapService.getDealTeammatesById(userId);
    Map<Long, Set<Long>> levelMap = sharingRuleService.getEntityIdsUserCanAccessPerLevelBySection(userId, module,
        section);
    for (OwnedEntity ownedEntity : ownedEntities) {
      List<Long> ownerIds = ownedEntity.getOwnersSet().stream().map(AfricinvestEntity::getId).collect(Collectors.toList());
      fundTeammatesById = teamMapService.getFundTeamIds(ownedEntity.getId());
      Privilege privilege;
      privilege = privilegeService.getPrivilege(module, section, ownerIds, userId, fundTeammatesById,
          dealTeammatesById);
      Long level = determinePrivilegeLevelDynamicSection(privilege, section);
      level = Math.max(level, sharingRuleService.getSharingRulePrivilege(ownedEntity.getId(), levelMap));
      result.put(ownedEntity.getId(), level);
    }
    return result;
  }
}