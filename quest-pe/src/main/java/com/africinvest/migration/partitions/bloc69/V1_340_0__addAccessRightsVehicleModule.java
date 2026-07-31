package com.africinvest.migration.partitions.bloc69;

import com.africinvest.erp.domain.accessRights.Module;
import com.africinvest.erp.domain.accessRights.Privilege;
import com.africinvest.erp.enumerations.AccessRightsModuleEnum;
import com.africinvest.erp.enumerations.AccessRightsStaticSectionEnum;
import com.africinvest.erp.repository.accessRights.ModuleRepository;
import com.africinvest.erp.repository.accessRights.PrivilegeRepository;
import com.africinvest.migration.SpringUtility;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_340_0__addAccessRightsVehicleModule extends BaseJavaMigration {

  private final ModuleRepository moduleRepository = SpringUtility.getBean(
      ModuleRepository.class);
  private final PrivilegeRepository privilegeRepository = SpringUtility.getBean(
      PrivilegeRepository.class);

  @Transactional
  @Override
  public void migrate(Context context) throws Exception {
    AccessRightsModuleEnum accessRightsModuleEnum = AccessRightsModuleEnum.VEHICLE;
    if (moduleRepository.findModuleByName(accessRightsModuleEnum) == null) {
      Module module = new Module();
      module.setName(accessRightsModuleEnum);
      module.setOwnerPrivilege(createPrivilege(4L, accessRightsModuleEnum.name()));
      module.setFundTeamPrivilege(createPrivilege(4L, accessRightsModuleEnum.name()));
      module.setPublicPrivilege(createPrivilege(4L, accessRightsModuleEnum.name()));
      moduleRepository.save(module);
    }
  }

  public Privilege createPrivilege(Long level, String moduleName) {
    Privilege privilege = new Privilege();
    privilege.setLevel(level);
    privilege.setEditSet(getSetByModuleName(moduleName));
    privilege.setViewSet(getSetByModuleName(moduleName));
    return privilegeRepository.save(privilege);
  }

  public Set<AccessRightsStaticSectionEnum> getSetByModuleName(String moduleName) {
    return Arrays.stream(AccessRightsStaticSectionEnum.values()).filter(e -> e.name().toLowerCase().startsWith(moduleName.toLowerCase()))
        .collect(Collectors.toSet());
  }
}
