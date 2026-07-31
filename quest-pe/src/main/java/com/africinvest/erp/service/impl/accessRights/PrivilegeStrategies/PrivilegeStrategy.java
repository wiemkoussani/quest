package com.africinvest.erp.service.impl.accessRights.PrivilegeStrategies;

import com.africinvest.erp.domain.accessRights.OwnedEntity;
import com.africinvest.erp.domain.accessRights.Privilege;
import com.africinvest.erp.enumerations.AccessRightsModuleEnum;
import com.africinvest.erp.enumerations.AccessRightsStaticSectionEnum;
import java.util.Map;
import java.util.Set;

public interface PrivilegeStrategy {

  Privilege getPrivilege(Long entityId, Long userId, AccessRightsModuleEnum module);

  Map<Long, Long> getPrivilegeLevelMap(Set<OwnedEntity> ownedEntities, AccessRightsModuleEnum module);

  Map<Long, Long> getPrivilegeLevelMapBySection(Set<OwnedEntity> ownedEntities,
      AccessRightsStaticSectionEnum section);

  Map<Long, Long> getPrivilegeLevelMapBySection(Set<OwnedEntity> ownedEntities, String module,
      String section);
}
