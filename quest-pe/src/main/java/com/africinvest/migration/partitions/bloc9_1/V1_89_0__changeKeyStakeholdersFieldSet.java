package com.africinvest.migration.partitions.bloc9_1;

import com.africinvest.erp.domain.parameter.OverviewFields;
import com.africinvest.erp.enumerations.OverviewFieldRelatedFieldSetEnum;
import com.africinvest.erp.enumerations.OverviewFieldTypeEnum;
import com.africinvest.erp.repository.parameter.OverviewFieldsRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_89_0__changeKeyStakeholdersFieldSet extends BaseJavaMigration {


  private final OverviewFieldsRepository overviewFieldsRepository = SpringUtility.getBean(
      OverviewFieldsRepository.class);


  @Override
  public void migrate(Context context) throws Exception {
    OverviewFields keyStakeholders = overviewFieldsRepository.findByLabel("key Stakeholders");

    keyStakeholders.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.MAIN_TERMS);
    keyStakeholders.setOverviewFieldType(OverviewFieldTypeEnum.SECONDARY);
    overviewFieldsRepository.save(keyStakeholders);
  }
}
