package com.africinvest.migration.partitions.bloc4;

import com.africinvest.erp.domain.parameter.OverviewFields;
import com.africinvest.erp.repository.parameter.OverviewFieldsRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_48_1__setLabelKeyForSectorSGICS extends BaseJavaMigration {

  private final OverviewFieldsRepository overviewFieldsRepository = SpringUtility.getBean(
      OverviewFieldsRepository.class);

  @Override
  public void migrate(Context context) throws Exception {
    OverviewFields sectors = overviewFieldsRepository.findByLabel("Sector (GICS)");
    sectors.setLabelKey("DEAL.SECTORS");
    overviewFieldsRepository.save(sectors);
  }
}
