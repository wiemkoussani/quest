package com.africinvest.erp.service.accessRights;

import com.africinvest.erp.domain.accessRights.Privilege;
import com.africinvest.erp.enumerations.AccessRightsModuleEnum;
import com.africinvest.erp.enumerations.AccessRightsStaticSectionEnum;
import java.util.List;
import java.util.Set;

public interface IPrivilegeService {

  Privilege getPrivilege(AccessRightsModuleEnum module, List<Long> ownerIds, Long userId, Set<Long> fundTeamIds, Set<Long> dealTeamIds);

  Privilege getPrivilege(String module, String section, List<Long> ownerIds, Long userId, Set<Long> fundTeamIds, Set<Long> dealTeamIds);

  Privilege getDealFundPrivilege(AccessRightsModuleEnum module, List<Long> ownerIds, Long userId, Set<Long> fundTeamIds,
      Set<Long> dealTeamIds);

  Long getPrivilegeLevelBySection(AccessRightsStaticSectionEnum section, List<Long> ownerIds, Long userId, Set<Long> teamIds);

  Privilege getUserPrivilege(AccessRightsModuleEnum module, List<Long> ownerIds, Set<Long> teamIds, Long userId);
}
