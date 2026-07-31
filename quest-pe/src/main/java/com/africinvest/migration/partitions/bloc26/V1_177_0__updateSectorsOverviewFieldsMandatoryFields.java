package com.africinvest.migration.partitions.bloc26;

import com.africinvest.erp.domain.parameter.OverviewFields;
import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import com.africinvest.erp.repository.parameter.OverviewFieldsRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.core.env.Environment;

public class V1_177_0__updateSectorsOverviewFieldsMandatoryFields extends
    BaseJavaMigration {


  private final OverviewFieldsRepository overviewFieldsRepository = SpringUtility.getBean(
      OverviewFieldsRepository.class);
  private final Environment env = SpringUtility.getBean(Environment.class);

  @Override
  public void migrate(Context context) throws Exception {
    /*** for iandp ***/

    if ("iandp".equals(env.getProperty("application.client"))) {

      OverviewFields treeSector = overviewFieldsRepository.findByLabel(
          "Sector (GICS)");
      treeSector.setMandatoryFieldsEnum(
          MandatoryFieldsEnum.AboutCompany_treeSectors);
      overviewFieldsRepository.save(treeSector);

      OverviewFields dropDownSector = overviewFieldsRepository.findByLabel(
          "Sector");
      dropDownSector.setMandatoryFieldsEnum(
          MandatoryFieldsEnum.AboutCompany_dropDownSectors);
      overviewFieldsRepository.save(dropDownSector);


    }
  }
}
