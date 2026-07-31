package com.africinvest.migration.partitions.bloc70;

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

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;

public class V1_345_0__initCustomTablesFormBuilderForDealModule extends BaseJavaMigration {

  private final CustomFormModuleRepository customFormModuleRepository = SpringUtility.getBean(CustomFormModuleRepository.class);
  private final CustomFormRepository customFormRepository = SpringUtility.getBean(CustomFormRepository.class);

  private Map<CustomFormModulesEnum, List<CustomSection>> getCustomFormModulesEnumListMap() {
    CustomForm dealOverviewCustomForm = getOrCreateCustomForm(SubModuleScopeEnum.DEAL_OVERVIEW);
    CustomForm keyFiguresCustomForm = getOrCreateCustomForm(SubModuleScopeEnum.KEY_FIGURES);
    CustomForm valuationAtEntryCustomForm = getOrCreateCustomForm(SubModuleScopeEnum.VALUATION_AT_ENTRY);
    CustomForm exitOutlookCustomForm = getOrCreateCustomForm(SubModuleScopeEnum.EXIT_OUTLOOK);


    List<CustomTabView> dealOverviewTabViews = Arrays.asList(
        new CustomTabView("Deal Profile", 0, "Deal Profile", true, false, false, null, dealOverviewCustomForm),
        new CustomTabView("Key Figures", 1, "key Figures", true, false, false, null, keyFiguresCustomForm),
        new CustomTabView("Valuation at entry", 2, "valuation at entry", true, false, false, null, valuationAtEntryCustomForm)
    );

    List<CustomTabView> exitTabViews = List.of(
        new CustomTabView("Exit", 0, "Exit Outlook", true, true, false, null, exitOutlookCustomForm)
    );
    List<CustomSection> customDealSections = Arrays.asList(
        new CustomSection("Overview", "Overview", true, false, true, 0, null, dealOverviewTabViews),
        new CustomSection("Exit", "Exit", false, false, false, 1, null, exitTabViews)
    );

    return Map.of(
        CustomFormModulesEnum.DEAL, customDealSections
    );
  }

  private CustomForm getOrCreateCustomForm(SubModuleScopeEnum scope) {
    return customFormRepository.findFirstByEntityScope(scope).orElseGet(() -> {
      CustomForm newForm = new CustomForm();
      Date date = new Date();
      newForm.setCreatedAt(date);
      newForm.setParentModule(CustomFormModulesEnum.DEAL);
      newForm.setUpdatedAt(date);
      return customFormRepository.save(newForm);
    });
  }

  @Override
  public void migrate(Context context) throws Exception {

    CustomFormModule existingCustomDealFormModule = customFormModuleRepository.findByModuleName(CustomFormModulesEnum.DEAL);

    if (existingCustomDealFormModule == null) {
      Map<CustomFormModulesEnum, List<CustomSection>> customFormModulesEnumListMap = getCustomFormModulesEnumListMap();
      CustomFormModulesEnum moduleScopeEnum = CustomFormModulesEnum.DEAL;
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
