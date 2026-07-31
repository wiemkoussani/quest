package com.africinvest.migration.partitions.bloc23;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.userManagement.Role;
import com.africinvest.erp.enumerations.RoleTypeEnum;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.repository.userManagement.RoleRepository;
import com.africinvest.migration.SpringUtility;
import java.util.List;
import jakarta.transaction.Transactional;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_164_0__addSuperAdminRole extends
    BaseJavaMigration {


  private final RoleRepository roleRepository = SpringUtility.getBean(
      RoleRepository.class);
  private final AIUserRepository userRepository = SpringUtility.getBean(
      AIUserRepository.class);


  @Transactional
  @Override
  public void migrate(Context context) throws Exception {
    Role superAdmin = roleRepository.findStaticRoleByName("Super Admin");
    if (superAdmin == null) {
      superAdmin = new Role();
      superAdmin.setRole("Super Admin");
      superAdmin.setDisabled(false);
      superAdmin.setRoleType(RoleTypeEnum.STATIC);
      superAdmin = roleRepository.save(superAdmin);
    }

    List<AIUser> userList = userRepository.findAll();
    Role finalSuperAdmin = superAdmin;
    userList.forEach(aiUser -> {
      if (aiUser.isSuperAdmin()) {
        aiUser.getRoles().add(finalSuperAdmin);
      }
    });
  }
}