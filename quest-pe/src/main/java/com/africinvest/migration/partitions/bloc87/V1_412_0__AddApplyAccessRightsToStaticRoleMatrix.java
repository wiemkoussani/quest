package com.africinvest.migration.partitions.bloc87;

import com.africinvest.erp.domain.userManagement.Operation;
import com.africinvest.erp.repository.userManagement.OperationRepository;
import com.africinvest.migration.SpringUtility;
import java.util.Arrays;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_412_0__AddApplyAccessRightsToStaticRoleMatrix extends BaseJavaMigration {

  private final OperationRepository operationRepository = SpringUtility.getBean(OperationRepository.class);

  @Override
  public void migrate(Context context) throws Exception {
    List<String> operationList = Arrays.asList(
        "applyAccessRights"
    );
    operationList.forEach(op -> {
      Operation exisitingOperation = operationRepository.findByOperation(op);
      if (exisitingOperation == null) {
        Operation operation = new Operation();
        operation.setOperation(op);
        operationRepository.save(operation);
      }
    });
  }
}
