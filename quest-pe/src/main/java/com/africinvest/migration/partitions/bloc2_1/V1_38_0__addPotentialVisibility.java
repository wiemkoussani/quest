package com.africinvest.migration.partitions.bloc2_1;

import java.sql.Statement;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_38_0__addPotentialVisibility extends BaseJavaMigration {

  public void migrate(Context context) throws Exception {
    try (Statement alter = context.getConnection().createStatement()) {
      alter.execute(
          """
          update OverviewFields
          set visibilityKey ='editDealCompanyOverview.potentialFollow-onInvest'
          where label = "Potential Follow-on Invest.(In FCY)";\
          """);
    }

  }

}
