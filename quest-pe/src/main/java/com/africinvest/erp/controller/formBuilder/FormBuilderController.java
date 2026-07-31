package com.africinvest.erp.controller.formBuilder;

import com.africinvest.erp.dto.configuration.FieldConfigurationShortcutDto;
import com.africinvest.erp.dto.deal.overview.DealOverviewsCustomFormDtos;
import com.africinvest.erp.dto.formBuilder.*;
import com.africinvest.erp.dto.importExcel.ImportTypeEnum;
import com.africinvest.erp.enumerations.CustomFormModulesEnum;
import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import com.africinvest.erp.enumerations.SubModuleScopeEnum;
import com.africinvest.erp.service.formBuilder.FormBuilderService;
import com.africinvest.erp.service.formBuilder.IDealFormBuilderService;
import com.africinvest.erp.service.formBuilder.IFormBuilderVisibilityService;
import com.africinvest.erp.service.impl.exportExcelCSV.TemplateGenerationServiceImpl;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/form-builder")
public class FormBuilderController {

  private final FormBuilderService formBuilderService;
  private final TemplateGenerationServiceImpl templateGenerationService;
  private final IDealFormBuilderService dealFormBuilderService;
  private final IFormBuilderVisibilityService formBuilderVisibilityService;


  @GetMapping(value = "/forms/{formId}")
  public ResponseEntity<CustomFormDto> getCustomForm(@PathVariable Long formId) {
    return new ResponseEntity<>(
        formBuilderService.getCustomFormById(formId), HttpStatus.OK);
  }

  @GetMapping(value = "/forms/scope/{scope}")
  public ResponseEntity<CustomFormDto> getCustomFormByEntityScope(
      @PathVariable SubModuleScopeEnum scope,
      @RequestParam(name = "entityId") Long entityId) {

    CustomFormDto customForm = formBuilderService.getCustomFormByEntityScope(scope, entityId);
    if (customForm == null) {
      return new ResponseEntity<>(new CustomFormDto(), HttpStatus.NOT_FOUND);
    }
    return new ResponseEntity<>(customForm, HttpStatus.OK);
  }

  @GetMapping(value = "/forms/tab-view/{tabViewId}")
  public ResponseEntity<CustomFormDto> getCustomFormByEntityScope(
      @PathVariable Long tabViewId,
      @RequestParam(name = "entityId") Long entityId) {

    CustomFormDto customForm = formBuilderService.getCustomFormByTabViewId(tabViewId, entityId);
    if (customForm == null) {
      return new ResponseEntity<>(new CustomFormDto(), HttpStatus.NOT_FOUND);
    }
    return new ResponseEntity<>(customForm, HttpStatus.OK);
  }

  @GetMapping(value = "/forms/deal/scopes")
  public ResponseEntity<List<CustomFormDto>> getCustomFormByDealScopes(@RequestParam(name = "entityId") Long entityId) {

    List<CustomFormDto> customFormDtoList = dealFormBuilderService.getCustomFormByDealScopes(entityId);
    if (customFormDtoList == null) {
      return new ResponseEntity<>(new ArrayList<>(), HttpStatus.NOT_FOUND);
    }
    return new ResponseEntity<>(customFormDtoList, HttpStatus.OK);
  }

  @GetMapping(value = "/forms/deal-overviews")
  public ResponseEntity<List<CustomFormDto>> getDealOverviewCustomForms(@RequestParam(name = "entityId") Long entityId) {

    List<CustomFormDto> customFormDtoList = dealFormBuilderService.getDealOverviewCustomForms(entityId);
    if (customFormDtoList == null) {
      return new ResponseEntity<>(new ArrayList<>(), HttpStatus.NOT_FOUND);
    }
    return new ResponseEntity<>(customFormDtoList, HttpStatus.OK);
  }

  @PostMapping(value = "/forms/scope/{scope}/updated-visibility-map")
  public ResponseEntity<CustomFormVisibilityMapDto> getUpdatedCustomFormVisibilityMap(
      @PathVariable SubModuleScopeEnum scope, @RequestBody Object change) { //TODO: to be removed
    CustomFormVisibilityMapDto customFormVisibilityMapDto =
        formBuilderVisibilityService.getCustomFormVisibilityMapDto(scope, change);

    return new ResponseEntity<>(customFormVisibilityMapDto, HttpStatus.OK);
  }

  @PostMapping(value = "/forms/tab-view/{tabViewId}/updated-visibility-map")
  public ResponseEntity<CustomFormVisibilityMapDto> getUpdatedCustomFormVisibilityMapByCustomTabView(
      @PathVariable Long tabViewId, @RequestBody Object change) {
    CustomFormVisibilityMapDto customFormVisibilityMapDto =
        formBuilderVisibilityService.getCustomFormVisibilityMapDtoByCustomTabView(tabViewId, change);

    return new ResponseEntity<>(customFormVisibilityMapDto, HttpStatus.OK);
  }

  @GetMapping(value = "/forms/module/{module}")
  public ResponseEntity<List<CustomFieldDto>> getCustomFieldsByEntityModule(@PathVariable ImportTypeEnum module) {
    List<CustomFieldDto> customFields = templateGenerationService.getCustomFieldsByImportType(module);
    return new ResponseEntity<>(customFields, HttpStatus.OK);
  }

  @PostMapping()
  public ResponseEntity<CustomFormDto> manageCustomForm(@RequestBody CustomFormDto customFormDto) {
    ResponseEntity<CustomFormDto> responseEntity = new ResponseEntity<>(
        HttpStatus.BAD_REQUEST);
    if (customFormDto != null) {
      responseEntity = new ResponseEntity<>(
          formBuilderService.manageCustomForm(customFormDto), HttpStatus.CREATED);
    }
    return responseEntity;
  }

  @PostMapping(value = "/forms/scope/{scope}/fieldsets")
  public ResponseEntity saveFieldset(@PathVariable SubModuleScopeEnum scope,
      @RequestBody CustomFieldSetDto fieldSetDto) {
    ResponseEntity<CustomFieldSetDto> responseEntity = new ResponseEntity<>(
        HttpStatus.BAD_REQUEST);
    if (fieldSetDto != null) {
      CustomFormDto customForm = formBuilderService.getCustomFormByEntityScope(scope);
      //Check if scope doesn't exist
      if (customForm == null) {
        return ResponseEntity
            .status(HttpStatus.NOT_FOUND)
            .body("The scope: " + scope + " was not found");
      }

      if (fieldSetDto.getId() == null) {
        //Check if name exists
        boolean existByName = formBuilderService.fieldsetExistByNameInParentForm(
            fieldSetDto.getFieldsetName(), customForm);
        if (existByName) {
          return ResponseEntity
              .status(HttpStatus.FOUND)
              .body("A fieldset with this name already exists in this Form!");
        }

        //Check if htmlId exists
        boolean existByHtmlId = formBuilderService.fieldsetExistByHtmlId(fieldSetDto.getHtmlId());
        if (existByHtmlId) {
          return ResponseEntity
              .status(HttpStatus.FOUND)
              .body("A fieldset with this html id already exists!");
        }
      }

      responseEntity = new ResponseEntity<>(
          formBuilderService.saveFieldset(scope, fieldSetDto), HttpStatus.CREATED);
    }
    return responseEntity;
  }

  @DeleteMapping(value = "/fieldsets/{fieldsetId}")
  public ResponseEntity<Void> deleteFieldSetById(@PathVariable Long fieldsetId) {
    this.formBuilderService.deleteFieldsetById(fieldsetId);
    return new ResponseEntity<>(HttpStatus.OK);
  }

  @DeleteMapping(value = "/fields/{fieldId}")
  public ResponseEntity<Void> deleteFieldById(@PathVariable Long fieldId) {
    this.formBuilderService.deleteFieldById(fieldId);
    return new ResponseEntity<>(HttpStatus.OK);
  }

  @DeleteMapping(value = "/options")
  public ResponseEntity<Void> deleteOptionsByIds(@RequestParam("ids") List<Long> idsList) {
    this.formBuilderService.deleteOptionById(idsList);
    return new ResponseEntity<>(HttpStatus.OK);
  }

  @GetMapping(value = "/modules-list")
  public ResponseEntity<List<ModuleScope>> getModulesList() {
    List<ModuleScope> modulesMap = formBuilderService.getModules();
    if (modulesMap == null) {
      return new ResponseEntity<>(new ArrayList<>(), HttpStatus.NOT_FOUND);
    }
    return new ResponseEntity<>(modulesMap, HttpStatus.OK);
  }

  @GetMapping(value = "/custom-modules-list")
  public ResponseEntity<List<CustomFormModuleDto>> getCustomFormModuleList() {
    List<CustomFormModuleDto> customFormModules = formBuilderService.getCustomFormModules();
    return new ResponseEntity<>(customFormModules, HttpStatus.OK);
  }

  @GetMapping(value = "/custom-modules-list/{moduleName}")
  public ResponseEntity<CustomFormModuleDetailsDto> getCustomFormModuleDetailsByName(@PathVariable CustomFormModulesEnum moduleName) {
    CustomFormModuleDetailsDto customFormModuleDetailsDto = formBuilderService.getCustomFormModuleDetailsByName(moduleName);
    return new ResponseEntity<>(customFormModuleDetailsDto, HttpStatus.OK);
  }

  @PostMapping(value = "/custom-modules-list")
  public ResponseEntity<List<CustomFormModuleDetailsDto>> getCustomFormModuleDetailsByModuleNameList(
      @RequestBody List<CustomFormModulesEnum> moduleNameList) {
    List<CustomFormModuleDetailsDto> customFormModuleDetailsDto = formBuilderService.getCustomFormModuleDetailsByModuleNameList(
        moduleNameList);
    return new ResponseEntity<>(customFormModuleDetailsDto, HttpStatus.OK);
  }

  @GetMapping(value = "/custom-sections-list/{customFormModuleId}")
  public ResponseEntity<List<CustomSectionDto>> getCustomSectionsList(@PathVariable Long customFormModuleId) {
    List<CustomSectionDto> customSectionList = formBuilderService.getCustomSectionsByModuleId(customFormModuleId);
    return new ResponseEntity<>(customSectionList, HttpStatus.OK);
  }

  @GetMapping(value = "/custom-tab-views-list/{customSectionId}")
  public ResponseEntity<List<CustomTabViewDto>> getCustomTabViewsList(@PathVariable Long customSectionId) {
    List<CustomTabViewDto> customTabViewList = formBuilderService.getCustomTabViewsBySectionId(customSectionId);
    return new ResponseEntity<>(customTabViewList, HttpStatus.OK);
  }

  @GetMapping(value = "/custom-field/{dealId}")
  public ResponseEntity<Object> getMandatoryFieldByMandatoryFieldsEnum(@PathVariable Long dealId,
      @RequestParam("mandatoryFieldsEnum") MandatoryFieldsEnum mandatoryFieldsEnum) {
    Object fieldValue = dealFormBuilderService.getMandatoryFieldValueByMandatoryFieldsEnum(dealId, mandatoryFieldsEnum);
    return new ResponseEntity<>(fieldValue, HttpStatus.OK);
  }

  @PostMapping(value = "/fields/overviews")
  public ResponseEntity<DealOverviewsCustomFormDtos> getDealCustomFormsByRelatedOverviewIds(
      @RequestBody List<Long> overviewsIds) {
    return new ResponseEntity<>(
        dealFormBuilderService.getDealCustomFormsByRelatedOverviewIds(overviewsIds), HttpStatus.OK);
  }

  @PostMapping(value = "/fields/deal/all")
  public ResponseEntity<DealOverviewsCustomFormDtos> getDealCustomForms() {
    return new ResponseEntity<>(
        dealFormBuilderService.getDealCustomForms(), HttpStatus.OK);
  }

  @PostMapping(value = "/forms/overviews/scope/{scope}")
  public ResponseEntity<CustomFormDto> filterCustomFormByCheckedMandatoryOverviewIds(
      @RequestBody List<Long> overviewsIds,
      @PathVariable SubModuleScopeEnum scope) {

    CustomFormDto customForm = formBuilderService.filterCustomFormByCheckedMandatoryOverviewIds(
        overviewsIds,
        scope);
    if (customForm == null) {
      return new ResponseEntity<>(new CustomFormDto(), HttpStatus.NOT_FOUND);
    }
    return new ResponseEntity<>(customForm, HttpStatus.OK);
  }

  @PostMapping(value = "/forms/overviews/visible/scope/{scope}")
  public ResponseEntity<CustomFormDto> filterCustomFormByVisibleOverviews(
      @RequestBody List<FieldConfigurationShortcutDto> overviewsConfigs,
      @PathVariable SubModuleScopeEnum scope,
      @RequestParam("entityId") Long entityId) {

    CustomFormDto customForm = formBuilderService.filterCustomFormByVisibleOverviews(
        overviewsConfigs,
        scope, entityId);
    if (customForm == null) {
      return new ResponseEntity<>(new CustomFormDto(), HttpStatus.NOT_FOUND);
    }
    return new ResponseEntity<>(customForm, HttpStatus.OK);
  }

  @PostMapping(value = "/forms/overviews/visible/custom-tab-vew/{customTabViewId}")
  public ResponseEntity<CustomFormDto> filterCustomFormByVisibleOverviewsAndCustomTabViewId(
      @RequestBody List<FieldConfigurationShortcutDto> overviewsConfigs,
      @PathVariable Long customTabViewId,
      @RequestParam("entityId") Long entityId) {

    CustomFormDto customForm = formBuilderService.filterCustomFormByVisibleOverviewsAndCustomTabViewId(
        overviewsConfigs,
        customTabViewId, entityId);
    if (customForm == null) {
      return new ResponseEntity<>(new CustomFormDto(), HttpStatus.NOT_FOUND);
    }
    return new ResponseEntity<>(customForm, HttpStatus.OK);
  }

  @PostMapping(value = "/forms/about-company/visible/scope/{scope}")
  public ResponseEntity<CustomFormDto> filterCustomFormByVisibleAboutCompany(
      @RequestBody List<FieldConfigurationShortcutDto> overviewsConfigs,
      @PathVariable SubModuleScopeEnum scope,
      @RequestParam("entityId") Long entityId) {

    CustomFormDto customForm = formBuilderService.filterCustomFormByVisibleAboutCompany(
        overviewsConfigs,
        scope, entityId);
    if (customForm == null) {
      return new ResponseEntity<>(new CustomFormDto(), HttpStatus.NOT_FOUND);
    }
    return new ResponseEntity<>(customForm, HttpStatus.OK);
  }

  @GetMapping(value = "/custom-field/overview-fields/{overviewFieldsId}")
  public ResponseEntity<CustomFieldDto> getCustomFieldsByEntityModule(@PathVariable Long overviewFieldsId) {
    List<CustomFieldDto> customFields = formBuilderService.getCustomFieldsByRelatedOverviewIds(Collections.singletonList(overviewFieldsId));
    return new ResponseEntity<>(customFields.isEmpty() ? new CustomFieldDto() : customFields.get(0), HttpStatus.OK);
  }

}
