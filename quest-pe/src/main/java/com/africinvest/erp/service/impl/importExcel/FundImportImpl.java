package com.africinvest.erp.service.impl.importExcel;

import com.africinvest.erp.converters.mappers.FundMapper;
import com.africinvest.erp.converters.mappers.formBuilder.SubmittedFormMapper;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.formBuilder.CustomField;
import com.africinvest.erp.domain.formBuilder.CustomFieldValue;
import com.africinvest.erp.domain.formBuilder.SubmittedForm;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.formBuilder.CustomFieldDto;
import com.africinvest.erp.dto.formBuilder.SubmittedFormDto;
import com.africinvest.erp.dto.fund.FundDto;
import com.africinvest.erp.dto.importExcel.*;
import com.africinvest.erp.dto.importExcel.fund.ExtractedFundDto;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.exception.*;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.service.Fund.IFundService;
import com.africinvest.erp.service.exportExcelCSV.IDataValidationService;
import com.africinvest.erp.service.formBuilder.ISubmittedFormService;
import com.africinvest.erp.service.impl.exportExcelCSV.TemplateGenerationServiceImpl;
import com.africinvest.erp.service.importExcel.IDynamicErrorHandling;
import com.africinvest.erp.service.importExcel.IFundImport;
import com.africinvest.erp.service.importExcel.IImportService;
import com.africinvest.utils.ImportNotificationUtilService;
import com.africinvest.utils.ImportUtils;
import com.africinvest.utils.TemplateExportHeaderUtils;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.apache.poi.ss.usermodel.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FundImportImpl implements IFundImport {

  private static final ImportTypeEnum importTypeEnum = ImportTypeEnum.FUND;
  public static final Integer MAX_ROWS = (Integer) ImportUtils.getImportInfo(importTypeEnum,
      ImportInfoEnum.MAX_ROWS);
  private final int headerRow = (Integer) ImportUtils.getImportInfo(importTypeEnum,
      ImportInfoEnum.TEMPLATE_HEADERS_ROW);
  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final IFundService fundService;
  private final FundRepository fundRepository;
  private final FundMapper fundMapper;
  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository;
  private final FundImportParameters fundImportParameters;
  private final ImportNotificationUtilService notificationUtil;
  private final IDynamicErrorHandling errorHandler;
  private final IImportService importService;
  private final ImportCheckDataService importCheckDataService;
  private final ImportParameters importParameters;
  private final TemplateGenerationServiceImpl templateGenerationService;
  private final CustomFieldImportParameters customFieldImportParameters;
  private final IDataValidationService dataValidationService;
  private final ISubmittedFormService submittedFormService;
  private final SubmittedFormMapper submittedFormMapper;
  private final AccessRightsImportParameters accessRightsImportParameters;
  private final AllGeneralImportParameters allGeneralImportParameters;

  @Override
  public void importFunds(File file, AIUser user) throws IOException {
    try {
      LinkedHashMap<Fund, ImportInfoDto> generatedFunds = sheetToFunds(new FileInputStream(file), user, false);
      List<Fund> fundsToImport = generatedFunds.keySet().stream().toList();
      if (!fundsToImport.isEmpty()) {
        List<Fund> savedFunds = saveFundsList(fundsToImport);
        List<AfricinvestEntitySummary> africinvestEntitySummaries = new ArrayList<>();
        for (Fund fund : savedFunds) {
          AfricinvestEntitySummary fundSummary = new AfricinvestEntitySummary(fund.getId(),
              fund.getShortName(), AfricinvestEntityEnumType.FUND, "FUND");
          fundSummary.setAfricinvestEntity(fund);
          africinvestEntitySummaries.add(fundSummary);
        }
        africinvestEntitySummaryRepository.saveAll(africinvestEntitySummaries);
        this.notificationUtil.sendSuccessNotification(file.getName(), importTypeEnum, user);
      } else {
        notificationUtil.fileErrorNotification(importTypeEnum, ImportErrorType.EMPTYSHEET, user);
      }
    } catch (SecurityException | NotUniqueResultException | InvalidContentException |
             ResultNotFoundException | MandatoryFieldException | IOException | BooleanException |
             IncorrectException | AlreadyExistException | InvalidFormatException | AccessRightsException e) {
      logger.error("An error occurred", e);
    }
    Files.deleteIfExists(file.toPath());
  }

  public List<Fund> saveFundsList(List<Fund> fundsToImport) {
    List<SubmittedFormDto> submittedFormDtos = fundsToImport.stream()
        .filter(fund -> fund.getSubmittedForm() != null)
        .map(fund -> submittedFormMapper.submittedFormToSubmittedFormDto(fund.getSubmittedForm()))
        .collect(Collectors.toList());

    List<SubmittedForm> savedSubmittedForms = submittedFormService.saveAllSubmittedForms(submittedFormDtos);

    int savedIndex = 0;
    for (Fund fund : fundsToImport) {
      if (fund.getSubmittedForm() != null) {
        fund.setSubmittedForm(savedSubmittedForms.get(savedIndex++));
      } else {
        fund.setSubmittedForm(null);
      }
    }
    return (List<Fund>) fundRepository.saveAll(fundsToImport);
  }

  @Override
  public List<EnabledEntity> saveFundsDynamic(Long templateId, Long fileId,
      List<ExtractedFundDto> fundsInfo, List<EnabledEntity> enabledEntities,
      List<String> selectedSheets, List<String> selectedColumns, AIUser user)
      throws IOException, InvalidFormatException {
    Workbook templateWorkbook = ImportUtils.getWorkbook(importService.getFileInputStream(templateId));
    Workbook fileWorkbook = ImportUtils.getWorkbook(importService.getFileInputStream(fileId));
    Sheet templateSheet = templateWorkbook.getSheetAt(1);
    ArrayList<Integer> deletedRows = new ArrayList<>();
    for (ExtractedFundDto info : fundsInfo) {
      fundService.saveFund(info.getEntity());
      deletedRows.add(info.getRow());
    }
    ImportUtils.removeRowsAndShift(templateSheet, fileWorkbook, selectedSheets, selectedColumns,
        deletedRows, enabledEntities);
    importService.writeWorkbooks(templateId, fileId, templateWorkbook, fileWorkbook);
    this.notificationUtil.sendImportNotification(fundsInfo.isEmpty(), importTypeEnum, user);
    return enabledEntities;
  }

  public FundDto setFundDto(Fund fund) {
    return fundMapper.fundToFundDto(fund);
  }

  @Override
  public List<ExtractedFundDto> getFundsDynamic(Long id, AIUser user) {
    InputStream fileInputStream = importService.getFileInputStream(id);
    List<ExtractedFundDto> fundsToImport = new ArrayList<>();
    try {
      LinkedHashMap<Fund, ImportInfoDto> generatedFunds = this.sheetToFunds(fileInputStream, user, true);
      for (Map.Entry<Fund, ImportInfoDto> entry : generatedFunds.entrySet()) {
        ExtractedFundDto extractedFundDto = new ExtractedFundDto(this.setFundDto(entry.getKey()),
            entry.getValue().getRow(), entry.getValue().getErrors());
        fundsToImport.add(extractedFundDto);
      }
    } catch (SecurityException | NotUniqueResultException | InvalidContentException |
             ResultNotFoundException | MandatoryFieldException | IOException | BooleanException |
             IncorrectException | AlreadyExistException | InvalidFormatException | AccessRightsException e) {
      logger.error("An error occurred", e);
    }
    return fundsToImport;
  }

  public LinkedHashMap<Fund, ImportInfoDto> sheetToFunds(InputStream fileInputStream, AIUser user, boolean isDynamic)
      throws NotUniqueResultException, InvalidContentException, ResultNotFoundException, MandatoryFieldException, SecurityException, IOException, BooleanException, IncorrectException, AlreadyExistException, InvalidFormatException, AccessRightsException {
    Workbook workbook = WorkbookFactory.create(fileInputStream);
    Sheet sheet = ImportUtils.getSheet(workbook, (String) ImportUtils.getImportInfo(importTypeEnum, ImportInfoEnum.SHEET_NAME));
    fileInputStream.close();
    workbook.close();
    if (sheet == null) {
      notificationUtil.fileErrorNotification(importTypeEnum, ImportErrorType.WRONG_TEMPLATE, user);
      return new LinkedHashMap<>();
    } else {
      return getAllFundsFromSheet(sheet, user, isDynamic);
    }
  }

  public LinkedHashMap<Fund, ImportInfoDto> getAllFundsFromSheet(Sheet sheet, AIUser user,
      boolean isDynamic)
      throws SecurityException, IOException, MandatoryFieldException, ResultNotFoundException, NotUniqueResultException, InvalidContentException, IncorrectException, BooleanException, AlreadyExistException, AccessRightsException {
    int colNumber = sheet.getRow(headerRow).getLastCellNum();
    LinkedHashMap<Fund, ImportInfoDto> funds = new LinkedHashMap<>();
    if (ImportUtils.isSheetEmpty(sheet)) {
      notificationUtil.fileErrorNotification(importTypeEnum, ImportErrorType.EMPTYSHEET, user);
    } else {
      List<String> requiredHeaders = TemplateExportHeaderUtils.getRequiredHeaders(dataValidationService.getTemplateHeaders(importTypeEnum));
      List<CustomFieldDto> customFieldDtos = templateGenerationService.getCustomFieldsByImportType(importTypeEnum);
      Map<String, Set<String>> namesAndShortNames = new HashMap<>(
          Map.of("name", new HashSet<>(), "shortName", new HashSet<>()));
      for (int i = headerRow + 1; i <= MAX_ROWS + headerRow + 1; i++) {
        if (!ImportUtils.isRowEmpty(sheet.getRow(i))) {
          List<CustomField> customFields = templateGenerationService.customFieldDtosToCustomFields(customFieldDtos);
          List<CustomFieldValue> customFieldValues = new ArrayList<>();
          List<ImportErrorDto> errorsList = new ArrayList<>();
          Fund fund = new Fund();
          for (int j = 0; j < colNumber; j++) {
            ImportInfo info = new ImportInfo(importTypeEnum, isDynamic, errorsList, i, j, user);
            this.setFundFieldFromCell(sheet, info, fund, namesAndShortNames,
                requiredHeaders, customFields, customFieldValues);
          }
          if (fund.getName() != null) {
            namesAndShortNames.get("name").add(fund.getName());
          }
          if (fund.getShortName() != null) {
            namesAndShortNames.get("shortName").add(fund.getShortName());
          }
          ImportInfoDto importInfo = new ImportInfoDto(i, errorsList);
          fund.setSubmittedForm(customFieldImportParameters.getSubmittedFormByValues(customFieldValues));
          funds.put(fund, importInfo);
        }
      }
    }
    return funds;
  }

  public void setFundFieldFromCell(Sheet sheet, ImportInfo importInfo, Fund fund,
      Map<String, Set<String>> namesAndShortNames,
      List<String> requiredHeaders, List<CustomField> customFields, List<CustomFieldValue> customFieldValues)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    Row row = sheet.getRow(importInfo.getRowNum());
    Cell cell = row.getCell(importInfo.getCellNum());
    String cellValue = ImportUtils.getCellValue(cell);
    String colName = sheet.getRow(headerRow).getCell(importInfo.getCellNum()).getStringCellValue()
        .trim().replace(" (*)", "");
    ImportErrorInfo errorInfo = ImportErrorInfo.builder()
        .importInfo(importInfo).colName(colName).cellValue(cellValue)
        .build();
    importParameters.checkRequiredFields(errorInfo, requiredHeaders);
    if (!cellValue.trim().isEmpty()) {
      if (colName.equalsIgnoreCase("Fund Full Name")) {
        setName(fund, namesAndShortNames, cellValue, errorInfo);
      } else if (colName.equalsIgnoreCase("Short Name")) {
        setShortName(fund, namesAndShortNames, cellValue, errorInfo);
      } else if (colName.equalsIgnoreCase("Fund Type")) {
        fund.setFundType(fundImportParameters.getFundType(errorInfo));
      } else if (colName.equalsIgnoreCase("Fund Status")) {
        fund.setFundStatusParameter(fundImportParameters.getFundStatus(errorInfo));
      } else if (colName.equalsIgnoreCase("Currency")) {
        fund.setCurrency(allGeneralImportParameters.getCurrency(errorInfo));
      } else if (colName.equalsIgnoreCase("Region 1") ||
          colName.equalsIgnoreCase("Region 2") || colName.equalsIgnoreCase("Region 3")) {
        setFundRegion(fund, errorInfo);
      } else if (colName.equalsIgnoreCase("Fund Owner 1") || colName.equalsIgnoreCase("Fund Owner 2")
          || colName.equalsIgnoreCase("Fund Owner 3")) {
        setFundOwners(fund, errorInfo);
      } else if (colName.equalsIgnoreCase("Fund's Juridiction")) {
        fund.setJuridiction(cellValue);
      } else if (colName.equalsIgnoreCase("Legal Form")) {
        fund.setLegalForm(fundImportParameters.getFundLegalForm(errorInfo));
      } else if (colName.equalsIgnoreCase("Legal Representative(s)")) {
        setLegalRepresentative(importInfo, fund, row, errorInfo);
      } else if (colName.equalsIgnoreCase("Incorporation Number")) {
        if (importCheckDataService.checkNumeric(errorInfo)) {
          fund.setIncorporationNumber(cellValue);
        }
      } else if (colName.equalsIgnoreCase("Management Company")) {
        AfricinvestEntity company = accessRightsImportParameters.getCompany(errorInfo, true);
        if (company != null) {
          fund.setManagementCompany(Collections.singleton(company));
        }
      } else if (colName.equalsIgnoreCase("Dropbox Link")) {
        fund.setLinkToDocument(cellValue);
      } else if (colName.equalsIgnoreCase("Mgt.Fees investing period")) {
        fund.setMgtFeesCommitmentPeriod(cellValue);
      } else if (colName.equalsIgnoreCase("Cap. on Fund Expenses")) {
        fund.setCapOnFundExpenses(cellValue);
      } else if (colName.equalsIgnoreCase("Cap. on Organisational Expenses")) {
        fund.setCapOnOrganisationalExpenses(cellValue);
      } else if (colName.equalsIgnoreCase("Mgt.Fees divesting period")) {
        fund.setMgtFeesPostCommitmentPeriod(cellValue);
      } else if (colName.equalsIgnoreCase("Cap. on Broken Deal Fees")) {
        fund.setCapOnBrokenDealFees(cellValue);
      } else if (colName.equalsIgnoreCase("Hurdle Rate(%)")) {
        fund.setHurdleRate(cellValue);
      } else if (colName.equalsIgnoreCase("LP/GP Split (%)")) {
        fund.setLpLgSplitPercent(cellValue);
      } else if (colName.equalsIgnoreCase("Carried Interest Arrangement")) {
        fund.setCarriedInterestArrangement(cellValue);
      }
    }
    customFieldImportParameters.setCustomFieldsValuesFromCell(colName, cell, customFieldValues, customFields, errorInfo);
  }

  public void setLegalRepresentative(ImportInfo importInfo, Fund fund, Row row, ImportErrorInfo errorInfo)
      throws InvalidContentException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, IncorrectException, AlreadyExistException, AccessRightsException {
    Cell previousCell = row.getCell(importInfo.getCellNum() - 1);
    if (previousCell == null || previousCell.getStringCellValue().isEmpty()) {
      errorInfo.setErrorType(ImportErrorType.REQUIRED);
      errorInfo.setColName(errorInfo.getColName() + " type");
      errorHandler.handleError(errorInfo);
    } else {
      String legalRepresentativeType = previousCell.getStringCellValue().trim();
      fund.setLegalRepresentative(
          accessRightsImportParameters.getUserContact(errorInfo, legalRepresentativeType));
    }
  }

  public void setFundOwners(Fund fund, ImportErrorInfo errorInfo)
      throws MandatoryFieldException, IOException, ResultNotFoundException, NotUniqueResultException, InvalidContentException, IncorrectException, BooleanException, AlreadyExistException, AccessRightsException {
    AIUser fundOwner = allGeneralImportParameters.getOwner(errorInfo);
    if (fundOwner != null) {
      if (fund.getFundOwners().contains(fundOwner)) {
        errorInfo.setErrorType(ImportErrorType.DUPLICATED);
        errorHandler.handleError(errorInfo);
      }
      fund.getFundOwners().add(fundOwner);
    }
  }

  public void setFundRegion(Fund fund, ImportErrorInfo errorInfo)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    Location region = allGeneralImportParameters.getCountry(errorInfo);
    if (region != null) {
      if (fund.getFundRegion().contains(region)) {
        errorInfo.setErrorType(ImportErrorType.UNIQUEREGION);
        errorHandler.handleError(errorInfo);
      }
      fund.getFundRegion().add(region);
    }
  }

  public void setShortName(Fund fund, Map<String, Set<String>> namesAndShortNames, String cellValue, ImportErrorInfo errorInfo)
      throws InvalidContentException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, IncorrectException, AlreadyExistException, AccessRightsException {
    if (fundImportParameters.checkShortNameExistence(cellValue,
        namesAndShortNames.get("shortName"))) {
      errorInfo.setErrorType(ImportErrorType.DUPLICATED);
      errorHandler.handleError(errorInfo);
    }
    fund.setShortName(cellValue);
  }

  public void setName(Fund fund, Map<String, Set<String>> namesAndShortNames, String cellValue, ImportErrorInfo errorInfo)
      throws InvalidContentException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, IncorrectException, AlreadyExistException, AccessRightsException {
    if (fundImportParameters.checkNameExistence(cellValue, namesAndShortNames.get("name"))) {
      errorInfo.setErrorType(ImportErrorType.DUPLICATED);
      errorHandler.handleError(errorInfo);
    }
    fund.setName(cellValue);
  }
}
