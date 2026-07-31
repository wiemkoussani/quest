package com.africinvest.migration.partitions.bloc85;

import com.africinvest.erp.domain.userManagement.Operation;
import com.africinvest.erp.domain.userManagement.Role;
import com.africinvest.erp.repository.userManagement.OperationRepository;
import com.africinvest.erp.repository.userManagement.RoleRepository;
import com.africinvest.migration.SpringUtility;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_401_0__AddFollowUpPermissionsForAllStaticRoles extends BaseJavaMigration {

  private final OperationRepository operationRepository = SpringUtility.getBean(OperationRepository.class);
  private final RoleRepository roleRepository = SpringUtility.getBean(RoleRepository.class);

  @Override
  public void migrate(Context context) throws Exception {
    List<String> operationList = Arrays.asList("addFollowUp", "deleteFollowUp");

    List<Operation> existingOperations = operationRepository.findByOperationIn(operationList);
    Map<String, Operation> operationMap = existingOperations.stream()
        .collect(Collectors.toMap(Operation::getOperation, Function.identity()));

    List<Operation> operationsToBeSaved = new ArrayList<>();

    for (String op : operationList) {
      Operation existingOperation = operationMap.get(op);
      if (existingOperation == null) {
        existingOperation = new Operation();
        existingOperation.setOperation(op);
      }
      operationsToBeSaved.add(existingOperation);
    }

    List<Operation> savedOperations = (List<Operation>) operationRepository.saveAll(operationsToBeSaved);

    List<Role> roles = roleRepository.findAllActiveStaticRoles();
    if (roles.isEmpty()) {
      throw new RuntimeException("No roles are found");
    }

    roles.forEach(role -> role.getOperations().addAll(savedOperations));

    roleRepository.saveAll(roles);
  }


}
