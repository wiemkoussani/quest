package com.africinvest.migration.partitions.bloc73;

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

public class V1_358_0__initCustomTablesFormBuilderForStakeholderModule extends BaseJavaMigration {

  private final CustomFormModuleRepository customFormModuleRepository = SpringUtility.getBean(CustomFormModuleRepository.class);
  private final CustomFormRepository customFormRepository = SpringUtility.getBean(CustomFormRepository.class);

  private Map<CustomFormModulesEnum, List<CustomSection>> getCustomFormModulesEnumListMap() {
    CustomForm stakeholderCustomForm = getOrCreateCustomForm(SubModuleScopeEnum.STAKEHOLDER_PROFILE);

    List<CustomTabView> stakeholderTabViews = List.of(
        new CustomTabView("Stakeholders", 0, "Stakeholders", true, true, false, null, stakeholderCustomForm)
    );


    List<CustomSection> customStakeholderSections = List.of(
        new CustomSection("Stakeholders", "Stakeholders", true, false, false, 0, null, stakeholderTabViews)
    );

    return Map.of(
        CustomFormModulesEnum.STAKEHOLDER, customStakeholderSections
    );
  }

  private CustomForm getOrCreateCustomForm(SubModuleScopeEnum scope) {
    return customFormRepository.findFirstByEntityScope(scope).orElseGet(() -> {
      CustomForm newForm = new CustomForm();
      Date date = new Date();
      newForm.setParentModule(CustomFormModulesEnum.STAKEHOLDER);
      newForm.setCreatedAt(date);
      newForm.setUpdatedAt(date);
      return customFormRepository.save(newForm);
    });
  }

  @Override
  public void migrate(Context context) throws Exception {

    CustomFormModule existingCustomFormModule = customFormModuleRepository.findByModuleName(CustomFormModulesEnum.STAKEHOLDER);

    if (existingCustomFormModule == null) {
      Map<CustomFormModulesEnum, List<CustomSection>> customFormModulesEnumListMap = getCustomFormModulesEnumListMap();
      CustomFormModulesEnum moduleScopeEnum = CustomFormModulesEnum.STAKEHOLDER;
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
