package com.africinvest.migration.partitions.bloc5_2;

import com.africinvest.erp.domain.formBuilder.CustomFieldset;
import com.africinvest.erp.repository.formBuilder.CustomFieldSetRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_54_0__updateOtherInfoStaticFieldsetToDynamic extends BaseJavaMigration {

  private final CustomFieldSetRepository fieldSetRepository = SpringUtility.getBean(
      CustomFieldSetRepository.class);


  @Override
  public void migrate(Context context) throws Exception {
    CustomFieldset customFieldset = fieldSetRepository
        .findFirstByHtmlId("Deal: OtherDealInfo")
        .orElse(null);

    if (customFieldset != null) {
      customFieldset.setStaticFieldset(false);
      fieldSetRepository.save(customFieldset);
    }
  }
}
