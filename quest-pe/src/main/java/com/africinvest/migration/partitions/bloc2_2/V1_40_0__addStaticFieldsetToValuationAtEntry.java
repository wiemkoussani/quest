package com.africinvest.migration.partitions.bloc2_2;

import com.africinvest.erp.domain.formBuilder.CustomFieldset;
import com.africinvest.erp.domain.formBuilder.CustomForm;
import com.africinvest.erp.enumerations.SubModuleScopeEnum;
import com.africinvest.erp.repository.formBuilder.CustomFieldSetRepository;
import com.africinvest.erp.repository.formBuilder.CustomFormRepository;
import com.africinvest.migration.SpringUtility;
import java.util.Date;
import java.util.Optional;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_40_0__addStaticFieldsetToValuationAtEntry extends BaseJavaMigration {

  private final CustomFieldSetRepository fieldSetRepository = SpringUtility.getBean(
      CustomFieldSetRepository.class);
  private final CustomFormRepository formRepository = SpringUtility.getBean(
      CustomFormRepository.class);


  @Override
  public void migrate(Context context) throws Exception {
    final CustomFieldset valuationAtEntryFielset = new CustomFieldset();
    valuationAtEntryFielset.setStaticFieldset(true);
    valuationAtEntryFielset.setHtmlId("Deal: valuationAtEntry");
    valuationAtEntryFielset.setFieldsetName("Valuation at Entry");
    valuationAtEntryFielset.setFieldsetOrder(0);

    Optional<CustomForm> firstByEntityScope = formRepository.findFirstByEntityScope(
        SubModuleScopeEnum.VALUATION_AT_ENTRY);
    if (firstByEntityScope.isPresent()) {
      valuationAtEntryFielset.setCustomForm(firstByEntityScope.get());
    } else {
      CustomForm newForm = new CustomForm();
      Date date = new Date();
      newForm.setCreatedAt(date);
      newForm.setEntityScope(SubModuleScopeEnum.VALUATION_AT_ENTRY);
      newForm.setUpdatedAt(date);
      CustomForm savedForm = formRepository.save(newForm);
      valuationAtEntryFielset.setCustomForm(savedForm);
    }
    fieldSetRepository.save(valuationAtEntryFielset);

  }
}
