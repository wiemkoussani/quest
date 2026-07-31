package com.africinvest.migration.partitions.bloc2_1;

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

public class V1_37_0__addStaticFieldsetToKeyFigures extends BaseJavaMigration {

  private final CustomFieldSetRepository fieldSetRepository = SpringUtility.getBean(
      CustomFieldSetRepository.class);
  private final CustomFormRepository formRepository = SpringUtility.getBean(
      CustomFormRepository.class);

  @Override
  public void migrate(Context context) throws Exception {
    final CustomFieldset keyFiguresFieldset = new CustomFieldset();
    keyFiguresFieldset.setStaticFieldset(true);
    keyFiguresFieldset.setHtmlId("Deal: keyFigures");
    keyFiguresFieldset.setFieldsetName("Key figures");
    keyFiguresFieldset.setFieldsetOrder(0);

    Optional<CustomForm> firstByEntityScope = formRepository.findFirstByEntityScope(
        SubModuleScopeEnum.KEY_FIGURES);
    if (firstByEntityScope.isPresent()) {
      keyFiguresFieldset.setCustomForm(firstByEntityScope.get());

    } else {
      CustomForm newForm = new CustomForm();
      Date date = new Date();
      newForm.setCreatedAt(date);
      newForm.setEntityScope(SubModuleScopeEnum.KEY_FIGURES);
      newForm.setUpdatedAt(date);
      CustomForm savedForm = formRepository.save(newForm);
      keyFiguresFieldset.setCustomForm(savedForm);
    }
    fieldSetRepository.save(keyFiguresFieldset);

  }
}
