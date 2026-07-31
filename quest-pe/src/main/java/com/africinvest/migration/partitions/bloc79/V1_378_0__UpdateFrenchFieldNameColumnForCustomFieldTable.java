package com.africinvest.migration.partitions.bloc79;

import com.africinvest.erp.domain.formBuilder.CustomField;
import com.africinvest.erp.repository.formBuilder.CustomFieldRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public class V1_378_0__UpdateFrenchFieldNameColumnForCustomFieldTable extends BaseJavaMigration {
  private final CustomFieldRepository customFieldRepository = SpringUtility.getBean(
      CustomFieldRepository.class);

  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    List<CustomField> customFields = customFieldRepository.findAll();
    customFields.forEach(customField -> {
      customField.setFrenchFieldName(customField.getFrenchFieldName() != null ? customField.getFrenchFieldName() : customField.getFieldName());
    });
  }
}
