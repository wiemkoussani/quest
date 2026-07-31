package com.africinvest.migration.partitions.bloc97;

import com.africinvest.erp.service.UserManagement.IOperationsService;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_444_0__SplitActivityAddEditStaticRoles extends BaseJavaMigration {

  private final IOperationsService operationsService = SpringUtility.getBean(IOperationsService.class);

  @Override
  public void migrate(Context context) throws Exception {
    String oldOperation = "addActivity";
    String newOperation = "editActivity";
    operationsService.splitAddEditMigration(oldOperation, newOperation);
  }
}
