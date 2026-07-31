package com.africinvest.migration.partitions.bloc73;

import com.africinvest.erp.domain.formBuilder.*;
import com.africinvest.erp.enumerations.CustomFormModulesEnum;
import com.africinvest.erp.enumerations.SubModuleScopeEnum;
import com.africinvest.erp.repository.formBuilder.CustomFieldSetRepository;
import com.africinvest.erp.repository.formBuilder.CustomFormModuleRepository;
import com.africinvest.erp.repository.formBuilder.CustomFormRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import java.util.*;
import java.util.stream.Collectors;

public class V1_356_0__initCustomTablesFormBuilderForFundModule extends BaseJavaMigration {

  private final CustomFormModuleRepository customFormModuleRepository = SpringUtility.getBean(CustomFormModuleRepository.class);
  private final CustomFormRepository customFormRepository = SpringUtility.getBean(CustomFormRepository.class);

  private final CustomFieldSetRepository fieldSetRepository = SpringUtility.getBean(
      CustomFieldSetRepository.class);

  private Map<CustomFormModulesEnum, List<CustomSection>> getCustomFormModulesEnumListMap() {
    CustomForm fundProfileCustomForm = customFormRepository.findFirstByEntityScope(SubModuleScopeEnum.FUND_PROFILE).orElse(null);
    List<CustomFieldset> fundFieldSets = Arrays.asList(
        fieldSetRepository.findFirstByHtmlId("Fund: Main Terms").orElse(null),
        fieldSetRepository.findFirstByHtmlId("Fund: Fees").orElse(null),
        fieldSetRepository.findFirstByHtmlId("Fund: Dates").orElse(null)
    );

    List<CustomForm> savedForms = new ArrayList<>();
    if (fundProfileCustomForm != null && new HashSet<>(fundProfileCustomForm.getFieldSets()).containsAll(fundFieldSets)) {
      for (CustomFieldset fundFieldSet : fundFieldSets) {
        CustomForm newForm = createAndSaveCustomForm();
        savedForms.add(newForm);

        if (fundFieldSet != null) {
          fundFieldSet.setCustomForm(newForm);
          fundFieldSet.setFieldsetOrder(0);
          fieldSetRepository.save(fundFieldSet);
        }
      }

      List<CustomFieldset> remainingFieldSets = fundProfileCustomForm.getFieldSets().stream()
          .filter(fieldSet -> !fundFieldSets.contains(fieldSet))
          .sorted(Comparator.comparingInt(CustomFieldset::getFieldsetOrder))
          .collect(Collectors.toList());

      int newOrder = 0;
      for (CustomFieldset remainingFieldSet : remainingFieldSets) {
        remainingFieldSet.setFieldsetOrder(newOrder++);
        fieldSetRepository.save(remainingFieldSet);
      }
    }


    List<CustomTabView> customFundProfileTabViews = createCustomTabViews(fundProfileCustomForm, savedForms);

    List<CustomSection> customFundSections = List.of(
        new CustomSection("Overview", "Overview", true, false, true, 0, null, customFundProfileTabViews)
    );

    return Map.of(CustomFormModulesEnum.FUND, customFundSections);
  }

  private CustomForm createAndSaveCustomForm() {
    CustomForm newForm = new CustomForm();
    Date currentDate = new Date();
    newForm.setCreatedAt(currentDate);
    newForm.setUpdatedAt(currentDate);
    newForm.setParentModule(CustomFormModulesEnum.FUND);
    return customFormRepository.save(newForm);
  }

  private List<CustomTabView> createCustomTabViews(CustomForm fundProfileCustomForm, List<CustomForm> savedForms) {
    return Arrays.asList(
        new CustomTabView("Fund Profile", 0, "Fund Profile", true, false, false, null, fundProfileCustomForm),
        new CustomTabView("Main Terms", 1, "Main Terms", true, false, false, null, !savedForms.isEmpty() ? savedForms.get(0) : null),
        new CustomTabView("Fees", 2, "Fees", true, false, false, null, savedForms.size() > 1 ? savedForms.get(1) : null),
        new CustomTabView("Dates", 3, "Dates", true, false, false, null, savedForms.size() > 2 ? savedForms.get(2) : null)
    );
  }


  @Override
  public void migrate(Context context) throws Exception {

    CustomFormModule existingCustomUndFormModule = customFormModuleRepository.findByModuleName(CustomFormModulesEnum.FUND);

    if (existingCustomUndFormModule == null) {
      Map<CustomFormModulesEnum, List<CustomSection>> customFormModulesEnumListMap = getCustomFormModulesEnumListMap();

      CustomFormModulesEnum moduleScopeEnum = CustomFormModulesEnum.FUND;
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
