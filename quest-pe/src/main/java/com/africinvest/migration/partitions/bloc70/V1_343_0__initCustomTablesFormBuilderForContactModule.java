package com.africinvest.migration.partitions.bloc70;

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

public class V1_343_0__initCustomTablesFormBuilderForContactModule extends BaseJavaMigration {

  private final CustomFormModuleRepository customFormModuleRepository = SpringUtility.getBean(CustomFormModuleRepository.class);
  private final CustomFormRepository customFormRepository = SpringUtility.getBean(CustomFormRepository.class);

  private final CustomFieldSetRepository fieldSetRepository = SpringUtility.getBean(
      CustomFieldSetRepository.class);

  private Map<CustomFormModulesEnum, List<CustomSection>> getCustomFormModulesEnumListMap() {
    CustomForm kycCustomForm = customFormRepository.findFirstByEntityScope(SubModuleScopeEnum.CONTACT_KYC).orElse(null);
    CustomForm contactProfileCustomForm = customFormRepository.findFirstByEntityScope(SubModuleScopeEnum.CONTACT_PROFILE).orElse(null);

    CustomFieldset contactAffiliationFieldset = fieldSetRepository.findFirstByHtmlId("Contact: Affiliation").orElse(null);

    CustomFieldset contactMainInformationFieldset = fieldSetRepository.findFirstByHtmlId("Contact: Information").orElse(null);

    CustomForm savedForm = null;
    if (contactProfileCustomForm != null &&
        new HashSet<>(contactProfileCustomForm.getFieldSets()).containsAll(Arrays.asList(contactAffiliationFieldset, contactMainInformationFieldset))) {
      CustomForm newForm = new CustomForm();
      Date date = new Date();
      newForm.setCreatedAt(date);
      newForm.setUpdatedAt(date);
      newForm.setParentModule(CustomFormModulesEnum.CONTACT);
      savedForm = customFormRepository.save(newForm);

      if (contactAffiliationFieldset != null) {
        contactAffiliationFieldset.setCustomForm(savedForm);
        fieldSetRepository.save(contactAffiliationFieldset);
      }
      if (contactMainInformationFieldset != null) {
        contactMainInformationFieldset.setCustomForm(savedForm);
        fieldSetRepository.save(contactMainInformationFieldset);
      }
    }


    List<CustomTabView> customContactProfileTabViews = Arrays.asList(
        new CustomTabView("main information", 0, "Main Information", true, false, false, null, savedForm),
        new CustomTabView("Contact Details", 1, "Contact Details", true, false, false, null, contactProfileCustomForm)
    );

    List<CustomTabView> customContactKycTabViews = List.of(
        new CustomTabView("Kyc", 0, "CONTACTS.CONTACT_KYC", true, true, false, null, kycCustomForm)
    );
    List<CustomSection> customContactSections = Arrays.asList(
        new CustomSection("profile", "CONTACTS.NEW_PROFILE", true, false, true, 0, null, customContactProfileTabViews),
        new CustomSection("kyc", "CONTACTS.CONTACTS_ITEMS.KYC", false, false, false, 1, null, customContactKycTabViews)
    );

    return Map.of(
        CustomFormModulesEnum.CONTACT, customContactSections
    );
  }

  @Override
  public void migrate(Context context) throws Exception {
    Map<CustomFormModulesEnum, List<CustomSection>> customFormModulesEnumListMap = getCustomFormModulesEnumListMap();

    CustomFormModule existingCustomContactFormModule = customFormModuleRepository.findByModuleName(CustomFormModulesEnum.CONTACT);

    if (existingCustomContactFormModule == null) {
      CustomFormModulesEnum moduleScopeEnum = CustomFormModulesEnum.CONTACT;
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
