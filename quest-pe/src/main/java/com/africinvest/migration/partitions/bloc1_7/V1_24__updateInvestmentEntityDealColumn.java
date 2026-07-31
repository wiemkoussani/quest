package com.africinvest.migration.partitions.bloc1_7;

import java.sql.Statement;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_24__updateInvestmentEntityDealColumn extends BaseJavaMigration {

  public void migrate(Context context) throws Exception {
    try (Statement alter = context.getConnection().createStatement()) {
      alter.execute(
          "update InvestmentEntity set deal_id=null;");
    }
  }
}
