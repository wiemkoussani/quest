package com.africinvest.erp.service.impl.Deal;

import com.africinvest.erp.converters.mappers.AIUserMapper;
import com.africinvest.erp.converters.mappers.ParameterMapper;
import com.africinvest.erp.domain.formBuilder.CustomField;
import com.africinvest.erp.domain.formBuilder.CustomFieldValue;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.company.CompanyDealTeamWrapperDto;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.InvestmentTypeDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.deal.*;
import com.africinvest.erp.agentic.model.deal.*;
import com.africinvest.erp.dto.formBuilder.CustomFieldDto;
import com.africinvest.erp.dto.formBuilder.SubmittedFormDto;
import com.africinvest.erp.dto.fund.FundNameDto;
import com.africinvest.erp.dto.importExcel.*;
import com.africinvest.erp.dto.importExcel.deal.DealOverviewFields;
import com.africinvest.erp.dto.importExcel.deal.DealParamsHeaders;
import com.africinvest.erp.dto.parameter.CurrencyDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.dto.workflow.CustomWorkflowDto;
import com.africinvest.erp.enumerations.CustomFormModulesEnum;
import com.africinvest.erp.enumerations.DealTypeEnum;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.exception.*;
import com.africinvest.erp.service.Deal.IDealImportSheetConversion;
import com.africinvest.erp.service.exportExcelCSV.deal.IDealExportService;
import com.africinvest.erp.service.impl.exportExcelCSV.TemplateGenerationServiceImpl;
import com.africinvest.erp.service.impl.importExcel.*;
import com.africinvest.erp.service.importExcel.IDynamicErrorHandling;
import com.africinvest.utils.DateUtileService;
import com.africinvest.utils.ImportNotificationUtilService;
import com.africinvest.utils.ImportUtils;
import com.africinvest.utils.TemplateExportHeaderUtils;
import com.africinvest.utils.constants.RegexConstants;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.apache.poi.ss.usermodel.*;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DealImportSheetConversion implements IDealImportSheetConversion {

  public static final ImportTypeEnum importTypeEnum = ImportTypeEnum.DEAL;
  public static final Integer MAX_ROWS = (Integer) ImportUtils.getImportInfo(importTypeEnum,
      ImportInfoEnum.MAX_ROWS);
  public final Integer headerRow = (Integer) ImportUtils.getImportInfo(importTypeEnum,
      ImportInfoEnum.TEMPLATE_HEADERS_ROW);
  private final DateUtileService dateUtileService;
  private final ImportParameters importParams;
  private final IDynamicErrorHandling errorHandler;
  private final ImportNotificationUtilService notificationUtil;
  private final DealImportParameters dealImportParameters;
  private final ParameterMapper parameterMapper;
  private final IDealExportService dealExportService;
  private final TemplateGenerationServiceImpl templateGenerationService;
  private final AIUserMapper aiUserMapper;
  private final AccessRightsImportParameters accessRightsImportParameters;
  private final AllGeneralImportParameters allGeneralImportParameters;
  @Lazy
  private final CustomFieldImportParameters customFieldImportParameters;


  @Override
  @Transactional
  public LinkedHashMap<CompanyDealTeamWrapperDto, ImportInfoDto> sheetToDeals(InputStream fileInputStream,
      AIUser user, boolean isDynamic)
      throws NotUniqueResultException, ResultNotFoundException, InvalidContentException, SecurityException, IOException, MandatoryFieldException, IncorrectException, BooleanException, AlreadyExistException, InvalidFormatException, WorkflowDefinitionNotFoundException, AccessRightsException {
    Workbook workbook = WorkbookFactory.create(fileInputStream);
    Sheet sheet = ImportUtils.getSheet(workbook, (String) ImportUtils.getImportInfo(importTypeEnum, ImportInfoEnum.SHEET_NAME));
    fileInputStream.close();
    workbook.close();
    if (sheet == null) {
      notificationUtil.fileErrorNotification(importTypeEnum, ImportErrorType.WRONG_TEMPLATE, user);
      return new LinkedHashMap<>();
    } else {
      return getAllDealsFromSheet(sheet, user, isDynamic);
    }
  }

  public LinkedHashMap<CompanyDealTeamWrapperDto, ImportInfoDto> getAllDealsFromSheet(Sheet sheet,
      AIUser user, boolean isDynamic)
      throws SecurityException, IOException, MandatoryFieldException, ResultNotFoundException,
      NotUniqueResultException, InvalidContentException, IncorrectException, BooleanException, AlreadyExistException, WorkflowDefinitionNotFoundException, AccessRightsException {
    DealParamsHeaders paramsHeaders = dealImportParameters.getParamsHeaders();
    List<ICApprovalInstrumentTypeDto> icApprovalInstrumentTypes = paramsHeaders.getIcApprovalInstrumentTypes();
    DealParamsHeaders params = dealImportParameters.getParamsHeaders();
    int infoSize = dealExportService.getDealSectionHeaders(ImportDealSections.INFO, params).size();
    int overviewSize = dealExportService.getDealSectionHeaders(ImportDealSections.OVERVIEW, params).size();
    int mainInfoSize = dealExportService.getDealSectionHeaders(ImportDealSections.MAIN_INFO, params).size();
    int keyFiguresSize = dealExportService.getDealSectionHeaders(ImportDealSections.KEY_FIGURES, params).size();
    int cashInOutSize = dealExportService.getDealSectionHeaders(ImportDealSections.CASH_IN_OUT, params).size();
    int valuationSize = dealExportService.getDealSectionHeaders(ImportDealSections.VALUATION, params).size();
    int otherSize = dealExportService.getDealSectionHeaders(ImportDealSections.OTHER_INFO, params).size();
    int mainTermSize = dealExportService.getDealSectionHeaders(ImportDealSections.MAIN_TERMS, params).size();
    int financialSize = dealExportService.getDealSectionHeaders(ImportDealSections.FINANCIAL_STRUCTURE, params).size();
    LinkedHashMap<CompanyDealTeamWrapperDto, ImportInfoDto> deals = new LinkedHashMap<>();
    Set<String> dealNames = new HashSet<>();
    if (ImportUtils.isSheetEmpty(sheet)) {
      notificationUtil.fileErrorNotification(importTypeEnum, ImportErrorType.EMPTYSHEET, user);
    } else {
      List<TemplateHeader> dealHeaders = dealExportService.getDealTemplateHeaders();
      List<String> requiredHeaders = TemplateExportHeaderUtils.getRequiredHeaders(dealHeaders);
      List<CustomFieldDto> customFieldDtos = templateGenerationService.getCustomFieldsByImportType(importTypeEnum);
      for (int i = headerRow + 1; i <= MAX_ROWS + headerRow + 1; i++) {
        if (!ImportUtils.isRowEmpty(sheet.getRow(i))) {
          getDealFromRow(sheet, user, isDynamic, customFieldDtos, infoSize, i, requiredHeaders, overviewSize, dealNames, mainInfoSize,
              keyFiguresSize,
              paramsHeaders, cashInOutSize, valuationSize, otherSize, mainTermSize, financialSize, icApprovalInstrumentTypes, deals);
        }
      }
    }
    return deals;
  }

  public void getDealFromRow(Sheet sheet, AIUser user, boolean isDynamic, List<CustomFieldDto> customFieldDtos, int infoSize, int i,
      List<String> requiredHeaders, int overviewSize, Set<String> dealNames, int mainInfoSize, int keyFiguresSize,
      DealParamsHeaders paramsHeaders, int cashInOutSize, int valuationSize, int otherSize, int mainTermSize, int financialSize,
      List<ICApprovalInstrumentTypeDto> icApprovalInstrumentTypes, LinkedHashMap<CompanyDealTeamWrapperDto, ImportInfoDto> deals)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, WorkflowDefinitionNotFoundException, AccessRightsException {
    List<CustomField> customFields = templateGenerationService.customFieldDtosToCustomFields(customFieldDtos);
    List<CustomFieldValue> customFieldValues = new ArrayList<>();
    CompanyDealTeamWrapperDto companyDealTeamWrapper = new CompanyDealTeamWrapperDto();
    DealOverviewFields overviewFields = new DealOverviewFields();
    List<ImportErrorDto> errorsList = new ArrayList<>();
    DealInvestmentsDto dealInvestments = new DealInvestmentsDto();
    List<DealSourceDto> dealSources = Arrays.asList(new DealSourceDto(), new DealSourceDto());
    DealDto dealDto = new DealDto();
    DealDetailsDto dealDetails = new DealDetailsDto();
    dealDetails.setFirstInvestmentEntity(new InvestmentEntityDto((double) 0, (double) 0,
        (double) 0, (double) 0, (double) 0));
    dealDto.setInvestments(dealInvestments);
    int firstColNum = 0;
    int lastColNum = infoSize - 1;
    //Info*
    setDealInfoFromRow(sheet, user, isDynamic, i, requiredHeaders, firstColNum, lastColNum, errorsList, companyDealTeamWrapper, dealDto,
        dealDetails, overviewFields);
    firstColNum += infoSize;
    lastColNum += overviewSize;
    //Overview
    setDealOverviewFromRow(sheet, user, isDynamic, i, dealNames, firstColNum, lastColNum, errorsList, dealDto, companyDealTeamWrapper,
        dealDetails, overviewFields, customFields, customFieldValues);
    firstColNum += overviewSize;
    lastColNum += mainInfoSize;
    //MainInfo
    setDealMainInfoFromRow(sheet, user, isDynamic, i, firstColNum, lastColNum, errorsList, dealDetails, overviewFields);
    firstColNum += mainInfoSize;
    lastColNum += keyFiguresSize;
    //Key Figures
    setDealKeyFiguresFromRow(sheet, user, isDynamic, i, paramsHeaders, firstColNum, lastColNum, errorsList, dealDetails, overviewFields,
        customFields, customFieldValues);
    firstColNum += keyFiguresSize;
    lastColNum += cashInOutSize;
    //Cash-in/Cash-out
    setDealCashInOutFromRow(sheet, user, isDynamic, i, paramsHeaders, firstColNum, lastColNum, errorsList, dealDetails, overviewFields);
    firstColNum += cashInOutSize;
    lastColNum += valuationSize;
    //Valuation at entry
    setDealMultiAndValFromRow(sheet, user, isDynamic, i, paramsHeaders, firstColNum, lastColNum, errorsList, dealDetails, overviewFields,
        customFields, customFieldValues);
    firstColNum += valuationSize;
    lastColNum += otherSize;
    //Other deal info
    setOtherDealInfoFromRow(sheet, user, isDynamic, i, paramsHeaders, firstColNum, lastColNum, errorsList, dealDetails, overviewFields,
        dealSources, customFields, customFieldValues);
    firstColNum += otherSize;
    lastColNum += mainTermSize;
    //Main terms
    setDealMainTermsFromRow(sheet, user, isDynamic, i, paramsHeaders, firstColNum, lastColNum, errorsList, dealDetails, overviewFields);
    firstColNum += mainTermSize;
    lastColNum += financialSize;
    //Deal Financial structure
    Set<IcApprovalDto> icApprovals = setDealFinancialFromRow(sheet, user, isDynamic, i, icApprovalInstrumentTypes, firstColNum, lastColNum,
        errorsList, dealDetails, overviewFields);
    // set CustomFields
    this.setDealDetailsCustomFields(dealDetails, customFieldValues);
    // set dealSources
    if (!dealSources.isEmpty()) {
      dealSources.forEach(dealSource -> {
        if (dealSource.getSource() != null) {
          dealDetails.getDealSources().add(dealSource);
          dealDto.getDealSources().add(dealSource);
        }
      });
    }
    dealDetails.setIcApprovals(icApprovals);
    companyDealTeamWrapper.setDeal(dealDto);
    companyDealTeamWrapper.setDealExcelImportDetails(dealDetails);
    ImportInfoDto importInfo = new ImportInfoDto(i, errorsList);
    deals.put(companyDealTeamWrapper, importInfo);
  }

  public Set<IcApprovalDto> setDealFinancialFromRow(Sheet sheet, AIUser user, boolean isDynamic, int i,
      List<ICApprovalInstrumentTypeDto> icApprovalInstrumentTypes, int firstColNum, int lastColNum, List<ImportErrorDto> errorsList,
      DealDetailsDto dealDetails, DealOverviewFields overviewFields)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    Set<IcApprovalDto> icApprovals = new HashSet<>();
    dealImportParameters.setIcApprovals(icApprovalInstrumentTypes, icApprovals);
    for (int j = firstColNum; j < lastColNum; j++) {
      ImportInfo info = new ImportInfo(importTypeEnum, isDynamic, errorsList, i, j, user);
      this.setDealFinancialFromCell(sheet, info, dealDetails,
          icApprovalInstrumentTypes, icApprovals, overviewFields);
    }
    return icApprovals;
  }

  public void setDealMainTermsFromRow(Sheet sheet, AIUser user, boolean isDynamic, int i, DealParamsHeaders paramsHeaders, int firstColNum,
      int lastColNum, List<ImportErrorDto> errorsList, DealDetailsDto dealDetails, DealOverviewFields overviewFields)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    for (int j = firstColNum; j < lastColNum; j++) {
      ImportInfo info = new ImportInfo(importTypeEnum, isDynamic, errorsList, i, j, user);
      this.setDealMainTermsFromCell(sheet, info, dealDetails, overviewFields,
          paramsHeaders.getMainTerms());
    }
  }

  public void setOtherDealInfoFromRow(Sheet sheet, AIUser user, boolean isDynamic, int i, DealParamsHeaders paramsHeaders, int firstColNum,
      int lastColNum, List<ImportErrorDto> errorsList, DealDetailsDto dealDetails, DealOverviewFields overviewFields,
      List<DealSourceDto> dealSources, List<CustomField> customFields, List<CustomFieldValue> customFieldValues)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    for (int j = firstColNum; j < lastColNum; j++) {
      ImportInfo info = new ImportInfo(importTypeEnum, isDynamic, errorsList, i, j, user);
      this.setOtherDealInfoFromCell(sheet, info, dealDetails, overviewFields,
          paramsHeaders.getOtherInfo(), dealSources, customFields, customFieldValues);
    }
  }

  public void setDealMultiAndValFromRow(Sheet sheet, AIUser user, boolean isDynamic, int i, DealParamsHeaders paramsHeaders,
      int firstColNum,
      int lastColNum, List<ImportErrorDto> errorsList, DealDetailsDto dealDetails, DealOverviewFields overviewFields,
      List<CustomField> customFields, List<CustomFieldValue> customFieldValues)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    for (int j = firstColNum; j < lastColNum; j++) {
      ImportInfo info = new ImportInfo(importTypeEnum, isDynamic, errorsList, i, j, user);
      this.setDealMultiAndValFromCell(sheet, info, dealDetails, overviewFields,
          paramsHeaders.getValuations(), customFields, customFieldValues);
    }
  }

  public void setDealCashInOutFromRow(Sheet sheet, AIUser user, boolean isDynamic, int i, DealParamsHeaders paramsHeaders, int firstColNum,
      int lastColNum, List<ImportErrorDto> errorsList, DealDetailsDto dealDetails, DealOverviewFields overviewFields)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    for (int j = firstColNum; j < lastColNum; j++) {
      ImportInfo info = new ImportInfo(importTypeEnum, isDynamic, errorsList, i, j, user);
      this.setDealCashInOutFromCell(sheet, info, dealDetails, overviewFields,
          paramsHeaders.getCashInOut());
    }
  }

  public void setDealKeyFiguresFromRow(Sheet sheet, AIUser user, boolean isDynamic, int i, DealParamsHeaders paramsHeaders,
      int firstColNum,
      int lastColNum, List<ImportErrorDto> errorsList, DealDetailsDto dealDetails, DealOverviewFields overviewFields,
      List<CustomField> customFields, List<CustomFieldValue> customFieldValues)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    for (int j = firstColNum; j < lastColNum; j++) {
      ImportInfo info = new ImportInfo(importTypeEnum, isDynamic, errorsList, i, j, user);
      this.setDealKeyFiguresFromCell(sheet, info, dealDetails, overviewFields,
          paramsHeaders.getKeyFigures(), customFields, customFieldValues);
    }
  }

  public void setDealMainInfoFromRow(Sheet sheet, AIUser user, boolean isDynamic, int i, int firstColNum, int lastColNum,
      List<ImportErrorDto> errorsList, DealDetailsDto dealDetails, DealOverviewFields overviewFields)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    for (int j = firstColNum; j < lastColNum; j++) {
      ImportInfo info = new ImportInfo(importTypeEnum, isDynamic, errorsList, i, j, user);
      this.setDealMainInfoFromCell(sheet, info, dealDetails, overviewFields);
    }
  }

  public void setDealOverviewFromRow(Sheet sheet, AIUser user, boolean isDynamic, int i, Set<String> dealNames, int firstColNum,
      int lastColNum,
      List<ImportErrorDto> errorsList, DealDto dealDto, CompanyDealTeamWrapperDto companyDealTeamWrapper, DealDetailsDto dealDetails,
      DealOverviewFields overviewFields, List<CustomField> customFields, List<CustomFieldValue> customFieldValues)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    for (int j = firstColNum; j < lastColNum; j++) {
      ImportInfo info = new ImportInfo(importTypeEnum, isDynamic, errorsList, i, j, user);
      this.setDealOverviewFromCell(sheet, info, dealDto, companyDealTeamWrapper, dealDetails,
          overviewFields, customFields, customFieldValues);
      dealDto.setInvestments(new DealInvestmentsDto(dealDetails.getFirstInvestmentEntity(), dealDetails.getSecondInvestmentEntity()));
    }
    ImportInfo existInfo = new ImportInfo(importTypeEnum, isDynamic, errorsList, 0, 0, user);
    dealImportParameters.checkDealNameExistenceAndFollowOn(companyDealTeamWrapper, dealDetails,
        dealNames, existInfo);
  }

  public void setDealInfoFromRow(Sheet sheet, AIUser user, boolean isDynamic, int i, List<String> requiredHeaders, int firstColNum,
      int lastColNum,
      List<ImportErrorDto> errorsList, CompanyDealTeamWrapperDto companyDealTeamWrapper, DealDto dealDto, DealDetailsDto dealDetails,
      DealOverviewFields overviewFields)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, WorkflowDefinitionNotFoundException, AccessRightsException {
    for (int j = firstColNum; j < lastColNum; j++) {
      ImportInfo info = new ImportInfo(importTypeEnum, isDynamic, errorsList, i, j, user);
      this.setDealInfoFromCell(sheet, info, companyDealTeamWrapper, dealDto, dealDetails,
          requiredHeaders);
    }
    dealDto.setConfidential(false);
    dealDetails.setConfidential(false);
    if (dealDetails.getInvestmentType() != null && dealDetails.getInvestmentType().getInvestmentType().equals(DealTypeEnum.COINV)) {
      dealDetails.setSecondInvestmentEntity(new InvestmentEntityDto((double) 0, (double) 0,
          (double) 0, (double) 0, (double) 0));
    }
    dealImportParameters.getRequiredAndDisplayedFields(dealDto.getStatus(),
        companyDealTeamWrapper.getSelectedWorkflow(), overviewFields);
  }

  public void setDealDetailsCustomFields(DealDetailsDto dealDetails, List<CustomFieldValue> customFieldValues) {
    SubmittedFormDto overviewSubmittedForm = customFieldImportParameters.getSubmittedFormByDealProfileTabAndDynamicTabs(customFieldValues);
    SubmittedFormDto keyFiguresSubmittedForm = customFieldImportParameters.getSubmittedFormByCustomFormModuleAndSectionAndTabView(
        CustomFormModulesEnum.DEAL, "Overview", "Key Figures", customFieldValues);
    SubmittedFormDto valuationSubmittedForm = customFieldImportParameters.getSubmittedFormByCustomFormModuleAndSectionAndTabView(
        CustomFormModulesEnum.DEAL, "Overview", "Valuation at entry", customFieldValues);
    dealDetails.setCustomDealOverview(overviewSubmittedForm);
    dealDetails.setCustomKeyFigures(keyFiguresSubmittedForm);
    dealDetails.setCustomValuationAtEntry(valuationSubmittedForm);
  }

  //general required Info
  public void setDealInfoFromCell(Sheet sheet, ImportInfo info,
      CompanyDealTeamWrapperDto companyDealTeamWrapper, DealDto dealDto, DealDetailsDto dealDetails,
      List<String> requiredHeaders)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, WorkflowDefinitionNotFoundException, AccessRightsException {
    Row row = sheet.getRow(info.getRowNum());
    Cell cell = row.getCell(info.getCellNum());
    String cellValue = ImportUtils.getCellValue(cell);
    String colName = sheet.getRow(headerRow).getCell(info.getCellNum()).getStringCellValue()
        .trim().replace(" (*)", "");
    ImportErrorInfo errorInfo = ImportErrorInfo.builder().importInfo(info).colName(colName)
        .cellValue(cellValue).build();
    importParams.checkRequiredFields(errorInfo, requiredHeaders);
    if (!cellValue.trim().isEmpty()) {
      if (colName.equalsIgnoreCase("Deal Type") || colName.equalsIgnoreCase("Investment Type")) {
        InvestmentTypeDto dealInvType = dealImportParameters.getDealInvestementType(errorInfo);
        dealDto.setInvestmentType(dealInvType);
        dealDetails.setInvestmentType(dealInvType);
      } else if (colName.equalsIgnoreCase("Deal Owner 1")) {
        AIUserDto dealOwner1 = aiUserMapper.aiUsertoAIUserDto(allGeneralImportParameters.getOwner(errorInfo));
        if (dealOwner1 != null) {
          dealDto.getDealOwners().add(dealOwner1);
          dealDetails.getDealOwners().add(dealOwner1);
        }
      } else if (colName.equalsIgnoreCase("Deal Owner 2")) {
        addOtherDealOwner(dealDto, dealDetails, errorInfo);
      } else if (colName.equalsIgnoreCase("Deal Owner 3")) {
        addOtherDealOwner(dealDto, dealDetails, errorInfo);
      } else if (colName.equalsIgnoreCase("Company")) {
        companyDealTeamWrapper.setCompanySummary(
            dealImportParameters.getCompany(errorInfo, dealDto.getInvestmentType()));
      } else if (colName.equalsIgnoreCase("Workflow")) {
        companyDealTeamWrapper.setSelectedWorkflow(dealImportParameters.getDealWorkflow(errorInfo));
      } else if (colName.equalsIgnoreCase("Status")) {
        CustomWorkflowDto workflowDto = companyDealTeamWrapper.getSelectedWorkflow();
        if (workflowDto != null) {
          dealDto.setStatus(dealImportParameters.getDealStatus(errorInfo, workflowDto));
        }
      }
    }
  }

  public void addOtherDealOwner(DealDto dealDto, DealDetailsDto dealDetails, ImportErrorInfo errorInfo)
      throws MandatoryFieldException, IOException, ResultNotFoundException, NotUniqueResultException, InvalidContentException, IncorrectException, BooleanException, AlreadyExistException, AccessRightsException {
    AIUserDto dealOwner2 = aiUserMapper.aiUsertoAIUserDto(allGeneralImportParameters.getOwner(errorInfo));
    if (dealOwner2 != null) {
      if (dealDto.getDealOwners().contains(dealOwner2)) {
        errorInfo.setErrorType(ImportErrorType.DUPLICATED);
        errorHandler.handleError(errorInfo);
      }
      dealDto.getDealOwners().add(dealOwner2);
      dealDetails.getDealOwners().add(dealOwner2);
    }
  }

  //Top window info
  public void setDealOverviewFromCell(Sheet sheet, ImportInfo info, DealDto dealDto, CompanyDealTeamWrapperDto companyDealTeamWrapper,
      DealDetailsDto dealDetails, DealOverviewFields overviewFields, List<CustomField> customFields,
      List<CustomFieldValue> customFieldValues)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    Row row = sheet.getRow(info.getRowNum());
    Cell cell = row.getCell(info.getCellNum());
    String cellValue = ImportUtils.getCellValue(cell);
    String colName = sheet.getRow(headerRow).getCell(info.getCellNum()).getStringCellValue();
    ImportErrorInfo errorInfo = ImportErrorInfo.builder().importInfo(info).colName(colName)
        .cellValue(cellValue).build();
    importParams.checkRequiredFields(errorInfo, overviewFields.getMandatoryFields());
    dealImportParameters.checkFundRequirement(companyDealTeamWrapper.getSelectedWorkflow(),
        dealDto.getStatus(), errorInfo);
    if (colName.equalsIgnoreCase("Fund in charge") || colName.equalsIgnoreCase(
        "Investment Entity")) {
      FundNameDto fundNameDto = dealImportParameters.getDealFund(errorInfo,
          dealDto.getInvestmentType());
      if (fundNameDto != null) {
        InvestmentEntityDto firstInvestment = dealDetails.getFirstInvestmentEntity();
        firstInvestment.setInvestmentEntity(fundNameDto);
        dealDetails.setFirstInvestmentEntity(firstInvestment);
      }
    } else if (colName.equalsIgnoreCase("Fund in charge Co-Investment") || colName.equalsIgnoreCase(
        "Investment Entity Co-Investment")) {
      InvestmentTypeDto investmentTypeDto = dealDto.getInvestmentType();
      if (investmentTypeDto != null && investmentTypeDto.getInvestmentType().equals(DealTypeEnum.COINV)) {
        FundNameDto fundNameDto = dealImportParameters.getDealFund(errorInfo,
            dealDto.getInvestmentType());
        if (fundNameDto != null) {
          InvestmentEntityDto secondInvestment = dealDetails.getSecondInvestmentEntity();
          secondInvestment.setInvestmentEntity(fundNameDto);
          dealDetails.setSecondInvestmentEntity(secondInvestment);
        }
      }
    } else if (colName.equalsIgnoreCase("Deal Temperature")) {
      if (this.isFieldDisplayed(colName, overviewFields) && !cellValue.trim().isEmpty()) {
        Parameter temperature = importParams.getParameter(ParameterTypeEnum.HOT_DEAL, errorInfo);
        dealDetails.setHotDeal(parameterMapper.parameterToOrderedParameterDto(temperature));
      }
    } else if (colName.equalsIgnoreCase("Deal Sub Status")) {
      if (this.isFieldDisplayed(colName, overviewFields) && !cellValue.trim().isEmpty()) {
        Parameter subSt = importParams.getParameter(ParameterTypeEnum.DEAL_SUB_STATUS, errorInfo);
        dealDetails.setSubStatus(parameterMapper.parameterToParameterDto(subSt));
      }
    }
    customFieldImportParameters.setDealCustomFieldsValuesFromCell(colName, cell, customFieldValues, customFields, overviewFields,
        errorInfo);
  }

  //overview top gray info
  public void setDealMainInfoFromCell(Sheet sheet, ImportInfo info, DealDetailsDto dealDetails, DealOverviewFields overviewFields)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    Row row = sheet.getRow(info.getRowNum());
    Cell cell = row.getCell(info.getCellNum());
    String cellValue = ImportUtils.getCellValue(cell);
    String colName = sheet.getRow(headerRow).getCell(info.getCellNum()).getStringCellValue();
    ImportErrorInfo errorInfo = ImportErrorInfo.builder().importInfo(info).colName(colName)
        .cellValue(cellValue).build();
    importParams.checkRequiredFields(errorInfo, overviewFields.getMandatoryFields());
    if (this.isFieldDisplayed(colName, overviewFields) && !cellValue.trim().isEmpty()) {
      InvestmentEntityDto firstInvestment = dealDetails.getFirstInvestmentEntity();
      InvestmentEntityDto secondInvestment = dealDetails.getSecondInvestmentEntity();
      boolean isCoInvestment =
          secondInvestment != null && dealDetails.getInvestmentType() != null && dealDetails.getInvestmentType().getInvestmentType()
              .equals(DealTypeEnum.COINV);
      if (colName.equalsIgnoreCase("Deal Currency")) {
        CurrencyDto currency = dealImportParameters.getCurrency(errorInfo);
        dealDetails.setCurrency(currency);
      } else if (colName.equalsIgnoreCase("Ticket Size (In FCY)")) {
        Double doubleVal = importParams.getNumValue(errorInfo, ImportUtils.getNumericValue(cell));
        firstInvestment.setInvestmentSize(doubleVal != null ? doubleVal : 0);
      } else if (isCoInvestment && colName.equalsIgnoreCase("Ticket Size Co-Investment (In FCY)")) {
        Double doubleVal = importParams.getNumValue(errorInfo, ImportUtils.getNumericValue(cell));
        secondInvestment.setInvestmentSize(doubleVal != null ? doubleVal : 0);
      } else if (colName.equalsIgnoreCase("Ticket Size (In LCY)")) {
        Double doubleVal = importParams.getNumValue(errorInfo, ImportUtils.getNumericValue(cell));
        firstInvestment.setInvestmentSizeLcy(doubleVal != null ? doubleVal : 0);
      } else if (isCoInvestment && colName.equalsIgnoreCase("Ticket Size Co-Investment (In LCY)")) {
        Double doubleVal = importParams.getNumValue(errorInfo, ImportUtils.getNumericValue(cell));
        secondInvestment.setInvestmentSizeLcy(doubleVal != null ? doubleVal : 0);
      } else if (colName.equalsIgnoreCase("Total Transaction Size (In FCY)")) {
        Double doubleVal = importParams.getNumValue(errorInfo, ImportUtils.getNumericValue(cell));
        firstInvestment.setInitialTicket(doubleVal != null ? doubleVal : 0);
      } else if (isCoInvestment && colName.equalsIgnoreCase("Total Transaction Size Co-Investment (In FCY)")) {
        Double doubleVal = importParams.getNumValue(errorInfo, ImportUtils.getNumericValue(cell));
        secondInvestment.setInitialTicket(doubleVal != null ? doubleVal : 0);
      } else if (colName.equalsIgnoreCase("Total Transaction Size (In LCY)")) {
        Double doubleVal = importParams.getNumValue(errorInfo, ImportUtils.getNumericValue(cell));
        firstInvestment.setInitialTicketLcy(doubleVal != null ? doubleVal : 0);
      } else if (isCoInvestment && colName.equalsIgnoreCase("Total Transaction Size Co-Investment (In LCY)")) {
        Double doubleVal = importParams.getNumValue(errorInfo, ImportUtils.getNumericValue(cell));
        secondInvestment.setInitialTicketLcy(doubleVal != null ? doubleVal : 0);
      } else if (colName.equalsIgnoreCase("Range")) {
        Parameter range = importParams.getParameter(ParameterTypeEnum.INVESTMENT_RANGE, errorInfo);
        dealDetails.setInvestmentRange(parameterMapper.parameterToParameterDto(range));
      } else if (colName.equalsIgnoreCase("Potential follow-on")) {
      }
      dealDetails.setFirstInvestmentEntity(firstInvestment);
      if (isCoInvestment) {
        dealDetails.setSecondInvestmentEntity(secondInvestment);
      }
    }
  }

  //+parameters
  public void setDealKeyFiguresFromCell(Sheet sheet, ImportInfo info, DealDetailsDto dealDetails,
      DealOverviewFields overviewFields, List<String> keyFigures, List<CustomField> customFields, List<CustomFieldValue> customFieldValues)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    Row row = sheet.getRow(info.getRowNum());
    Cell cell = row.getCell(info.getCellNum());
    String cellValue = ImportUtils.getCellValue(cell);
    String colName = sheet.getRow(headerRow).getCell(info.getCellNum()).getStringCellValue();
    ImportErrorInfo errorInfo = ImportErrorInfo.builder().importInfo(info).colName(colName)
        .cellValue(cellValue).build();
    importParams.checkRequiredFields(errorInfo, overviewFields.getMandatoryFields());
    if (this.isFieldDisplayed(colName, overviewFields) && !cellValue.trim().isEmpty()) {
      if (colName.equalsIgnoreCase("As of date")) {
        Date date = dateUtileService.getDateValueAndHandleError(errorInfo, cell);
        dealDetails.setAsOfDate(date != null ? date.getTime() : null);
      } else if (colName.equalsIgnoreCase("Revenues")) {
        Double doubleVal = importParams.getNumValue(errorInfo, ImportUtils.getNumericValue(cell));
        dealDetails.setRevenue(doubleVal);
      } else if (colName.equalsIgnoreCase("EBITDA")) {
        Double doubleVal = importParams.getNumValue(errorInfo, ImportUtils.getNumericValue(cell));
        dealDetails.setEbitda(doubleVal);
      } else if (colName.equalsIgnoreCase("Net income")) {
        Double doubleVal = importParams.getNumValue(errorInfo, ImportUtils.getNumericValue(cell));
        dealDetails.setNetIncome(doubleVal);
      } else if (colName.equalsIgnoreCase("Net equity")) {
        Double doubleVal = importParams.getNumValue(errorInfo, ImportUtils.getNumericValue(cell));
        dealDetails.setNetEquity(doubleVal);
      } else if (colName.equalsIgnoreCase("Net debt")) {
        Double doubleVal = importParams.getNumValue(errorInfo, ImportUtils.getNumericValue(cell));
        dealDetails.setNetDebt(doubleVal);
      } else if (colName.equalsIgnoreCase("Total assets")) {
        Double doubleVal = importParams.getNumValue(errorInfo, ImportUtils.getNumericValue(cell));
        dealDetails.setTotalAssets(doubleVal);
      } else if (colName.equalsIgnoreCase("Salaries")) {
        Double doubleVal = importParams.getNumValue(errorInfo, ImportUtils.getNumericValue(cell));
        dealDetails.setSalaries(doubleVal);
      } else if (keyFigures.contains(colName)) {
        Double doubleVal = importParams.getNumValue(errorInfo,
            ImportUtils.getNumericValue(cell));
        ParameterDto param = dealImportParameters.getStructureParameter(
            ParameterTypeEnum.KEY_FIGURES, errorInfo);
        dealDetails.getKeyFigures()
            .add(new KeyFiguresDto(doubleVal != null ? doubleVal : 0, param));
      }
    }
    customFieldImportParameters.setDealCustomFieldsValuesFromCell(colName, cell, customFieldValues, customFields, overviewFields,
        errorInfo);
  }

  //No parameters
  public void setDealCashInOutFromCell(Sheet sheet, ImportInfo info, DealDetailsDto dealDetails,
      DealOverviewFields overviewFields, List<String> cashInOut)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    Row row = sheet.getRow(info.getRowNum());
    Cell cell = row.getCell(info.getCellNum());
    String cellValue = ImportUtils.getCellValue(cell);
    String colName = sheet.getRow(headerRow).getCell(info.getCellNum()).getStringCellValue();
    ImportErrorInfo errorInfo = ImportErrorInfo.builder().importInfo(info).colName(colName)
        .cellValue(cellValue).build();
    importParams.checkRequiredFields(errorInfo, overviewFields.getMandatoryFields());
    if (this.isFieldDisplayed(colName, overviewFields) && !cellValue.trim().isEmpty()) {
      if (colName.equalsIgnoreCase("Cash In (in LCY)")) {
        Double doubleVal = importParams.getNumValue(errorInfo, ImportUtils.getNumericValue(cell));
        dealDetails.setCashIn(true);
        dealDetails.setCashInAmount(doubleVal);
      } else if (colName.equalsIgnoreCase("Cash Out (in LCY)")) {
        Double doubleVal = importParams.getNumValue(errorInfo, ImportUtils.getNumericValue(cell));
        dealDetails.setCashOut(true);
        dealDetails.setCashOutAmount(doubleVal);
      }
    }
  }

  //Valuation at entry + parameters
  public void setDealMultiAndValFromCell(Sheet sheet, ImportInfo info,
      DealDetailsDto dealDetails, DealOverviewFields overviewFields, List<String> valuations, List<CustomField> customFields,
      List<CustomFieldValue> customFieldValues)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    Row row = sheet.getRow(info.getRowNum());
    Cell cell = row.getCell(info.getCellNum());
    String cellValue = ImportUtils.getCellValue(cell);
    String colName = sheet.getRow(headerRow).getCell(info.getCellNum()).getStringCellValue();
    ImportErrorInfo errorInfo = ImportErrorInfo.builder().importInfo(info).colName(colName)
        .cellValue(cellValue).build();
    importParams.checkRequiredFields(errorInfo, overviewFields.getMandatoryFields());
    if (this.isFieldDisplayed(colName, overviewFields) && !cellValue.trim().isEmpty()) {
      if (colName.equalsIgnoreCase("P/E")) {
        Double doubleVal = importParams.getNumValue(errorInfo, ImportUtils.getNumericValue(cell));
        dealDetails.setPriceEarning(doubleVal);
      } else if (colName.equalsIgnoreCase("P/B")) {
        Double doubleVal = importParams.getNumValue(errorInfo, ImportUtils.getNumericValue(cell));
        dealDetails.setPriceToBook(doubleVal);
      } else if (colName.equalsIgnoreCase("Comments")) {
        dealDetails.setComments(cellValue);
      } else if (colName.equalsIgnoreCase("Pre-money Valuation")) {
        Double doubleVal = importParams.getNumValue(errorInfo, ImportUtils.getNumericValue(cell));
        dealDetails.setPremoneyEval(doubleVal);
      } else if (colName.equalsIgnoreCase("Post-money Valuation")) {
        Double doubleVal = importParams.getNumValue(errorInfo, ImportUtils.getNumericValue(cell));
        dealDetails.setPostmoneyEval(doubleVal);
      } else if (valuations.contains(colName)) {
        Double doubleVal = importParams.getNumValue(errorInfo, ImportUtils.getNumericValue(cell));
        ParameterDto param = dealImportParameters.getStructureParameter(
            ParameterTypeEnum.VALUATION_AT_ENTRY, errorInfo);
        dealDetails.getValuationAtEntry()
            .add(new DealDynamicParameterDto(doubleVal != null ? doubleVal : 0, param));
      }
    }
    customFieldImportParameters.setDealCustomFieldsValuesFromCell(colName, cell, customFieldValues, customFields, overviewFields,
        errorInfo);
  }

  //+parameters
  public void setOtherDealInfoFromCell(Sheet sheet, ImportInfo info, DealDetailsDto dealDetails,
      DealOverviewFields overviewFields, List<String> otherInfo, List<DealSourceDto> dealSources, List<CustomField> customFields,
      List<CustomFieldValue> customFieldValues)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    Row row = sheet.getRow(info.getRowNum());
    Cell cell = row.getCell(info.getCellNum());
    String cellValue = ImportUtils.getCellValue(cell);
    String colName = sheet.getRow(headerRow).getCell(info.getCellNum()).getStringCellValue();
    ImportErrorInfo errorInfo = ImportErrorInfo.builder().importInfo(info).colName(colName)
        .cellValue(cellValue).build();
    importParams.checkRequiredFields(errorInfo, overviewFields.getMandatoryFields());

    if (this.isFieldDisplayed(colName, overviewFields) && !cellValue.trim().isEmpty()) {
      if (colName.equalsIgnoreCase("Development Stage")) {
        Parameter devStage = importParams.getParameter(ParameterTypeEnum.OPERATION_TYPE, errorInfo);
        if (devStage != null) {
          dealDetails.setOperationType(parameterMapper.parameterToParameterDto(devStage));
        }
      } else if (colName.equalsIgnoreCase("Source 1 Name")) {
        setSourceName(info, dealSources, row, errorInfo, 1);
      } else if (colName.equalsIgnoreCase("Source 1 Type")) {
        getSourceType(row, info, errorInfo, dealSources, 0);
      } else if (colName.equalsIgnoreCase("Source 2 Name")) {
        setSourceName(info, dealSources, row, errorInfo, 2);
      } else if (colName.equalsIgnoreCase("Source 2 Type")) {
        getSourceType(row, info, errorInfo, dealSources, 1);
      } else if (colName.equalsIgnoreCase("Seller")) {
        dealDetails.getSellers().add(dealImportParameters.getSeller(errorInfo));
      } else if (colName.equalsIgnoreCase("Single or Multi country investment")) {
        dealDetails.setSingleCountryInvest(dealImportParameters.getMultiCountry(errorInfo));
      } else if (colName.equalsIgnoreCase("Allocation Criteria")) {
        dealDetails.setAllocationCriteria(cellValue);
      } else if (colName.equalsIgnoreCase("SPV")) {
        dealDetails.setSpv(dealImportParameters.getSpv(errorInfo));
      } else if (colName.equalsIgnoreCase("Countries of Operation")) {
        dealDetails.getCountriesOfOperations()
            .add(dealImportParameters.getCountryOfOperation(errorInfo));
      }
    }
    customFieldImportParameters.setDealCustomFieldsValuesFromCell(colName, cell, customFieldValues, customFields, overviewFields,
        errorInfo);
  }

  public void setSourceName(ImportInfo info, List<DealSourceDto> dealSources, Row row, ImportErrorInfo errorInfo, int i)
      throws InvalidContentException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, IncorrectException, AlreadyExistException, AccessRightsException {
    Cell type = row.getCell(info.getCellNum() - 1);
    if (type == null || type.getStringCellValue().trim().isEmpty()) {
      errorInfo.setErrorType(ImportErrorType.REQUIRED);
      errorInfo.setColName(errorInfo.getColName() + " Type");
      errorHandler.handleError(errorInfo);
    } else {
      String typeValue = type.getStringCellValue().trim();
      AfricinvestEntityDto sourceName = accessRightsImportParameters.getUserContactCompany(errorInfo, typeValue);
      dealSources.get(i).setSource(sourceName);
    }
  }

  public void getSourceType(Row row, ImportInfo info, ImportErrorInfo errorInfo, List<DealSourceDto> dealSources, int i)
      throws InvalidContentException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, IncorrectException, AlreadyExistException, AccessRightsException {
    Cell type = row.getCell(info.getCellNum() - 1);
    if (type == null || type.getStringCellValue().trim().isEmpty()) {
      errorInfo.setErrorType(ImportErrorType.REQUIRED);
      errorInfo.setColName(errorInfo.getColName() + " name");
      errorHandler.handleError(errorInfo);
    } else {
      Parameter sourceType = importParams.getParameter(ParameterTypeEnum.DEAL_SOURCE_TYPE, errorInfo);
      if (sourceType != null) {
        dealSources.get(i).setSourceType(parameterMapper.parameterToParameterDto(sourceType));
      }
    }
  }

  //+parameters
  public void setDealMainTermsFromCell(Sheet sheet, ImportInfo info, DealDetailsDto dealDetails,
      DealOverviewFields overviewFields, List<String> mainTerms)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    Row row = sheet.getRow(info.getRowNum());
    Cell cell = row.getCell(info.getCellNum());
    String cellValue = ImportUtils.getCellValue(cell);
    String colName = sheet.getRow(headerRow).getCell(info.getCellNum()).getStringCellValue();
    ImportErrorInfo errorInfo = ImportErrorInfo.builder().importInfo(info).colName(colName)
        .cellValue(cellValue).build();
    importParams.checkRequiredFields(errorInfo, overviewFields.getMandatoryFields());
    if (this.isFieldDisplayed(colName, overviewFields) && !cellValue.trim().isEmpty()) {
      if (colName.equalsIgnoreCase("Investment thesis")) {
        dealDetails.setInvestmentThesis(cellValue);
      } else if (colName.equalsIgnoreCase("Impact thesis")) {
        dealDetails.setImpactThesis(cellValue);
      } else if (colName.equalsIgnoreCase("Use of funds")) {
        dealDetails.setUseOfFunds(cellValue);
      } else if (colName.equalsIgnoreCase("Identified risks")) {
        dealDetails.setIdentifiedRisk(cellValue);
      } else if (mainTerms.contains(colName)) {
        ParameterDto param = dealImportParameters.getStructureParameter(
            ParameterTypeEnum.MAIN_TERMS, errorInfo);
        dealDetails.getMainTerms().add(new MainTermDto(cellValue, param));
      }
    }
  }

  //Financial Structure
  public void setDealFinancialFromCell(Sheet sheet, ImportInfo info, DealDetailsDto dealDetails,
      List<ICApprovalInstrumentTypeDto> icApprovalInstTypes, Set<IcApprovalDto> icApprovals,
      DealOverviewFields overviewFields)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    Row row = sheet.getRow(info.getRowNum());
    Cell cell = row.getCell(info.getCellNum());
    String cellValue = ImportUtils.getCellValue(cell);
    String colName = sheet.getRow(headerRow).getCell(info.getCellNum()).getStringCellValue();
    ImportErrorInfo errorInfo = ImportErrorInfo.builder().importInfo(info).colName(colName)
        .cellValue(cellValue).build();
    importParams.checkRequiredFields(errorInfo, overviewFields.getMandatoryFields());
    if (this.isFieldDisplayed(colName, overviewFields) && !cellValue.trim().isEmpty()) {
      if (colName.equalsIgnoreCase("IC Approval")) {
        if (cellValue.equalsIgnoreCase("Yes")) {
          dealDetails.setIcApproval(true);
        } else if (cellValue.equalsIgnoreCase("No")) {
          dealDetails.setIcApproval(false);
        } else {
          errorInfo.setErrorType(ImportErrorType.YESNO);
          errorHandler.handleError(errorInfo);
        }
      } else {
        ICApprovalInstrumentTypeDto icApprovalInstType = dealImportParameters.getICApprovalInstType(
            icApprovalInstTypes, errorInfo.getColName().replaceAll(RegexConstants.TEXT_IN_PARENTHESES, ""));
        if (icApprovalInstType != null) {
          IcApprovalDto icApproval = dealImportParameters.getIcApprovalByInstrumentType(
              icApprovalInstType, icApprovals);
          if (icApproval != null) {
            Double doubleVal = importParams.getNumValue(errorInfo,
                ImportUtils.getNumericValue(cell));
            if (errorInfo.getColName().contains("(in Lcy)")) {
              icApproval.setLcyValue(doubleVal);
            } else if (errorInfo.getColName().contains("(in Fcy)")) {
              icApproval.setFcyValue(doubleVal);
            }
          }
        }
      }
    }
  }

  public boolean isFieldDisplayed(String colName, DealOverviewFields overviewFields) {
    if (overviewFields.getFields() != null && overviewFields.getFields().contains(colName)) {
      return overviewFields.getDisplayedFields().contains(colName);
    } else {
      return true;
    }
  }
}
