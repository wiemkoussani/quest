package com.africinvest.migration.partitions.bloc70;

import com.africinvest.erp.domain.formBuilder.CustomFieldset;
import com.africinvest.erp.domain.formBuilder.CustomForm;
import com.africinvest.erp.enumerations.CustomFormModulesEnum;
import com.africinvest.erp.enumerations.SubModuleScopeEnum;
import com.africinvest.erp.repository.formBuilder.CustomFieldSetRepository;
import com.africinvest.erp.repository.formBuilder.CustomFormRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import java.util.List;

public class V1_344_0__updateCustomFieldsetForDealOverviewForm extends BaseJavaMigration {
  private final CustomFormRepository customFormRepository = SpringUtility.getBean(CustomFormRepository.class);

  private final CustomFieldSetRepository fieldSetRepository = SpringUtility.getBean(
      CustomFieldSetRepository.class);

  @Override
  public void migrate(Context context) throws Exception {
    CustomForm otherDealInfoCustomForm = customFormRepository.findFirstByEntityScope(SubModuleScopeEnum.OTHER_DEAL_INFO).orElse(null);
    CustomForm dealOverviewCustomForm = customFormRepository.findFirstByEntityScope(SubModuleScopeEnum.DEAL_OVERVIEW).orElse(null);
    if (otherDealInfoCustomForm != null && dealOverviewCustomForm != null) {
      List<CustomFieldset> customFieldsetList = otherDealInfoCustomForm.getFieldSets();
      customFieldsetList.forEach(customFieldset -> customFieldset.setCustomForm(dealOverviewCustomForm));
      dealOverviewCustomForm.setParentModule(CustomFormModulesEnum.DEAL);
      fieldSetRepository.saveAll(customFieldsetList);
    }
  }
}
