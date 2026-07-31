package com.africinvest.migration.partitions.bloc62;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.userManagement.Role;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.repository.userManagement.RoleRepository;
import com.africinvest.migration.SpringUtility;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_312_0__GrantSuperAdminForAllUsers extends BaseJavaMigration {

  private final AIUserRepository userRepository = SpringUtility.getBean(AIUserRepository.class);
  private final RoleRepository roleRepository = SpringUtility.getBean(RoleRepository.class);

  @Transactional
  @Override
  public void migrate(Context context) throws Exception {
    List<AIUser> users = userRepository.findAll();
    List<Role> roles = roleRepository.findByRole("Super Admin");
    if (roles.isEmpty()) {
      throw new RuntimeException("Super Admin role not found");
    } else if (roles.size() > 1) {
      throw new RuntimeException("Multiple Super Admin roles found");
    }
    Role superAdminRole = roles.get(0);

    users.forEach(aiUser -> {
      if (aiUser.isSuperAdmin()) {
        aiUser.getRoles().clear();
        aiUser.getRoles().add(superAdminRole);
      }
      aiUser.setSuperAdmin(true);
    });
    userRepository.saveAll(users);
  }


}
