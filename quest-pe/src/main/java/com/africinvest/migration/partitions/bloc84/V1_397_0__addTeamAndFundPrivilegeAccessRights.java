package com.africinvest.migration.partitions.bloc84;

import com.africinvest.erp.domain.accessRights.Module;
import com.africinvest.erp.domain.accessRights.Privilege;
import com.africinvest.erp.enumerations.AccessRightsModuleEnum;
import com.africinvest.erp.repository.accessRights.ModuleRepository;
import com.africinvest.erp.repository.accessRights.PrivilegeRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_397_0__addTeamAndFundPrivilegeAccessRights extends BaseJavaMigration {

  private final ModuleRepository moduleRepository = SpringUtility.getBean(
      ModuleRepository.class);
  private final PrivilegeRepository privilegeRepository = SpringUtility.getBean(
      PrivilegeRepository.class);

  @Transactional
  @Override
  public void migrate(Context context) throws Exception {
    for (AccessRightsModuleEnum accessRightsModuleEnum : AccessRightsModuleEnum.values()) {
      Module module = moduleRepository.findModuleByName(accessRightsModuleEnum);
      if (module != null && (module.getFundTeamPrivilege() == null || module.getDealTeamPrivilege() == null)) {
        if (module.getFundTeamPrivilege() == null) {
          module.setFundTeamPrivilege(createPrivilege(0L, accessRightsModuleEnum.name()));
        }
        if (module.getDealTeamPrivilege() == null) {
          module.setDealTeamPrivilege(createPrivilege(0L, accessRightsModuleEnum.name()));
        }
        moduleRepository.save(module);
      }
    }
  }

  public Privilege createPrivilege(Long level, String moduleName) {
    Privilege privilege = new Privilege();
    privilege.setLevel(level);
    return privilegeRepository.save(privilege);
  }

}