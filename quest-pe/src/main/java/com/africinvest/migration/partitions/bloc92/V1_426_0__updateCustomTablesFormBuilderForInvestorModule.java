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

public class V1_426_0__updateCustomTablesFormBuilderForInvestorModule extends BaseJavaMigration {

  private final CustomFormModuleRepository customFormModuleRepository = SpringUtility.getBean(CustomFormModuleRepository.class);

  private static Map<CustomFormModulesEnum, List<CustomSection>> getCustomFormModulesEnumListMap() {
    return Map.of(
        CustomFormModulesEnum.INVESTOR, List.of(
            new CustomSection("INVESTORS.PROFILE", "INVESTORS.PROFILE", false, false, false, 2, null, null),
            new CustomSection("INVESTORS.ALERTS_AND_REMINDERS", "INVESTORS.ALERTS_AND_REMINDERS", false, false, false, 3, null, null),
            new CustomSection("INVESTORS.FUNDS", "INVESTORS.FUNDS", false, false, false, 4, null, null),
            new CustomSection("INVESTORS.BANK_ACCOUNTS", "INVESTORS.BANK_ACCOUNTS", false, false, false, 5, null, null),
            new CustomSection("INVESTORS.VEHICLES", "INVESTORS.VEHICLES", false, false, false, 6, null, null),
            new CustomSection("INVESTORS.FUND_RAISING", "INVESTORS.FUND_RAISING", false, false, false, 7, null, null),
            new CustomSection("DEAL.DEAL_ITEMS.KEY_CONTACT", "DEAL.DEAL_ITEMS.KEY_CONTACT", false, false, false, 8, null, null),
            new CustomSection("INVESTORS.ACTIVITIES", "INVESTORS.ACTIVITIES", false, false, false, 9, null, null),
            new CustomSection("INVESTORS.FOLLOW_UP", "INVESTORS.FOLLOW_UP", false, false, false, 10, null, null),
            new CustomSection("INVESTORS.RELATIONS", "INVESTORS.RELATIONS", false, false, false, 11, null, null),
            new CustomSection("INVESTORS.ACCESS_RIGHTS", "INVESTORS.ACCESS_RIGHTS", false, false, false, 12, null, null),
            new CustomSection("INVESTORS.CHAT", "INVESTORS.CHAT", false, false, false, 13, null, null)
        )
    );
  }

  @Override
  public void migrate(Context context) throws Exception {
    AtomicReference<Integer> index = new AtomicReference<>(0);
    CustomFormModule existingModule = customFormModuleRepository.findByModuleName(CustomFormModulesEnum.INVESTOR);
    if (existingModule == null) {
      return;
    }

    List<CustomSection> sections = getCustomFormModulesEnumListMap()
        .getOrDefault(CustomFormModulesEnum.INVESTOR, Collections.emptyList());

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
        if (customSection.getSectionName().equals("main")) {
          customSection.setSectionOrder(0);
          customSection.setSectionName("INVESTORS.PROFILE_ITEMS.MAIN");
          customSection.setVisibilityKey("INVESTORS.PROFILE_ITEMS.MAIN");
        }
        if (customSection.getSectionName().equals("Kyc")) {
          customSection.setSectionOrder(1);
          customSection.setSectionName("INVESTORS.PROFILE_ITEMS.KYC");
          customSection.setVisibilityKey("INVESTORS.PROFILE_ITEMS.KYC");
        }
      } else {
        customSection.setSectionOrder(customSection.getSectionOrder() + index.get());
      }
    });

    customFormModuleRepository.save(existingModule);
  }
}