package com.africinvest.migration.partitions.bloc6_2;

import com.africinvest.erp.domain.formBuilder.CustomFieldValue;
import com.africinvest.erp.repository.formBuilder.CustomFieldValueRepository;
import com.africinvest.migration.SpringUtility;
import java.util.Arrays;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_66_0__updateCustomFieldValueEntity extends BaseJavaMigration {

  private final CustomFieldValueRepository fieldValueRepository = SpringUtility.getBean(
      CustomFieldValueRepository.class);

  @Override
  public void migrate(Context context) throws Exception {
    List<CustomFieldValue> fieldValuesEntities = fieldValueRepository.findAll();
    for (CustomFieldValue value : fieldValuesEntities) {
      if (value.getValue() != null) {
        final List<String> selectedIds = Arrays.stream(value.getValue().split(",")).toList();
        value.getFieldValues().addAll(selectedIds);
        value.setValue(null);
      }
      if (value.getExtraValues().size() > 0) {
        value.getFieldValues().addAll(value.getExtraValues());
        value.getExtraValues().clear();
      }
    }
    fieldValueRepository.saveAll(fieldValuesEntities);

  }
}
