package com.africinvest.migration.partitions.bloc63;

import com.africinvest.erp.domain.userManagement.Operation;
import com.africinvest.erp.domain.userManagement.Role;
import com.africinvest.erp.repository.userManagement.OperationRepository;
import com.africinvest.erp.repository.userManagement.RoleRepository;
import com.africinvest.migration.SpringUtility;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_315_0__AddCompanyDeliverableAndCOmplianceToStaticRoleMatrix extends BaseJavaMigration {

  private final OperationRepository operationRepository = SpringUtility.getBean(OperationRepository.class);
  private final RoleRepository roleRepository = SpringUtility.getBean(RoleRepository.class);

  @Override
  public void migrate(Context context) throws Exception {
    List<String> operationList = Arrays.asList(
        "showCompanyModule",
        "addCompany",
        "removeCompany",
        "exportCompanyToExcel",
        "importCompanyToExcel",
        "showModuleDeliverable",
        "addTask",
        "removeTask",
        "addMetrics",
        "removeMetrics",
        "exportMetrics",
        "importMetric",
        "manageConfiguration",
        "showCompliance",
        "addRule",
        "removeRule",
        "addComplianceAlert",
        "removeComplianceAlert",
        "manageAccessRights"
    );
    operationList.forEach(op -> {
      Operation exisitingOperation = operationRepository.findByOperation(op);
      if (exisitingOperation == null) {
        Operation operation = new Operation();
        operation.setOperation(op);
        operationRepository.save(operation);
      }
    });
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
