package com.africinvest.migration.partitions.bloc8;

import com.africinvest.erp.domain.parameter.OverviewFields;
import com.africinvest.erp.enumerations.OverviewFieldRelatedFieldSetEnum;
import com.africinvest.erp.repository.parameter.OverviewFieldsRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_86_0__changeCompanyDescriptionFieldset extends BaseJavaMigration {


  private final OverviewFieldsRepository overviewFieldsRepository = SpringUtility.getBean(
      OverviewFieldsRepository.class);

  @Override
  public void migrate(Context context) throws Exception {
    OverviewFields companyDescription = overviewFieldsRepository.findByLabel("Company Description");

    companyDescription.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.COMPANY_ACTIVITY);
    overviewFieldsRepository.save(companyDescription);
  }


}
