package com.africinvest.migration.partitions.bloc5_2;

import com.africinvest.erp.domain.formBuilder.CustomFieldset;
import com.africinvest.erp.repository.formBuilder.CustomFieldSetRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_55_0__updateContactStaticFieldsets extends BaseJavaMigration {

  private final CustomFieldSetRepository fieldSetRepository = SpringUtility.getBean(
      CustomFieldSetRepository.class);


  @Override
  public void migrate(Context context) throws Exception {
    CustomFieldset contactDetails = fieldSetRepository.findFirstByHtmlId("Contact: Details")
        .orElse(null);

    if (contactDetails != null) {
      contactDetails.setHtmlId("Contact: Region");
      contactDetails.setFieldsetName("Region");
      fieldSetRepository.save(contactDetails);

      CustomFieldset emailFieldset = new CustomFieldset();
      emailFieldset.setStaticFieldset(true);
      emailFieldset.setFieldsetName("Email");
      emailFieldset.setFieldsetOrder(contactDetails.getFieldsetOrder() + 1);
      emailFieldset.setHtmlId("Contact: Email");
      emailFieldset.setCustomForm(contactDetails.getCustomForm());
      fieldSetRepository.save(emailFieldset);

      CustomFieldset phoneFieldset = new CustomFieldset();
      phoneFieldset.setStaticFieldset(true);
      phoneFieldset.setFieldsetName("Phone");
      phoneFieldset.setFieldsetOrder(contactDetails.getFieldsetOrder() + 2);
      phoneFieldset.setHtmlId("Contact: Phone");
      phoneFieldset.setCustomForm(contactDetails.getCustomForm());
      fieldSetRepository.save(phoneFieldset);
    }


  }
}
