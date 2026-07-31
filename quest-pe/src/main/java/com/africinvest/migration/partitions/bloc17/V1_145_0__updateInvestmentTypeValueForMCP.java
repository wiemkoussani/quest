package com.africinvest.migration.partitions.bloc17;

import com.africinvest.erp.repository.deal.InvestmentTypeParameterRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.core.env.Environment;

public class V1_145_0__updateInvestmentTypeValueForMCP extends BaseJavaMigration {

  private final InvestmentTypeParameterRepository investmentTypeParameterRepository = SpringUtility.getBean(
      InvestmentTypeParameterRepository.class);

  private final Environment env = SpringUtility.getBean(Environment.class);

  @Override
  public void migrate(Context context) throws Exception {
    if ("mcp".equals(env.getProperty("application.client"))) {
      investmentTypeParameterRepository.findByValue("Initial Investement").forEach(
          type -> type.setValue("Fund Only Investement")
      );
    }
  }
}
