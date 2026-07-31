package com.africinvest.migration.partitions.bloc2_1;

import java.sql.Statement;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_36_0__addVisibilityKeyToSomeMainTerms extends BaseJavaMigration {

  public void migrate(Context context) throws Exception {
    try (Statement alter = context.getConnection().createStatement()) {
      alter.execute(
          "update OverviewFields set visibilityKey =\"dealCompanyDashboard.soughtTransaction\" where label like \"Sought transaction\";");

      alter.execute(
          "update OverviewFields set visibilityKey =\"dealCompanyDashboard.descriptionApprovedTransaction\" where label like \"Approved transaction\";");

      alter.execute(
          "update OverviewFields set visibilityKey =\"dealCompanyDashboard.sourcingContext\" where label like \"Sourcing Context\";");

      alter.execute(
          "update OverviewFields set visibilityKey =\"dealCompanyDashboard.shareholdingText\" where label like \"Indicative Shareholding\";");
    }
  }

}
