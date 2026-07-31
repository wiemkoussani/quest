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

public class V1_425_0__updateCustomTablesFormBuilderForFundModule extends BaseJavaMigration {

  private final CustomFormModuleRepository customFormModuleRepository = SpringUtility.getBean(CustomFormModuleRepository.class);

  private static Map<CustomFormModulesEnum, List<CustomSection>> getCustomFormModulesEnumListMap() {
    return Map.of(
        CustomFormModulesEnum.FUND, List.of(
            new CustomSection("FUND.FUND_ITEMS.TEAM", "FUND.FUND_ITEMS.TEAM", false, false, false, 1, null, null),
            new CustomSection("FUND.FUND_ITEMS.INVESTORS", "FUND.FUND_ITEMS.INVESTORS", false, false, false, 2, null, null),
            new CustomSection("FUND.FUND_ITEMS.VALUATION", "FUND.FUND_ITEMS.VALUATION", false, false, false, 3, null, null),
            new CustomSection("FUND.FUND_ITEMS.PORTFOLIO_MANAGEMENT", "FUND.FUND_ITEMS.PORTFOLIO_MANAGEMENT", false, false, false, 4, null, null),
            new CustomSection("FUND.FUND_ITEMS.FUND_RAISING_AND_ACTIVITIES", "FUND.FUND_ITEMS.FUND_RAISING_AND_ACTIVITIES", false, false, false, 5, null, null),
            new CustomSection("FUND.DOCUMENTS", "FUND.DOCUMENTS", false, false, false, 6, null, null),
            new CustomSection("FUND.FUND_ITEMS.ACCESS_RIGHTS", "FUND.FUND_ITEMS.ACCESS_RIGHTS", false, false, false, 7, null, null),
            new CustomSection("FUND.FUND_ITEMS.FINANCIAL_STATEMENTS", "FUND.FUND_ITEMS.FINANCIAL_STATEMENTS", false, false, false, 8, null, null),
            new CustomSection("CONTACTS.ALERTS", "CONTACTS.ALERTS", false, false, false, 9, null, null),
            new CustomSection("FUND.COMMITTEE", "FUND.COMMITTEE", false, false, false, 10, null, null),
            new CustomSection("FUND.FOLLOW_UP", "FUND.FOLLOW_UP", false, false, false, 11, null, null),
            new CustomSection("FUND.FUND.RELATIONS", "FUND.FUND.RELATIONS", false, false, false, 12, null, null),
            new CustomSection("FUND.FUND_ITEMS.FORUM", "FUND.FUND_ITEMS.FORUM", false, false, false, 13, null, null)
        )
    );
  }

  @Override
  public void migrate(Context context) throws Exception {
    AtomicReference<Integer> index = new AtomicReference<>(0);
    CustomFormModule existingModule = customFormModuleRepository.findByModuleName(CustomFormModulesEnum.FUND);
    if (existingModule == null) {
      return;
    }

    List<CustomSection> sections = getCustomFormModulesEnumListMap()
        .getOrDefault(CustomFormModulesEnum.FUND, Collections.emptyList());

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
        if (customSection.getSectionName().equals("Overview")) {
          customSection.setSectionOrder(0);
          customSection.setSectionName("FUND.FUND_ITEMS.PROFILE");
          customSection.setVisibilityKey("FUND.FUND_ITEMS.PROFILE");
        }
      } else {
        customSection.setSectionOrder(customSection.getSectionOrder() + index.get());
      }
    });

    customFormModuleRepository.save(existingModule);
  }
}