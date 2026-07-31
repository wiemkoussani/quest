package com.africinvest.erp.service.impl.importExcel;

import com.africinvest.erp.converters.mappers.InvestorMapper;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.crm.Address;
import com.africinvest.erp.domain.formBuilder.CustomField;
import com.africinvest.erp.domain.formBuilder.CustomFieldValue;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.formBuilder.CustomFieldDto;
import com.africinvest.erp.dto.importExcel.*;
import com.africinvest.erp.dto.importExcel.investor.ExtractedInvestorDto;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.InvestorStatusEnum;
import com.africinvest.erp.enumerations.InvestorTypeEnum;
import com.africinvest.erp.exception.*;
import com.africinvest.erp.service.Investor.IInvestorService;
import com.africinvest.erp.service.exportExcelCSV.IDataValidationService;
import com.africinvest.erp.service.impl.exportExcelCSV.TemplateGenerationServiceImpl;
import com.africinvest.erp.service.importExcel.IDynamicErrorHandling;
import com.africinvest.erp.service.importExcel.IImportService;
import com.africinvest.erp.service.importExcel.IInvestorImport;
import com.africinvest.utils.DateUtileService;
import com.africinvest.utils.ImportNotificationUtilService;
import com.africinvest.utils.ImportUtils;
import com.africinvest.utils.TemplateExportHeaderUtils;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.apache.poi.ss.usermodel.*;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class InvestorImportImpl implements IInvestorImport {

  private static final ImportTypeEnum importTypeEnum = ImportTypeEnum.INVESTOR;
  public static final Integer MAX_ROWS = (Integer) ImportUtils.getImportInfo(importTypeEnum,
      ImportInfoEnum.MAX_ROWS);
  private final Integer headerRow = (Integer) ImportUtils.getImportInfo(importTypeEnum,
      ImportInfoEnum.TEMPLATE_HEADERS_ROW);
  private final org.slf4j.Logger logger = LoggerFactory.getLogger(this.getClass());
  private final TemplateGenerationServiceImpl templateGenerationService;
  private final CustomFieldImportParameters customFieldImportParameters;
  private final IDataValidationService dataValidationService;
  private final DateUtileService dateUtileService;
  private final ImportParameters importParams;
  private final InvestorImportParameters investorImportParams;
  private final IDynamicErrorHandling errorHandler;
  private final ImportNotificationUtilService notificationUtil;
  private final IImportService importService;
  private final InvestorMapper investorMapper;
  private final IInvestorService investorService;
  private final AllGeneralImportParameters allGeneralImportParameters;
  @Value("${application.temporaryFileImport}")
  private String importPath;

  @Override
  @Transactional
  public void importInvestors(File file, AIUser user) throws IOException {
    try {
      LinkedHashMap<Investor, ImportInfoDto> generatedInvestors = sheetToInvestors(new FileInputStream(file), user,
          false);
      List<Investor> investorsToImport = generatedInvestors.keySet().stream().toList();
      if (!investorsToImport.isEmpty()) {
        investorsToImport.forEach(
            investor -> investorService.saveInvestor(
                investorMapper.investorToInvestorDto(investor)));
        this.notificationUtil.sendSuccessNotification(file.getName(), importTypeEnum, user);
      } else {
        notificationUtil.fileErrorNotification(importTypeEnum, ImportErrorType.EMPTYSHEET, user);
      }
    } catch (SecurityException | NotUniqueResultException | InvalidContentException | ResultNotFoundException | MandatoryFieldException |
             IOException | IncorrectException | BooleanException | AlreadyExistException | InvalidFormatException | AccessRightsException
        e) {
      logger.error("An error occurred", e);
    }
    Files.deleteIfExists(file.toPath());
  }

  @Override
  public List<EnabledEntity> saveInvestorsDynamic(Long templateId, Long fileId,
      List<ExtractedInvestorDto> entities, List<EnabledEntity> enabledEntities,
      List<String> selectedSheets, List<String> selectedColumns, AIUser user)
      throws IOException, InvalidFormatException {
    Workbook templateWorkbook = ImportUtils.getWorkbook(importService.getFileInputStream(templateId));
    Workbook fileWorkbook = ImportUtils.getWorkbook(importService.getFileInputStream(fileId));
    Sheet templateSheet = templateWorkbook.getSheetAt(1);
    ArrayList<Integer> deletedRows = new ArrayList<>();
    for (ExtractedInvestorDto info : entities) {
      investorService.saveInvestor(info.getEntity());
      deletedRows.add(info.getRow());
    }
    ImportUtils.removeRowsAndShift(templateSheet, fileWorkbook, selectedSheets, selectedColumns,
        deletedRows, enabledEntities);
    importService.writeWorkbooks(templateId, fileId, templateWorkbook, fileWorkbook);
    this.notificationUtil.sendImportNotification(entities.isEmpty(), importTypeEnum, user);
    return enabledEntities;
  }

  @Override
  public List<ExtractedInvestorDto> getInvestorsDynamic(Long id, AIUser user) {
    InputStream fileInputStream = importService.getFileInputStream(id);
    List<ExtractedInvestorDto> investorsToImport = new ArrayList<>();
    try {
      LinkedHashMap<Investor, ImportInfoDto> generated = this.sheetToInvestors(fileInputStream, user, true);
      for (Map.Entry<Investor, ImportInfoDto> entry : generated.entrySet()) {
        ExtractedInvestorDto extractedInvestorDto = new ExtractedInvestorDto(
            investorMapper.investorToInvestorDto(entry.getKey()), entry.getValue().getRow(),
            entry.getValue().getErrors());
        investorsToImport.add(extractedInvestorDto);
      }
    } catch (SecurityException | NotUniqueResultException | InvalidContentException |
             ResultNotFoundException | MandatoryFieldException | IOException | BooleanException |
             IncorrectException | AlreadyExistException | AccessRightsException e) {
      logger.error("An error occurred", e);
    } catch (InvalidFormatException e) {
      throw new RuntimeException(e);
    }
    return investorsToImport;
  }

  private LinkedHashMap<Investor, ImportInfoDto> sheetToInvestors(InputStream fileInputStream, AIUser user,
      boolean isDynamic)
      throws NotUniqueResultException, ResultNotFoundException, InvalidContentException, SecurityException, IOException, MandatoryFieldException, IncorrectException, BooleanException, AlreadyExistException, InvalidFormatException, AccessRightsException {
    Workbook workbook = WorkbookFactory.create(fileInputStream);
    Sheet sheet = ImportUtils.getSheet(workbook, (String) ImportUtils.getImportInfo(importTypeEnum, ImportInfoEnum.SHEET_NAME));
    fileInputStream.close();
    workbook.close();
    if (sheet == null) {
      notificationUtil.fileErrorNotification(importTypeEnum, ImportErrorType.WRONG_TEMPLATE, user);
      return new LinkedHashMap<>();
    } else {
      return getAllInvestorsFromSheet(sheet, user, isDynamic);
    }
  }

  private LinkedHashMap<Investor, ImportInfoDto> getAllInvestorsFromSheet(Sheet sheet, AIUser user,
      boolean isDynamic)
      throws SecurityException, IOException, MandatoryFieldException, ResultNotFoundException,
      NotUniqueResultException, InvalidContentException, IncorrectException, BooleanException, AlreadyExistException, AccessRightsException {
    int colNumber = sheet.getRow(headerRow).getLastCellNum();
    LinkedHashMap<Investor, ImportInfoDto> investors = new LinkedHashMap<>();
    if (ImportUtils.isSheetEmpty(sheet)) {
      notificationUtil.fileErrorNotification(importTypeEnum, ImportErrorType.EMPTYSHEET, user);
    } else {
      List<String> requiredHeaders = TemplateExportHeaderUtils.getRequiredHeaders(dataValidationService.getTemplateHeaders(importTypeEnum));
      List<CustomFieldDto> customFieldDtos = templateGenerationService.getCustomFieldsByImportType(importTypeEnum);
      for (int i = headerRow + 1; i <= MAX_ROWS + headerRow + 1; i++) {
        if (!ImportUtils.isRowEmpty(sheet.getRow(i))) {
          List<CustomField> customFields = templateGenerationService.customFieldDtosToCustomFields(customFieldDtos);
          List<CustomFieldValue> customFieldValues = new ArrayList<>();
          List<ImportErrorDto> errorsList = new ArrayList<>();
          Investor investor = new Investor();
          Address address = new Address();
          for (int j = 0; j < colNumber; j++) {
            ImportInfo info = new ImportInfo(importTypeEnum, isDynamic, errorsList, i, j, user);
            this.setInvestorFromCell(sheet, info, investor, address, requiredHeaders, customFields, customFieldValues);
          }
          ImportInfoDto importInfo = new ImportInfoDto(i, errorsList);
          investor.setCreationDate(new Date());
          investor.setStatus(InvestorStatusEnum.PROSPECTIVE_INVESTOR);
          investor.setFullAddress(address);
          investor.setAddresses(List.of(address));
          investor.setSubmittedForm(customFieldImportParameters.getSubmittedFormByValues(customFieldValues));
          investors.put(investor, importInfo);
        }
      }
    }
    return investors;
  }

  private void setInvestorFromCell(Sheet sheet, ImportInfo importInfo, Investor investor,
      Address address, List<String> requiredHeaders, List<CustomField> customFields, List<CustomFieldValue> customFieldValues)
      throws IOException, ResultNotFoundException, NotUniqueResultException, MandatoryFieldException, InvalidContentException, IncorrectException, BooleanException, AlreadyExistException, AccessRightsException {
    Row row = sheet.getRow(importInfo.getRowNum());
    Cell cell = row.getCell(importInfo.getCellNum());
    String cellValue = ImportUtils.getCellValue(cell);
    String colName = sheet.getRow(headerRow).getCell(importInfo.getCellNum()).getStringCellValue()
        .trim().replace(" (*)", "");
    ImportErrorInfo errorInfo = ImportErrorInfo.builder()
        .importInfo(importInfo).colName(colName).cellValue(cellValue)
        .build();
    importParams.checkRequiredFields(errorInfo, requiredHeaders);
    if (!cellValue.trim().isEmpty()) {
      if (colName.equalsIgnoreCase("Investor Name")) {
        setInvestorName(importInfo, investor, row, errorInfo);
      } else if (colName.equalsIgnoreCase("Target countries")) {
        Location country = allGeneralImportParameters.getCountry(errorInfo);
        List<Location> targetCountries = country == null ? new ArrayList<>() : List.of(country);
        investor.setCountries(targetCountries);
      } else if (colName.equalsIgnoreCase("Investor category")) {
        Parameter category = investorImportParams.getInvestorCategory(errorInfo);
        investor.setInvestorCategory(category);
      } else if (colName.equalsIgnoreCase("Investor Owner 1")
          || colName.equalsIgnoreCase("Investor Owner 2")
          || colName.equalsIgnoreCase("Investor Owner 3")) {
        addInvestorOwner(investor, errorInfo);
      } else if (colName.equalsIgnoreCase("Website")) {
        investor.setWebsite(cellValue);
      } else if (colName.equalsIgnoreCase("About")) {
        investor.setAbout(cellValue);
      } else if (colName.equalsIgnoreCase("Establishment Date")) {
        Date date = dateUtileService.getDateValueAndHandleError(errorInfo, cell);
        investor.setEstablishmentDate(date);
      } else if (colName.equalsIgnoreCase("AUM ($M)")) {
        Double doubleVal = importParams.getNumValue(errorInfo, ImportUtils.getNumericValue(cell));
        investor.setAum(doubleVal == null ? 0 : doubleVal.longValue());
      } else if (colName.equalsIgnoreCase("Investor")) {
        InvestorTypeEnum type = investorImportParams.getInvestorType(errorInfo);
        investor.setInvestorType(type);
      } else if (colName.equalsIgnoreCase("Other Fund Exposure")) {
        investor.setOtherFundExposure(cellValue);
      } else if (colName.equalsIgnoreCase("Placement agent")) {
        setPlacementAgent(importInfo, investor, row, errorInfo);
      } else if (colName.equalsIgnoreCase("Address")) {
        address.setAddress(cellValue);
      } else if (colName.equalsIgnoreCase("City")) {
        address.setCity(cellValue);
      } else if (colName.equalsIgnoreCase("Country")) {
        Location country = allGeneralImportParameters.getCountry(errorInfo);
        address.setCountry(country);
      } else if (colName.equalsIgnoreCase("State")) {
        address.setState(cellValue);
      } else if (colName.equalsIgnoreCase("Zip code")) {
        address.setZip(cellValue);
      } else if (colName.equalsIgnoreCase("Active PE Investor")) {
        Boolean boolVal = importParams.getBooleanValue(errorInfo);
        investor.setActivePeInvestor(boolVal);
      } else if (colName.equalsIgnoreCase("Impact Investor")) {
        Boolean boolVal = importParams.getBooleanValue(errorInfo);
        investor.setImpactInvestor(boolVal);
      } else if (colName.equalsIgnoreCase("Active Debt Investor/Provider")) {
        Boolean boolVal = importParams.getBooleanValue(errorInfo);
        investor.setActiveDebtInvestorProvider(boolVal);
      } else if (colName.equalsIgnoreCase("Africa Investor")) {
        Boolean boolVal = importParams.getBooleanValue(errorInfo);
        investor.setAfricaInvestor(boolVal);
      } else if (colName.equalsIgnoreCase("Active VC Investor")) {
        Boolean boolVal = importParams.getBooleanValue(errorInfo);
        investor.setActiveVcInvestor(boolVal);
      } else if (colName.equalsIgnoreCase("Confidential")) {
        boolean boolVal = importParams.getBooleanValueDefaultFalse(errorInfo);
        investor.setConfidential(boolVal);
      }
    }
    customFieldImportParameters.setCustomFieldsValuesFromCell(colName, cell, customFieldValues, customFields, errorInfo);
  }

  public void setPlacementAgent(ImportInfo importInfo, Investor investor, Row row, ImportErrorInfo errorInfo)
      throws InvalidContentException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, IncorrectException, AlreadyExistException, AccessRightsException {
    Cell placementAgentType = row.getCell(importInfo.getCellNum() - 1);
    if (placementAgentType == null || placementAgentType.getStringCellValue().trim()
        .isEmpty()) {
      errorInfo.setErrorType(ImportErrorType.REQUIRED);
      errorInfo.setColName(errorInfo.getColName() + " type");
      errorHandler.handleError(errorInfo);
    } else {
      String placementAgentTypeString = placementAgentType.getStringCellValue().trim();
      List<AfricinvestEntity> placementAgentTypes = investorImportParams.getPlacementAgent(
          errorInfo, placementAgentTypeString);
      investor.setPlacementAgent(placementAgentTypes);
    }
  }

  public void addInvestorOwner(Investor investor, ImportErrorInfo errorInfo)
      throws MandatoryFieldException, IOException, ResultNotFoundException, NotUniqueResultException, InvalidContentException, IncorrectException, BooleanException, AlreadyExistException, AccessRightsException {
    AIUser investorOwner = allGeneralImportParameters.getOwner(errorInfo);
    if (investorOwner != null) {
      if (investor.getInvestorOwners().contains(investorOwner)) {
        errorInfo.setErrorType(ImportErrorType.DUPLICATED);
        errorHandler.handleError(errorInfo);
      }
      investor.getInvestorOwners().add(investorOwner);
    }
  }

  public void setInvestorName(ImportInfo importInfo, Investor investor, Row row, ImportErrorInfo errorInfo)
      throws InvalidContentException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, IncorrectException, AlreadyExistException, AccessRightsException {
    Cell investorType = row.getCell(importInfo.getCellNum() - 1);
    if (investorType == null || investorType.getStringCellValue().trim()
        .isEmpty()) {
      errorInfo.setErrorType(ImportErrorType.REQUIRED);
      errorInfo.setColName(errorInfo.getColName() + " type");
      errorHandler.handleError(errorInfo);
    } else {
      String investorTypeString = investorType.getStringCellValue().trim();
      AfricinvestEntityEnumType investorEntityEnumType = investorImportParams.getInvestorEntityEnumType(investorTypeString);
      AfricinvestEntity investorEntity = investorImportParams.getInvestorEntity(errorInfo, investorTypeString);
      investor.setInvestorEntityType(investorEntityEnumType);
      investor.setInvestorEntity(investorEntity.getSummary());
    }
  }

}
