package com.africinvest.migration.partitions.bloc24;

import com.africinvest.erp.domain.parameter.OverviewFields;
import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import com.africinvest.erp.enumerations.OverviewFieldRelatedFieldSetEnum;
import com.africinvest.erp.repository.parameter.OverviewFieldsRepository;
import com.africinvest.migration.SpringUtility;
import java.util.Date;
import jakarta.transaction.Transactional;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_168_0__addExchangeRateToOverview extends
    BaseJavaMigration {


  private final OverviewFieldsRepository overviewFieldsRepository = SpringUtility.getBean(
      OverviewFieldsRepository.class);


  @Transactional
  @Override
  public void migrate(Context context) throws Exception {
    OverviewFields overviewFields = new OverviewFields();
    overviewFields.setLabel("Exchange Rate");
    overviewFields.setLabelKey("DEAL.EXCHANGE_RATE");
    overviewFields.setLastModification(new Date());
    overviewFields.setRelatedFieldSetEnum(
        OverviewFieldRelatedFieldSetEnum.DEAL_PROFILE);
    overviewFields.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutDeal_exchangeRate);

    overviewFieldsRepository.save(overviewFields);

  }
}