package com.africinvest.migration.partitions.bloc62;

import com.africinvest.erp.domain.userManagement.Operation;
import com.africinvest.erp.domain.userManagement.Role;
import com.africinvest.erp.repository.userManagement.OperationRepository;
import com.africinvest.erp.repository.userManagement.RoleRepository;
import com.africinvest.migration.SpringUtility;
import java.util.List;
import java.util.stream.Collectors;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_313_0__addAllOperationTOSuperAdmin extends BaseJavaMigration {

  private final RoleRepository roleRepository = SpringUtility.getBean(RoleRepository.class);
  private final OperationRepository operationRepository = SpringUtility.getBean(OperationRepository.class);

  @Transactional
  @Override
  public void migrate(Context context) throws Exception {
    List<Role> roles = roleRepository.findByRole("Super Admin");
    if (roles.isEmpty()) {
      throw new RuntimeException("Super Admin role not found");
    } else if (roles.size() > 1) {
      throw new RuntimeException("Multiple Super Admin roles found");
    }
    List<Operation> operations = operationRepository.findAll();
    Role role = roles.get(0);
    role.setOperations(operations.stream().collect(Collectors.toSet()));
    roleRepository.save(role);

  }


}
