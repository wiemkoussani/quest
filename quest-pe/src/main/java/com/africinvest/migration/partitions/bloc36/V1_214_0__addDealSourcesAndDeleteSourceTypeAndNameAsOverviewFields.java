package com.africinvest.migration.partitions.bloc36;

import com.africinvest.erp.domain.parameter.OverviewFields;
import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import com.africinvest.erp.repository.parameter.OverviewFieldsRepository;
import com.africinvest.migration.SpringUtility;
import java.util.Date;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_214_0__addDealSourcesAndDeleteSourceTypeAndNameAsOverviewFields extends BaseJavaMigration {


  private final OverviewFieldsRepository overviewFieldsRepository = SpringUtility.getBean(
      OverviewFieldsRepository.class);

  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    overviewFieldsRepository.deleteByLabel("Source Name");
    overviewFieldsRepository.deleteByLabel("Source Type");

    OverviewFields dealSources = new OverviewFields();
    dealSources.setLabel("Deal Sources");
    dealSources.setLastModification(new Date());
    dealSources.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutDeal_dealSources);

    overviewFieldsRepository.save(dealSources);
  }
}
