package com.africinvest.migration.partitions.bloc68;

import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import com.africinvest.erp.repository.parameter.OverviewFieldsRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.core.env.Environment;
import org.springframework.transaction.annotation.Transactional;

public class V1_339_0__setSectorTreeFieldMandatoryToFalse extends BaseJavaMigration {

  private final OverviewFieldsRepository overviewFieldsRepository = SpringUtility.getBean(OverviewFieldsRepository.class);

  private final Environment env = SpringUtility.getBean(Environment.class);


  @Transactional
  @Override
  public void migrate(Context context) throws Exception {
    /*** for iandp ***/
    if ("iandp".equals(env.getProperty("application.client"))) {
      overviewFieldsRepository.findAllByMandatoryFieldsEnum(MandatoryFieldsEnum.AboutCompany_treeSectors)
          .forEach(overviewFields ->
              overviewFields.getOverviewStatusConfigurations()
                  .forEach(overviewFieldsStatusConfiguration -> overviewFieldsStatusConfiguration.setMandatory(false))
          );
    }
  }
}
