package com.africinvest.erp.service.impl.importExcel;

import com.africinvest.erp.converters.mappers.formBuilder.CustomFieldValueMapper;
import com.africinvest.erp.domain.formBuilder.*;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.formBuilder.CustomFieldDto;
import com.africinvest.erp.dto.formBuilder.CustomFieldValueDto;
import com.africinvest.erp.dto.formBuilder.SubmittedFormDto;
import com.africinvest.erp.dto.importExcel.ImportErrorInfo;
import com.africinvest.erp.dto.importExcel.ImportErrorType;
import com.africinvest.erp.dto.importExcel.deal.DealOverviewFields;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.CustomFormModulesEnum;
import com.africinvest.erp.enumerations.SearchableEntityEnum;
import com.africinvest.erp.exception.*;
import com.africinvest.erp.service.Commons.IAfricinvestEntityService;
import com.africinvest.erp.service.impl.Deal.DealImportSheetConversion;
import com.africinvest.erp.service.impl.exportExcelCSV.TemplateGenerationServiceImpl;
import com.africinvest.erp.service.importExcel.IDynamicErrorHandling;
import com.africinvest.utils.DateUtileService;
import com.africinvest.utils.ImportUtils;
import com.africinvest.utils.constants.RegexConstants;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.Cell;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

@SuppressWarnings("unused")
@Component
@RequiredArgsConstructor
public class CustomFieldImportParameters {

  private final DateUtileService dateUtileService;
  private final IDynamicErrorHandling errorHandler;
  private final ImportCheckDataService importCheckDataService;
  private final TemplateGenerationServiceImpl templateGenerationService;
  private final ImportCheckDataService importCheckDataservice;
  private final IAfricinvestEntityService africinvestEntityService;
  private final CustomFieldValueMapper customFieldValueMapper;
  @Lazy
  private final DealImportSheetConversion dealImportSheetConversion;


  public void setDealCustomFieldsValuesFromCell(String colName, Cell cell,
      List<CustomFieldValue> customFieldValues, List<CustomField> customFields,
      DealOverviewFields overviewFields, ImportErrorInfo errorInfo)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    CustomField customField = customFields.stream()
        .filter(field -> colName.equals(field.getFieldName()))
        .findFirst().orElse(null);
    if (customField != null) {
      if (dealImportSheetConversion.isFieldDisplayed(colName, overviewFields)) {
        CustomFieldValue customFieldValue = this.getCustomFieldValue(customField, cell, errorInfo);
        if (customFieldValue != null) {
          customFieldValues.add(customFieldValue);
        }
      }
      customFields.remove(customField);
    }
  }

  public void setCustomFieldsValuesFromCell(String colName, Cell cell,
      List<CustomFieldValue> customFieldValues, List<CustomField> customFields,
      ImportErrorInfo errorInfo)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    CustomField customField = customFields.stream()
        .filter(field -> colName.equals(field.getFieldName()))
        .findFirst().orElse(null);
    if (customField != null) {
      CustomFieldValue customFieldValue = this.getCustomFieldValue(customField, cell, errorInfo);
      if (customFieldValue != null) {
        customFieldValues.add(customFieldValue);
      }
      customFields.remove(customField);
    }
  }

  private CustomFieldValue getCustomFieldValue(CustomField customField, Cell cell,
      ImportErrorInfo errorInfo)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    CustomFieldValue customFieldValue = null;
    List<SingularValue> customFieldValues = this.getCustomFieldSingularValues(customField, cell,
        errorInfo);
    if (!customFieldValues.isEmpty()) {
      customFieldValue = new CustomFieldValue();
      customFieldValue.setId(new CustomFieldValueCompositeKey(customField.getId(), null));
      customFieldValue.setCustomField(customField);
      customFieldValue.setValues(customFieldValues);
      customFieldValue.setValue(ImportUtils.getCellValue(cell).trim());
    }
    return customFieldValue;
  }

  private List<SingularValue> getCustomFieldSingularValues(CustomField customField, Cell cell,
      ImportErrorInfo errorInfo)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    List<SingularValue> singularValues = new ArrayList<>();
    String cellValue = ImportUtils.getCellValue(cell).trim();
    String value = cellValue;
    if (!value.trim().isEmpty()) {
      switch (customField.getFieldType()) {
        case text, textarea, phone, number, multi_text -> value = cellValue;
        case email -> {
          Pattern mailPattern = Pattern.compile(RegexConstants.EMAIL,
              Pattern.CASE_INSENSITIVE);
          Matcher mat = mailPattern.matcher(cellValue);
          if (!mat.matches()) {
            errorInfo.setErrorType(ImportErrorType.INVALID);
            errorHandler.handleError(errorInfo);
          }
        }
        case date -> {
          Date date = dateUtileService.getDateValueAndHandleError(errorInfo, cell);
          if (date != null) {
            value = String.valueOf(date.getTime());
          }
        }
        case checkbox -> {
          switch (cellValue) {
            case "Yes" -> value = "true";
            case "No", "" -> value = "false";
            default -> {
              errorInfo.setErrorType(ImportErrorType.YESNO);
              errorHandler.handleError(errorInfo);
            }
          }
        }
        case dropdown, radio, multi_select -> {
          List<FieldOption> selectedOptions = customField.getOptions().stream()
              .filter(fieldOption ->
                  fieldOption.getOptionName().equals(cellValue)).toList();
          if (importCheckDataService.checkArraySize(errorInfo, selectedOptions.size())) {
            value = String.valueOf(selectedOptions.get(0).getId());
          }
        }
        case search -> {
          Long summaryId = this.getSearchAfricinvestEntityId(customField, errorInfo);
          value = summaryId == null ? null : String.valueOf(summaryId);
        }
      }
      if (value != null && !value.trim().isEmpty()) {
        SingularValue singularvalue = new SingularValue();
        singularvalue.setValue(value);
        singularValues.add(singularvalue);
      }
    }
    return singularValues;
  }

  public SubmittedForm getSubmittedFormByValues(List<CustomFieldValue> customFieldValues) {
    SubmittedForm submittedForm = new SubmittedForm();
    submittedForm.setCustomFieldValues(customFieldValues);
    return submittedForm;
  }

  public SubmittedFormDto getSubmittedFormByDealProfileTabAndDynamicTabs(List<CustomFieldValue> customFieldValues) {
    SubmittedFormDto submittedFormDto = new SubmittedFormDto();
    List<CustomFieldValueDto> customFieldValueDtoList = customFieldValueMapper.customFieldValueListToCustomFieldValueDtoList(
        this.getCustomFieldValuesByDealProfileTabAndDynamicTabs(customFieldValues));
    submittedFormDto.setCustomFieldValues(customFieldValueDtoList);
    return submittedFormDto;
  }

  public SubmittedFormDto getSubmittedFormByCustomFormModuleAndSectionAndTabView(CustomFormModulesEnum customFormModule,
      String customSectionName, String customTabViewName, List<CustomFieldValue> customFieldValues) {
    SubmittedFormDto submittedFormDto = new SubmittedFormDto();
    List<CustomFieldValueDto> customFieldValueDtoList = customFieldValueMapper.customFieldValueListToCustomFieldValueDtoList(
        this.getCustomFieldValuesByParentModuleAndSectionNameAndTabView(customFormModule, customSectionName, customTabViewName,
            customFieldValues));
    submittedFormDto.setCustomFieldValues(customFieldValueDtoList);
    return submittedFormDto;
  }


  public List<CustomFieldValue> getCustomFieldValuesByDealProfileTabAndDynamicTabs(List<CustomFieldValue> customFieldValues) {
    List<Long> customFieldIds = templateGenerationService.getCustomFieldsByDealProfileTabAndDynamicTabs().stream()
        .map(CustomFieldDto::getId).toList();
    return customFieldValues.stream().filter(
            customFieldValue -> customFieldIds.contains(customFieldValue.getCustomField().getId()))
        .toList();
  }


  public List<CustomFieldValue> getCustomFieldValuesByParentModuleAndSectionNameList(CustomFormModulesEnum customFormModule,
      List<String> sectionNameList,
      List<CustomFieldValue> customFieldValues) {
    List<Long> customFieldIds = templateGenerationService.getCustomFieldsByParentModuleAndSectionNameList(customFormModule, sectionNameList)
        .stream()
        .map(CustomFieldDto::getId).toList();
    return customFieldValues.stream().filter(
            customFieldValue -> customFieldIds.contains(customFieldValue.getCustomField().getId()))
        .toList();
  }

  public List<CustomFieldValue> getCustomFieldValuesByParentModuleAndSectionNameAndTabView(CustomFormModulesEnum customFormModule,
      String customSectionName, String customTabViewName,
      List<CustomFieldValue> customFieldValues) {
    List<Long> customFieldIds = templateGenerationService.getCustomFieldsByParentModuleAndSectionNameAndTabViewName(customFormModule,
            customSectionName, customTabViewName).stream()
        .map(CustomFieldDto::getId).toList();
    return customFieldValues.stream().filter(
            customFieldValue -> customFieldIds.contains(customFieldValue.getCustomField().getId()))
        .toList();
  }

  public Long getSearchAfricinvestEntityId(CustomField customField, ImportErrorInfo errorInfo)
      throws SecurityException, IOException, ResultNotFoundException, NotUniqueResultException, InvalidContentException, MandatoryFieldException, BooleanException, IncorrectException, AlreadyExistException, AccessRightsException {
    String cellValue = errorInfo.getCellValue();
    List<AfricinvestEntityEnumType> africinvestEntityEnumTypes = this.getAfricinvestEntityEnumTypes(
        customField.getRelatedTo());
    List<AfricinvestEntityDto> africinvestEntityResult = africinvestEntityService.getEntitiesByTypesAndName(
        cellValue, africinvestEntityEnumTypes);
    return importCheckDataservice.checkArraySize(errorInfo, africinvestEntityResult.size())
        ? africinvestEntityResult.get(0).getId() : null;
  }

  public List<AfricinvestEntityEnumType> getAfricinvestEntityEnumTypes(
      Set<SearchableEntityEnum> searchableEntityEnumList) {
    List<AfricinvestEntityEnumType> africinvestEntityEnumTypes = new ArrayList<>();
    searchableEntityEnumList.forEach(searchableEntityEnum -> {
      switch (searchableEntityEnum) {
        case INVESTOR:
          africinvestEntityEnumTypes.add(AfricinvestEntityEnumType.INVESTOR);
          break;
        case COMPANY:
          africinvestEntityEnumTypes.add(AfricinvestEntityEnumType.COMPANY);
          break;
        case CONTACT:
          africinvestEntityEnumTypes.add(AfricinvestEntityEnumType.CONTACT);
          break;
        case USER:
          africinvestEntityEnumTypes.add(AfricinvestEntityEnumType.USER);
          break;
        case FUND:
          africinvestEntityEnumTypes.add(AfricinvestEntityEnumType.FUND);
          break;
        case FUNDRAISING:
          africinvestEntityEnumTypes.add(AfricinvestEntityEnumType.FUNDRAISING);
          break;
        case SPV:
          africinvestEntityEnumTypes.add(AfricinvestEntityEnumType.SPV);
          break;
        case TAG:
          africinvestEntityEnumTypes.add(AfricinvestEntityEnumType.TAG);
          break;
        default:
          break;
      }
    });
    return africinvestEntityEnumTypes;
  }
}
