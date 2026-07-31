package com.africinvest.migration.partitions.bloc66;

import com.africinvest.erp.domain.userManagement.Operation;
import com.africinvest.erp.domain.userManagement.Role;
import com.africinvest.erp.repository.userManagement.OperationRepository;
import com.africinvest.erp.repository.userManagement.RoleRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class V1_330_0__AddImportDealForAllStaticRoles extends BaseJavaMigration {

    private final OperationRepository operationRepository = SpringUtility.getBean(OperationRepository.class);
    private final RoleRepository roleRepository = SpringUtility.getBean(RoleRepository.class);

    @Override
    public void migrate(Context context) throws Exception {
        List<String> operationList = Arrays.asList(
                "importDeals"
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

