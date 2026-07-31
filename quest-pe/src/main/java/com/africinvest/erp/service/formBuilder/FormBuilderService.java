package com.africinvest.erp.service.formBuilder;

import com.africinvest.erp.dto.configuration.FieldConfigurationShortcutDto;
import com.africinvest.erp.dto.formBuilder.*;
import com.africinvest.erp.enumerations.CustomFormModulesEnum;
import com.africinvest.erp.enumerations.SubModuleScopeEnum;
import java.util.List;

public interface FormBuilderService {

  CustomFormDto getCustomFormById(Long formID);

  CustomFormDto getCustomFormByEntityScope(SubModuleScopeEnum scope);

  CustomFormDto getCustomFormByEntityScope(SubModuleScopeEnum scope, Long entityId);

  CustomFormDto manageCustomForm(CustomFormDto customFormDto);

  CustomFieldSetDto saveFieldset(SubModuleScopeEnum scope, CustomFieldSetDto fieldSetDto);

  boolean fieldsetExistByNameInParentForm(String fieldsetName, CustomFormDto customFormDto);

  boolean fieldsetExistByHtmlId(String htmlId);

  void deleteFieldById(Long fieldId);

  void deleteFieldsetById(Long fieldsetId);

  void deleteOptionById(List<Long> idsList);

  List<ModuleScope> getModules();

  List<CustomFormModuleDto> getCustomFormModules();

  List<CustomTabViewDto> getCustomTabViewsBySectionId(Long customSectionId);

  List<CustomSectionDto> getCustomSectionsByModuleId(Long customFormModuleId);


  List<CustomFieldDto> getCustomFieldsByRelatedOverviewIds(List<Long> overviewIdsList);

  CustomFormDto filterCustomFormByCheckedMandatoryOverviewIds(List<Long> overviewIdsList,
      SubModuleScopeEnum scope);

  CustomFormDto filterCustomFormByVisibleOverviews(
      List<FieldConfigurationShortcutDto> overviewsConfigs,
      SubModuleScopeEnum scope,
      Long entityId
  );

  CustomFormDto filterCustomFormByVisibleOverviewsAndCustomTabViewId(
      List<FieldConfigurationShortcutDto> overviewsConfigs,
      Long customTabView,
      Long entityId
  );

  CustomFormDto filterCustomFormByVisibleAboutCompany(
      List<FieldConfigurationShortcutDto> overviewsConfigs,
      SubModuleScopeEnum scope,
      Long entityId
  );


  CustomFormDto getCustomFormByTabViewId(Long tabViewId, Long entityId);

  CustomTabViewDto addNewCustomTabView(Long customSectionId, CustomTabViewDto customTabViewDto);

  CustomTabViewDto updateCustomTabView(CustomTabViewDto customTabViewDto);

  void deleteTabView(Long tabViewId);

  void deleteCustomSection(Long customSectionId);

  CustomFormModuleDetailsDto getCustomFormModuleDetailsByName(CustomFormModulesEnum moduleName);

  List<CustomFormModuleDetailsDto> getCustomFormModuleDetailsByModuleNameList(List<CustomFormModulesEnum> moduleNameList);

  CustomTabViewValuesDto saveCustomTabViewValues(CustomTabViewValuesDto customTabViewValuesDto) throws ClassNotFoundException;

  CustomSectionDto updateCustomSection(Long customFormModuleId, CustomSectionDto customSectionDto);

  List<CustomFieldDto> getCustomFieldsByParentModuleAndSectionNameList(CustomFormModulesEnum customFormModule,
      List<String> sectionNameList);

  List<CustomFieldDto> getCustomFieldsByParentModuleAndSectionNameAndTabViewName(CustomFormModulesEnum customFormModule,
      String customSectionName, String customTabViewName);


  List<CustomFieldDto> getCustomFieldsByDealProfileTabAndDynamicTabs();
}
