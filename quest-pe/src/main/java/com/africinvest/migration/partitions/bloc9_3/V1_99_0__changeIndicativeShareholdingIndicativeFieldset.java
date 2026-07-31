package com.africinvest.migration.partitions.bloc9_3;

import com.africinvest.erp.domain.parameter.OverviewFields;
import com.africinvest.erp.enumerations.OverviewFieldRelatedFieldSetEnum;
import com.africinvest.erp.enumerations.OverviewFieldTypeEnum;
import com.africinvest.erp.repository.parameter.OverviewFieldsRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_99_0__changeIndicativeShareholdingIndicativeFieldset extends BaseJavaMigration {


  private final OverviewFieldsRepository overviewFieldsRepository = SpringUtility.getBean(
      OverviewFieldsRepository.class);


  @Override
  public void migrate(Context context) throws Exception {
    OverviewFields indicativeShareholding = overviewFieldsRepository.findByLabel(
        "Indicative Shareholding");

    indicativeShareholding.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.MAIN_TERMS);
    indicativeShareholding.setOverviewFieldType(OverviewFieldTypeEnum.SECONDARY);
    overviewFieldsRepository.save(indicativeShareholding);
  }
}
