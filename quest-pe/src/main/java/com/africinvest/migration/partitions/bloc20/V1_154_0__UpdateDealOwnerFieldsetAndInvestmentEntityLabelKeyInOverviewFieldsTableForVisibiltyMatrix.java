package com.africinvest.migration.partitions.bloc20;

import com.africinvest.erp.service.UserManagement.IUserManagementService;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import java.sql.Statement;

public class V1_154_0__UpdateDealOwnerFieldsetAndInvestmentEntityLabelKeyInOverviewFieldsTableForVisibiltyMatrix extends BaseJavaMigration {
  private final IUserManagementService userManagementService = SpringUtility.getBean(
      IUserManagementService.class);

  public void migrate(Context context) throws Exception {
    String client = userManagementService.getClient();
    if (client.equals("redmed")) {
      try (Statement alter = context.getConnection().createStatement()) {

        alter.execute(
            """
            update OverviewFields
            set labelKey ='DEAL.INVEST_ENTITY'
            where label = "Investment entity";\
            """);

        alter.execute(
            """
            update OverviewFields
            set relatedFieldSetEnum =19
            where label = "Deal Owner";\
            """);

      }
    }
  }
}
