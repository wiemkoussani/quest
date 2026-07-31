package com.africinvest.migration.partitions.bloc98;

import com.africinvest.erp.service.UserManagement.IOperationsService;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_450_0__SplitEntitiesAddEditStaticRoles extends BaseJavaMigration {

  private final IOperationsService operationsService = SpringUtility.getBean(IOperationsService.class);

  @Override
  public void migrate(Context context) throws Exception {
    operationsService.splitAddEditMigration("addActionPlan", "editActionPlan");
    operationsService.splitAddEditMigration("addAlert", "editAlert");
    operationsService.splitAddEditMigration("addReceivable", "editReceivable");
    operationsService.splitAddEditMigration("addPortfolioValuation", "editPortfolioValuation");
    operationsService.splitAddEditMigration("addFundCashflow", "editFundCashflow");
    operationsService.splitAddEditMigration("addCapitalCall", "editCapitalCall");
    operationsService.splitAddEditMigration("addTask", "editTask");
    operationsService.splitAddEditMigration("addMetrics", "editMetrics");
    operationsService.splitAddEditMigration("addRule", "editRule");
    operationsService.splitAddEditMigration("addComplianceAlert", "editComplianceAlert");
    operationsService.splitAddEditMigration("addFollowUp", "editFollowUp");
  }
}
