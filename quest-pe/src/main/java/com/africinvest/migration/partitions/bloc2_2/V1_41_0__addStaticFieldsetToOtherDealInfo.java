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

public class V1_41_0__addStaticFieldsetToOtherDealInfo extends BaseJavaMigration {

  private final CustomFieldSetRepository fieldSetRepository = SpringUtility.getBean(
      CustomFieldSetRepository.class);
  private final CustomFormRepository formRepository = SpringUtility.getBean(
      CustomFormRepository.class);


  @Override
  public void migrate(Context context) throws Exception {
    final CustomFieldset otherDealInfoFieldset = new CustomFieldset();
    otherDealInfoFieldset.setStaticFieldset(true);
    otherDealInfoFieldset.setHtmlId("Deal: OtherDealInfo");
    otherDealInfoFieldset.setFieldsetName("Other Deal Info");
    otherDealInfoFieldset.setFieldsetOrder(0);

    Optional<CustomForm> firstByEntityScope = formRepository.findFirstByEntityScope(
        SubModuleScopeEnum.OTHER_DEAL_INFO);
    if (firstByEntityScope.isPresent()) {
      otherDealInfoFieldset.setCustomForm(firstByEntityScope.get());
    } else {
      CustomForm newForm = new CustomForm();
      Date date = new Date();
      newForm.setCreatedAt(date);
      newForm.setEntityScope(SubModuleScopeEnum.OTHER_DEAL_INFO);
      newForm.setUpdatedAt(date);
      CustomForm savedForm = formRepository.save(newForm);
      otherDealInfoFieldset.setCustomForm(savedForm);
    }
    fieldSetRepository.save(otherDealInfoFieldset);

  }
}
