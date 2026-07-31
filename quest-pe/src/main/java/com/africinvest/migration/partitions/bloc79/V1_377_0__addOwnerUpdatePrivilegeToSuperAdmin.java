package com.africinvest.migration.partitions.bloc79;

import com.africinvest.erp.domain.userManagement.Operation;
import com.africinvest.erp.domain.userManagement.Role;
import com.africinvest.erp.repository.userManagement.OperationRepository;
import com.africinvest.erp.repository.userManagement.RoleRepository;
import com.africinvest.migration.SpringUtility;
import java.util.Arrays;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_377_0__addOwnerUpdatePrivilegeToSuperAdmin extends BaseJavaMigration {


  private final OperationRepository operationRepository = SpringUtility.getBean(OperationRepository.class);
  private final RoleRepository roleRepository = SpringUtility.getBean(RoleRepository.class);

  @Transactional
  @Override
  public void migrate(Context context) throws Exception {
    List<String> operationList = Arrays.asList(
        "ownerUpdateSuperPrivilege"
    );
    operationList.forEach(op -> {
      Operation exisitingOperation = operationRepository.findByOperation(op);
      if (exisitingOperation == null) {
        Operation operation = new Operation();
        operation.setOperation(op);
        operationRepository.save(operation);
      }
    });
    List<Role> roles = roleRepository.findAllActiveStaticRoles();
    if (roles.isEmpty()) {
      throw new RuntimeException("No roles are found");
    }
    Operation operation = operationRepository.findByOperation("importDeals");
    roles.forEach(role -> {
      role.getOperations().add(operation);
      roleRepository.save(role);
    });
  }


}
