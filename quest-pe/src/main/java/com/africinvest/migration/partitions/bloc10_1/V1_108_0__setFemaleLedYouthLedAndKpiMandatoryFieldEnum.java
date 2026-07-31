package com.africinvest.migration.partitions.bloc10_1;

import com.africinvest.erp.domain.parameter.OverviewFields;
import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import com.africinvest.erp.repository.parameter.OverviewFieldsRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_108_0__setFemaleLedYouthLedAndKpiMandatoryFieldEnum extends
    BaseJavaMigration {


  private final OverviewFieldsRepository overviewFieldsRepository = SpringUtility.getBean(
      OverviewFieldsRepository.class);

  @Override
  public void migrate(Context context) throws Exception {
    OverviewFields femaleLed = overviewFieldsRepository.findByLabel(
        "Female Led");
    femaleLed.setMandatoryFieldsEnum(
        MandatoryFieldsEnum.AboutCompany_femaleLed);
    overviewFieldsRepository.save(femaleLed);

    OverviewFields youthLed = overviewFieldsRepository.findByLabel(
        "Youth Led");
    youthLed.setMandatoryFieldsEnum(
        MandatoryFieldsEnum.AboutCompany_youthLed);
    overviewFieldsRepository.save(youthLed);

    OverviewFields kpi = overviewFieldsRepository.findByLabel(
        "KPIs");
    kpi.setMandatoryFieldsEnum(
        MandatoryFieldsEnum.AboutDeal_kpis);
    overviewFieldsRepository.save(kpi);
  }

}
