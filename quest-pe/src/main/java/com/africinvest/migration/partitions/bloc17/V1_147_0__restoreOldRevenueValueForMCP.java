package com.africinvest.migration.partitions.bloc17;

import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.core.env.Environment;

public class V1_147_0__restoreOldRevenueValueForMCP extends BaseJavaMigration {

  private final DealRepository dealRepository = SpringUtility.getBean(
      DealRepository.class);

  private final Environment env = SpringUtility.getBean(Environment.class);

  @Override
  public void migrate(Context context) throws Exception {
    if ("mcp".equals(env.getProperty("application.client"))) {
      dealRepository.findAll().forEach(
          deal -> deal.setRevenue(deal.getSales())
      );
    }
  }
}
