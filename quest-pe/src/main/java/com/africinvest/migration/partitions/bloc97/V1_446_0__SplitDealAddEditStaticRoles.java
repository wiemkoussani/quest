package com.africinvest.migration.partitions.bloc97;

import com.africinvest.erp.service.UserManagement.IOperationsService;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_446_0__SplitDealAddEditStaticRoles extends BaseJavaMigration {

  private final IOperationsService operationsService = SpringUtility.getBean(IOperationsService.class);

  @Override
  public void migrate(Context context) throws Exception {
    String oldOperation = "addDeal";
    String newOperation = "editDeal";
    operationsService.splitAddEditMigration(oldOperation, newOperation);
  }
}
