package com.africinvest.migration.partitions.bloc7_3;

import com.africinvest.erp.domain.parameter.OverviewFields;
import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import com.africinvest.erp.repository.parameter.OverviewFieldsRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_80_0__UpdateOperationTypeMandatoryFieldEnum extends BaseJavaMigration {


  private final OverviewFieldsRepository overviewFieldsRepository = SpringUtility.getBean(
      OverviewFieldsRepository.class);


  @Override
  public void migrate(Context context) throws Exception {
    OverviewFields operationType = overviewFieldsRepository.findByLabel("Operation Type");
    operationType.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutDeal_operationType);
    overviewFieldsRepository.save(operationType);

  }
}
