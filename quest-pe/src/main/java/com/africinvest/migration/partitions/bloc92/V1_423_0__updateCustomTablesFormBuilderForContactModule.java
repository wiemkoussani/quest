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

public class V1_423_0__updateCustomTablesFormBuilderForContactModule extends BaseJavaMigration {

  private final CustomFormModuleRepository customFormModuleRepository = SpringUtility.getBean(CustomFormModuleRepository.class);

  private static Map<CustomFormModulesEnum, List<CustomSection>> getCustomFormModulesEnumListMap() {
    return Map.of(
        CustomFormModulesEnum.CONTACT, List.of(
            new CustomSection("CONTACTS.CONTACTS_ITEMS.ACTIVITIES", "CONTACTS.CONTACTS_ITEMS.ACTIVITIES", false, false, false, 1, null, null),
            new CustomSection("CONTACTS.CONTACTS_ITEMS.CONTACT_FOLLOW_UP", "CONTACTS.CONTACTS_ITEMS.CONTACT_FOLLOW_UP", false, false, false, 2, null, null),
            new CustomSection("CONTACTS.CONTACTS_ITEMS.ALERTS_AND_REMINDERS", "CONTACTS.CONTACTS_ITEMS.ALERTS_AND_REMINDERS", false, false, false, 3, null, null),
            new CustomSection("CONTACTS.CONTACTS_ITEMS.DOCUMENTS", "CONTACTS.CONTACTS_ITEMS.DOCUMENTS", false, false, false, 4, null, null),
            new CustomSection("CONTACTS.CONTACTS_ITEMS.RELATIONS", "CONTACTS.CONTACTS_ITEMS.RELATIONS", false, false, false, 6, null, null),
            new CustomSection("GRANT.GRANT_INFO", "GRANT.GRANT_INFO", false, false, false, 7, null, null)
        )
    );
  }

  @Override
  public void migrate(Context context) throws Exception {
    AtomicReference<Integer> index = new AtomicReference<>(0);
    CustomFormModule existingModule = customFormModuleRepository.findByModuleName(CustomFormModulesEnum.CONTACT);
    if (existingModule == null) {
      return;
    }

    List<CustomSection> sections = getCustomFormModulesEnumListMap()
        .getOrDefault(CustomFormModulesEnum.CONTACT, Collections.emptyList());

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
        switch (customSection.getSectionName()) {
          case "profile", "kyc" -> {
            if ("kyc".equals(customSection.getSectionName())) {
              customSection.setSectionOrder(5);
              customSection.setIsEnabled(true);
            }
            customSection.setSectionName(customSection.getVisibilityKey());
          }
        }
      } else {
        customSection.setSectionOrder(customSection.getSectionOrder() + index.get());
      }
    });

    customFormModuleRepository.save(existingModule);
  }
}