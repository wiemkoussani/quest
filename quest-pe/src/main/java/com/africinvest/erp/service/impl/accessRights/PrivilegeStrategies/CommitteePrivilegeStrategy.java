package com.africinvest.erp.service.impl.accessRights.PrivilegeStrategies;

import static com.africinvest.erp.service.impl.accessRights.AccessRightsUtils.determinePrivilegeLevel;
import static com.africinvest.erp.service.impl.accessRights.AccessRightsUtils.determinePrivilegeLevelDynamicSection;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.domain.accessRights.OwnedEntity;
import com.africinvest.erp.domain.accessRights.Privilege;
import com.africinvest.erp.domain.committee.CommitteeMeeting;
import com.africinvest.erp.domain.committee.PresenceForm;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.enumerations.AccessRightsModuleEnum;
import com.africinvest.erp.enumerations.AccessRightsStaticSectionEnum;
import com.africinvest.erp.repository.committee.CommitteeMeetingRepository;
import com.africinvest.erp.service.accessRights.IPrivilegeService;
import com.africinvest.erp.service.accessRights.ISharingRuleService;
import com.africinvest.erp.service.accessRights.ITeamMapService;
import com.africinvest.erp.service.impl.accessRights.IAccessRightsUtils;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CommitteePrivilegeStrategy implements PrivilegeStrategy {

  private final IAccessRightsUtils accessRightsUtils;
  private final CommitteeMeetingRepository committeeMeetingRepository;
  private final IPrivilegeService privilegeService;
  private final ITeamMapService teamMapService;
  private final SessionBean sessionBean;
  private final ISharingRuleService sharingRuleService;


  @Override
  public Privilege getPrivilege(Long entityId, Long userId, AccessRightsModuleEnum module) {
    CommitteeMeeting committeeMeeting = committeeMeetingRepository.findById(entityId).orElse(null);
    Set<Long> fundTeamIds = new HashSet<>();

    if (committeeMeeting != null) {
      fundTeamIds = committeeMeeting.getPresenceForms().stream()
          .map(PresenceForm::getNonPermanentMember)
          .map(AfricinvestEntity::getId)
          .collect(Collectors.toSet());
    }

    List<Long> ownerIds = accessRightsUtils.getOwnerIds(module, entityId);
    return privilegeService.getUserPrivilege(module, ownerIds, fundTeamIds, userId);
  }

  @Override
  public Map<Long, Long> getPrivilegeLevelMap(Set<OwnedEntity> ownedEntities, AccessRightsModuleEnum module) {
    Map<Long, Long> result = new HashMap<>();
    long userId = sessionBean.getUserId();
    Map<Long, Set<Long>> levelMap = sharingRuleService.getEntityIdsUserCanAccessPerLevel(userId, module);
    for (OwnedEntity ownedEntity : ownedEntities) {
      List<Long> ownerIds = ownedEntity.getOwnersSet().stream().map(AfricinvestEntity::getId).collect(Collectors.toList());
      Long privilegeLevel;
      CommitteeMeeting committeeMeeting = committeeMeetingRepository.findById(ownedEntity.getId()).orElse(null);
      Set<Long> teamIds = new HashSet<>();
      if (committeeMeeting != null) {
        teamIds = committeeMeeting.getPresenceForms().stream().map(PresenceForm::getNonPermanentMember).map(AfricinvestEntity::getId)
            .collect(Collectors.toSet());
      }
      privilegeLevel = privilegeService.getPrivilege(module, ownerIds, userId, teamIds, new HashSet<>()).getLevel();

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
    Set<Long> fundTeammatesById = teamMapService.getFundTeammatesById(userId);
    Set<Long> dealTeammatesById = teamMapService.getDealTeammatesById(userId);
    Map<Long, Set<Long>> levelMap = sharingRuleService.getEntityIdsUserCanAccessPerLevelBySection(userId,
        section);

    for (OwnedEntity ownedEntity : ownedEntities) {
      List<Long> ownerIds = ownedEntity.getOwnersSet().stream().map(AfricinvestEntity::getId).collect(Collectors.toList());
      Privilege privilege = privilegeService.getPrivilege(section.getAccessRightsModuleEnum(), ownerIds, userId, fundTeammatesById,
          dealTeammatesById);
      Long level = determinePrivilegeLevel(privilege, section);
      level = Math.max(level, sharingRuleService.getSharingRulePrivilege(ownedEntity.getId(), levelMap));
      result.put(ownedEntity.getId(), level);
    }
    return result;
  }

  @Override
  public Map<Long, Long> getPrivilegeLevelMapBySection(Set<OwnedEntity> ownedEntities, String module,
      String section) {
    Map<Long, Long> result = new HashMap<>();
    long userId = sessionBean.getUserId();
    Set<Long> fundTeammatesById = teamMapService.getFundTeammatesById(userId);
    Set<Long> dealTeammatesById = teamMapService.getDealTeammatesById(userId);
    Map<Long, Set<Long>> levelMap = sharingRuleService.getEntityIdsUserCanAccessPerLevelBySection(userId, module,
        section);

    for (OwnedEntity ownedEntity : ownedEntities) {
      List<Long> ownerIds = ownedEntity.getOwnersSet().stream().map(AfricinvestEntity::getId).collect(Collectors.toList());
      Privilege privilege = privilegeService.getPrivilege(module, section, ownerIds, userId, fundTeammatesById,
          dealTeammatesById);
      Long level = determinePrivilegeLevelDynamicSection(privilege, section);
      level = Math.max(level, sharingRuleService.getSharingRulePrivilege(ownedEntity.getId(), levelMap));
      result.put(ownedEntity.getId(), level);
    }
    return result;
  }
}