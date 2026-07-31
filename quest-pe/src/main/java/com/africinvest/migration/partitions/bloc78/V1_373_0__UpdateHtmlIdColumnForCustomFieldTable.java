package com.africinvest.migration.partitions.bloc78;

import com.africinvest.erp.domain.formBuilder.CustomField;
import com.africinvest.erp.repository.formBuilder.CustomFieldRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

public class V1_373_0__UpdateHtmlIdColumnForCustomFieldTable extends BaseJavaMigration {
  private final CustomFieldRepository customFieldRepository = SpringUtility.getBean(
      CustomFieldRepository.class);

  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    List<CustomField> customFields = customFieldRepository.findAll();
    customFields.forEach(customField -> {
      customField.setHtmlId(customField.getHtmlId() != null ? customField.getHtmlId() : UUID.randomUUID().toString());
    });
  }
}
