package com.africinvest.migration.partitions.bloc97;

import com.africinvest.erp.service.UserManagement.IOperationsService;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_448_0__SplitFundRaisingAddEditStaticRoles extends BaseJavaMigration {

  private final IOperationsService operationsService = SpringUtility.getBean(IOperationsService.class);

  @Override
  public void migrate(Context context) throws Exception {
    String oldOperation = "addFundRaising";
    String newOperation = "editFundRaising";
    operationsService.splitAddEditMigration(oldOperation, newOperation);
  }
}
