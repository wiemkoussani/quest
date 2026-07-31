package com.africinvest.erp.service.accessRights;

import com.africinvest.erp.domain.accessRights.Privilege;
import com.africinvest.erp.domain.accessRights.SharingRule;
import com.africinvest.erp.enumerations.AccessRightsModuleEnum;
import com.africinvest.erp.enumerations.AccessRightsStaticSectionEnum;
import com.africinvest.erp.views.SharingRuleView;
import java.util.Map;
import java.util.Set;
import jakarta.transaction.Transactional;

public interface IAccessRightsSharingRuleService {

  @Transactional
  void updateAccessRights(SharingRule rule);

  @Transactional
  void updateAccessRights(SharingRuleView ruleView);

  Set<Long> getEntityIdsUserCanAccess(Long userId, Long level, AccessRightsModuleEnum module);

  Map<Long, Set<Long>> getLevelMapUsingSection(Long userId, AccessRightsStaticSectionEnum section);

  Map<Long, Set<Long>> getLevelMapUsingSection(Long userId, String module, String section);

  Set<Long> getEntityIdsUserCanAccessByStaticSectionForView(Long userId, AccessRightsStaticSectionEnum section);

  Set<Long> getEntityIdsUserCanAccessByDynamicSectionForView(Long userId, String moduleName, String sectionName);

  Set<Long> getEntityIdsUserCanAccessByStaticSectionForEdit(Long userId, AccessRightsStaticSectionEnum section);

  Privilege getEntityPrivilege(Long userId, AccessRightsModuleEnum scope, Long entityId);

  void updateAccessRightsForSharingRuleByModule(AccessRightsModuleEnum module, Long entityId);
}
