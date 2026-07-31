package com.africinvest.migration.partitions.bloc71;

import com.africinvest.erp.domain.formBuilder.CustomFormModule;
import com.africinvest.erp.domain.formBuilder.CustomSection;
import com.africinvest.erp.enumerations.CustomFormModulesEnum;
import com.africinvest.erp.repository.formBuilder.CustomFormModuleRepository;
import com.africinvest.erp.repository.formBuilder.CustomSectionRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_350_0__addFinancialsSectionForDealModule extends BaseJavaMigration {

  private final CustomFormModuleRepository customFormModuleRepository = SpringUtility.getBean(CustomFormModuleRepository.class);
  private final CustomSectionRepository customSectionRepository = SpringUtility.getBean(CustomSectionRepository.class);

  @Override
  public void migrate(Context context) throws Exception {
    CustomFormModule dealModule = customFormModuleRepository.findByModuleName(CustomFormModulesEnum.DEAL);

    if (dealModule != null) {
      CustomSection existingFinancialsSection = customSectionRepository.findByCustomFormModuleAndSectionName(dealModule, "Financials");

      if (existingFinancialsSection == null) {
        CustomSection financialsSection = new CustomSection("Financials", "Financials", true, false, true, 1, null, null);
        financialsSection.setCustomFormModule(dealModule);
        customSectionRepository.save(financialsSection);

        CustomSection exitSection = customSectionRepository.findByCustomFormModuleAndSectionName(dealModule, "Exit");
        if (exitSection != null) {
          exitSection.setSectionOrder(2);
          customSectionRepository.save(exitSection);
        }
      }
    }
  }
}