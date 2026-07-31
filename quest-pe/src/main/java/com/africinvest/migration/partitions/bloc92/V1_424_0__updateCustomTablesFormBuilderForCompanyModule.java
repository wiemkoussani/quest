package com.africinvest.migration.partitions.bloc92;

import com.africinvest.erp.domain.formBuilder.CustomFormModule;
import com.africinvest.erp.domain.formBuilder.CustomSection;
import com.africinvest.erp.enumerations.CustomFormModulesEnum;
import com.africinvest.erp.repository.formBuilder.CustomFormModuleRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

public class V1_424_0__updateCustomTablesFormBuilderForCompanyModule extends BaseJavaMigration {

  private final CustomFormModuleRepository customFormModuleRepository = SpringUtility.getBean(CustomFormModuleRepository.class);

  private static Map<CustomFormModulesEnum, List<CustomSection>> getCustomFormModulesEnumListMap() {
    return Map.of(
        CustomFormModulesEnum.COMPANY, List.of(
            new CustomSection("COMPANY.COMPANY_ITEMS.ALERTS_AND_RECEIVABLES", "COMPANY.COMPANY_ITEMS.ALERTS_AND_RECEIVABLES", false, false, false, 1, null, null),
            new CustomSection("COMPANY.COMPANY_ITEMS.FINANCIALS", "COMPANY.COMPANY_ITEMS.FINANCIALS", false, false, false, 2, null, null),
            new CustomSection("COMPANY.COMPANY_ITEMS.ESG", "COMPANY.COMPANY_ITEMS.ESG", false, false, false, 3, null, null),
            new CustomSection("COMPANY.COMPANY_ITEMS.ACCESS_RIGHTS", "COMPANY.COMPANY_ITEMS.ACCESS_RIGHTS", false, false, false, 4, null, null),
            new CustomSection("COMPANY.COMPANY_ITEMS.COMMITTEE", "COMPANY.COMPANY_ITEMS.COMMITTEE", false, false, false, 5, null, null),
            new CustomSection("COMPANY.COMPANY_ITEMS.FOLLOW_UP", "COMPANY.COMPANY_ITEMS.FOLLOW_UP", false, false, false, 6, null, null),
            new CustomSection("COMPANY.COMPANY_ITEMS.RELATIONS", "COMPANY.COMPANY_ITEMS.RELATIONS", false, false, false, 7, null, null)
        )
    );
  }

  @Override
  public void migrate(Context context) throws Exception {
    AtomicReference<Integer> index = new AtomicReference<>(0);
    CustomFormModule existingModule = customFormModuleRepository.findByModuleName(CustomFormModulesEnum.COMPANY);
    if (existingModule == null) {
      return;
    }

    List<CustomSection> sections = getCustomFormModulesEnumListMap()
        .getOrDefault(CustomFormModulesEnum.COMPANY, Collections.emptyList());

    sections.forEach(section -> {
      boolean sectionExists = existingModule.getCustomSections().stream()
          .anyMatch(existingSection -> existingSection.getSectionName().equals(section.getSectionName()));

      if (!sectionExists) {
        index.getAndSet(index.get() + 1);
        section.setCustomFormModule(existingModule);
        if (section.getCustomTabViews() != null) {
          section.getCustomTabViews().forEach(tabView -> tabView.setCustomSection(section));
        }
        existingModule.getCustomSections().add(section);
      }
    });

    existingModule.getCustomSections().forEach(customSection -> {
      if (!Boolean.TRUE.equals(customSection.getIsDynamicSection())) {
        if (customSection.getSectionName().equals("About Company")) {
          customSection.setSectionOrder(0);
          customSection.setSectionName("COMPANY.COMPANY_ITEMS.PROFILE");
          customSection.setVisibilityKey("COMPANY.COMPANY_ITEMS.PROFILE");
        }
      } else {
        customSection.setSectionOrder(customSection.getSectionOrder() + index.get());
      }
    });

    customFormModuleRepository.save(existingModule);
  }
}