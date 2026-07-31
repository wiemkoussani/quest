package com.africinvest.migration.partitions.bloc93;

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

public class V1_428_0__updateCustomTablesFormBuilderForDealModule extends BaseJavaMigration {

  private final CustomFormModuleRepository customFormModuleRepository = SpringUtility.getBean(CustomFormModuleRepository.class);

  private static Map<CustomFormModulesEnum, List<CustomSection>> getCustomFormModulesEnumListMap() {
    return Map.of(
        CustomFormModulesEnum.DEAL, List.of(
            new CustomSection("DEAL.DEAL_ITEMS.TEAM", "DEAL.DEAL_ITEMS.TEAM", false, false, false, 1, null, null),
            new CustomSection("DEAL.DEAL_ITEMS.ALERTS_AND_RECEIVABLES", "DEAL.DEAL_ITEMS.ALERTS_AND_RECEIVABLES", false, false, false, 2, null, null),
            new CustomSection("DEAL.DEAL_ITEMS.PROCESS", "DEAL.DEAL_ITEMS.PROCESS", false, false, false, 3, null, null),
            new CustomSection("DEAL.DEAL_ITEMS.FEES", "DEAL.DEAL_ITEMS.FEES", false, false, false, 4, null, null),
            new CustomSection("DEAL.DEAL_ITEMS.INSTRUMENTS", "DEAL.DEAL_ITEMS.INSTRUMENTS", false, false, false, 5, null, null),
            new CustomSection("DEAL.DEAL_ITEMS.INVESTMENT_AND_CASHFLOW", "DEAL.DEAL_ITEMS.INVESTMENT_AND_CASHFLOW", false, false, false, 6, null, null),
            new CustomSection("DEAL.DEAL_ITEMS.VALUATION", "DEAL.DEAL_ITEMS.VALUATION", false, false, false, 7, null, null),
            new CustomSection("DEAL.DEAL_ITEMS.POSITION", "DEAL.DEAL_ITEMS.POSITION", false, false, false, 8, null, null),
            new CustomSection("DEAL.DEAL_ITEMS.COMMITTEE", "DEAL.DEAL_ITEMS.COMMITTEE", false, false, false, 9, null, null),
            new CustomSection("DEAL.DEAL_ITEMS.FOLLOW_UP", "DEAL.DEAL_ITEMS.FOLLOW_UP", false, false, false, 10, null, null),
            new CustomSection("DEAL.DEAL_ITEMS.LOANS", "DEAL.DEAL_ITEMS.LOANS", false, false, false, 11, null, null),
            new CustomSection("DEAL.DEAL_ITEMS.METRICS", "DEAL.DEAL_ITEMS.METRICS", false, false, false, 13, null, null),
            new CustomSection("DEAL.DEAL_ITEMS.ESG", "DEAL.DEAL_ITEMS.ESG", false, false, false, 14, null, null),
            new CustomSection("DEAL.DEAL_ITEMS.VALUE_CREATION_PLAN", "DEAL.DEAL_ITEMS.VALUE_CREATION_PLAN", false, false, false, 15, null, null),
            new CustomSection("DEAL.DEAL_ITEMS.CHECKLIST", "DEAL.DEAL_ITEMS.CHECKLIST", false, false, false, 16, null, null),
            new CustomSection("DEAL.DEAL_ITEMS.ACCESS_RIGHTS", "DEAL.DEAL_ITEMS.ACCESS_RIGHTS", false, false, false, 18, null, null),
            new CustomSection("DEAL.DEAL_ITEMS.FORUM", "DEAL.DEAL_ITEMS.FORUM", false, false, false, 19, null, null)
        )
    );
  }

  @Override
  public void migrate(Context context) throws Exception {
    AtomicReference<Integer> index = new AtomicReference<>(0);
    CustomFormModule existingModule = customFormModuleRepository.findByModuleName(CustomFormModulesEnum.DEAL);
    if (existingModule == null) {
      return;
    }

    List<CustomSection> sections = getCustomFormModulesEnumListMap()
        .getOrDefault(CustomFormModulesEnum.DEAL, Collections.emptyList());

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
          customSection.setSectionName("DEAL.DEAL_ITEMS.PROFILE");
          customSection.setVisibilityKey("DEAL.DEAL_ITEMS.PROFILE");
        }
        if (customSection.getSectionName().equals("Exit")) {
          customSection.setSectionOrder(17);
          customSection.setSectionName("DEAL.DEAL_ITEMS.EXIT");
          customSection.setVisibilityKey("DEAL.DEAL_ITEMS.EXIT");
        }
        if (customSection.getSectionName().equals("Financials")) {
          customSection.setSectionOrder(12);
          customSection.setSectionName("DEAL.DEAL_ITEMS.FINANCIALS");
          customSection.setVisibilityKey("DEAL.DEAL_ITEMS.FINANCIALS");
        }
      } else {
        customSection.setSectionOrder(customSection.getSectionOrder() + index.get());
      }
    });

    customFormModuleRepository.save(existingModule);
  }
}