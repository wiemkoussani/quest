package com.africinvest.migration.partitions.bloc7_4;

import com.africinvest.erp.domain.parameter.OverviewFields;
import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import com.africinvest.erp.enumerations.OverviewFieldRelatedFieldSetEnum;
import com.africinvest.erp.repository.parameter.OverviewFieldsRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_82_0__updateNetEquityRevenueAndSalariesOverviewFields extends BaseJavaMigration {


  private final OverviewFieldsRepository overviewFieldsRepository = SpringUtility.getBean(
      OverviewFieldsRepository.class);

  @Override
  public void migrate(Context context) throws Exception {
    OverviewFields netEquity = overviewFieldsRepository.findByLabel(
        "Net Equity");
    netEquity.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.DEAL_KEY_FIGURES);
    netEquity.setVisibilityKey("dealCompanyDashboard.netEquity");
    overviewFieldsRepository.save(netEquity);

    OverviewFields revenue = overviewFieldsRepository.findByLabel(
        "Revenue");
    revenue.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.DEAL_KEY_FIGURES);
    revenue.setVisibilityKey("dealCompanyDashboard.revenue");
    revenue.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutDeal_revenue);
    overviewFieldsRepository.save(revenue);

    OverviewFields salaries = overviewFieldsRepository.findByLabel(
        "salaries");
    salaries.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.DEAL_KEY_FIGURES);
    salaries.setVisibilityKey("dealCompanyDashboard.salaries");
    salaries.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutDeal_salaries);

    overviewFieldsRepository.save(salaries);
  }

}
