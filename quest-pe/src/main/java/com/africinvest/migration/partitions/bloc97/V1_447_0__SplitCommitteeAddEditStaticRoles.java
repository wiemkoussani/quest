package com.africinvest.migration.partitions.bloc97;

import com.africinvest.erp.service.UserManagement.IOperationsService;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_447_0__SplitCommitteeAddEditStaticRoles extends BaseJavaMigration {

  private final IOperationsService operationsService = SpringUtility.getBean(IOperationsService.class);

  @Override
  public void migrate(Context context) throws Exception {
    String oldOperation = "addCommittee";
    String newOperation = "editCommittee";
    operationsService.splitAddEditMigration(oldOperation, newOperation);
  }
}
