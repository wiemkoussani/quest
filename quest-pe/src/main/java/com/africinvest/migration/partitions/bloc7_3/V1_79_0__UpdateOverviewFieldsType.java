package com.africinvest.migration.partitions.bloc7_3;

import com.africinvest.erp.domain.parameter.OverviewFields;
import com.africinvest.erp.enumerations.OverviewFieldRelatedFieldSetEnum;
import com.africinvest.erp.enumerations.OverviewFieldTypeEnum;
import com.africinvest.erp.repository.parameter.OverviewFieldsRepository;
import com.africinvest.migration.SpringUtility;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_79_0__UpdateOverviewFieldsType extends BaseJavaMigration {


  private final OverviewFieldsRepository overviewFieldsRepository = SpringUtility.getBean(
      OverviewFieldsRepository.class);


  @Override
  public void migrate(Context context) throws Exception {

    List<OverviewFields> overviewFields = overviewFieldsRepository.findAll();

    overviewFields.forEach(
        overviewField -> {

          if (OverviewFieldRelatedFieldSetEnum.DEAL_MAIN_TERMS
              .equals(overviewField.getRelatedFieldSetEnum())
              || OverviewFieldRelatedFieldSetEnum.MAIN_TERMS
              .equals(overviewField.getRelatedFieldSetEnum())) {
            overviewField.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.MAIN_TERMS);

            if (overviewField.getLabel().equals("Business Description")) {
              overviewField.setOverviewFieldType(OverviewFieldTypeEnum.SECONDARY);
            } else {
              overviewField.setOverviewFieldType(OverviewFieldTypeEnum.PRIMARY);
            }
          }
          if (!OverviewFieldRelatedFieldSetEnum.MAIN_TERMS
              .equals(overviewField.getRelatedFieldSetEnum())) {
            overviewField.setOverviewFieldType(OverviewFieldTypeEnum.ALL);
          }
        });

    overviewFieldsRepository.saveAll(overviewFields);


  }
}
