package com.africinvest.migration.partitions.bloc74;

import com.africinvest.erp.domain.formBuilder.CustomForm;
import com.africinvest.erp.domain.formBuilder.CustomFormModule;
import com.africinvest.erp.domain.formBuilder.CustomSection;
import com.africinvest.erp.domain.formBuilder.CustomTabView;
import com.africinvest.erp.enumerations.CustomFormModulesEnum;
import com.africinvest.erp.enumerations.SubModuleScopeEnum;
import com.africinvest.erp.repository.formBuilder.CustomFormModuleRepository;
import com.africinvest.erp.repository.formBuilder.CustomFormRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import java.util.Date;
import java.util.List;
import java.util.Map;

public class V1_361_0__initCustomTablesFormBuilderForInvestorModule extends BaseJavaMigration {

  private final CustomFormModuleRepository customFormModuleRepository = SpringUtility.getBean(CustomFormModuleRepository.class);
  private final CustomFormRepository customFormRepository = SpringUtility.getBean(CustomFormRepository.class);

  private Map<CustomFormModulesEnum, List<CustomSection>> getCustomFormModulesEnumListMap() {
    CustomForm investorProfileCustomForm = getOrCreateCustomForm(SubModuleScopeEnum.INVESTOR_PROFILE);
    CustomForm investorkycCustomForm = getOrCreateCustomForm(SubModuleScopeEnum.INVESTOR_KYC);


    List<CustomTabView> investorProfileTabViews = List.of(
        new CustomTabView("Investor Profile", 0, "Investor Profile", true, true, false, null, investorProfileCustomForm)
    );

    List<CustomTabView> investorkycTabViews = List.of(
        new CustomTabView("Kyc", 0, "Kyc", true, true, false, null, investorkycCustomForm)

    );


    List<CustomSection> investorSections = List.of(
        new CustomSection("main", "main", true, false, false, 0, null, investorProfileTabViews),
        new CustomSection("Kyc", "Kyc", true, false, false, 1, null, investorkycTabViews)
    );


    return Map.of(
        CustomFormModulesEnum.INVESTOR, investorSections
    );
  }

  private CustomForm getOrCreateCustomForm(SubModuleScopeEnum scope) {
    return customFormRepository.findFirstByEntityScope(scope).orElseGet(() -> {
      CustomForm newForm = new CustomForm();
      Date date = new Date();
      newForm.setParentModule(CustomFormModulesEnum.INVESTOR);
      newForm.setCreatedAt(date);
      newForm.setUpdatedAt(date);
      return customFormRepository.save(newForm);
    });
  }

  @Override
  public void migrate(Context context) throws Exception {

    CustomFormModule existingCustomFormModule = customFormModuleRepository.findByModuleName(CustomFormModulesEnum.INVESTOR);

    if (existingCustomFormModule == null) {
      Map<CustomFormModulesEnum, List<CustomSection>> customFormModulesEnumListMap = getCustomFormModulesEnumListMap();

      CustomFormModulesEnum moduleScopeEnum = CustomFormModulesEnum.INVESTOR;
      CustomFormModule customFormModule = new CustomFormModule(moduleScopeEnum, moduleScopeEnum.getVisibilityKey(), customFormModulesEnumListMap.get(moduleScopeEnum), moduleScopeEnum.getCanonicalName());
      List<CustomSection> sections = customFormModulesEnumListMap.get(moduleScopeEnum);

      if (sections != null) {
        sections.forEach(section -> {
          section.setCustomFormModule(customFormModule);
          List<CustomTabView> tabViews = section.getCustomTabViews();
          if (tabViews != null) {
            tabViews.forEach(tabView -> tabView.setCustomSection(section));
          }
        });
      }
      customFormModuleRepository.save(customFormModule);
    }
  }


}
