package com.africinvest.erp.service.impl.importExcel;

import com.africinvest.erp.converters.mappers.FundCashflowMapper;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.fund.CashflowFieldSingularValue;
import com.africinvest.erp.domain.fund.CashflowFieldValues;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.fund.FundCashflow;
import com.africinvest.erp.domain.parameter.CashflowFields;
import com.africinvest.erp.domain.parameter.InvestementCashflowType;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.fund.FundCashflowDto;
import com.africinvest.erp.dto.importExcel.*;
import com.africinvest.erp.dto.importExcel.fundCashFlow.ExtractedFundCashFlowDto;
import com.africinvest.erp.enumerations.CurrencyEnum;
import com.africinvest.erp.exception.*;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.fund.FundCashflowRepository;
import com.africinvest.erp.repository.parameter.CashflowFieldsRepository;
import com.africinvest.erp.service.Fund.IFundCashflowService;
import com.africinvest.erp.service.accessRights.IAccessRightsSpecificationService;
import com.africinvest.erp.service.importExcel.IDynamicErrorHandling;
import com.africinvest.erp.service.importExcel.IFundCashFlowValuationImport;
import com.africinvest.erp.service.importExcel.IImportService;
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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FundCashFlowValuationImportImpl implements IFundCashFlowValuationImport {

  public static final int CELL_NUM = 6;
  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final FundCashflowMapper fundCashflowMapper;
  private final DateUtileService dateUtileService;
  private final CashflowFieldsRepository cashflowFieldsRepository;
  private final FundCashflowRepository fundCashflowRepo;
  private final ImportNotificationUtilService notificationUtil;
  private final IDynamicErrorHandling errorHandler;
  private final FundCashFlowImportParameters cashFlowImportParameters;
  private final IFundCashflowService fundCashflowService;
  private final IImportService importService;
  private final ImportParameters importParameters;
  private final AccessRightsImportParameters accessRightsImportParameters;
  private final AllGeneralImportParameters allGeneralImportParameters;
  private final DealRepository dealRepository;
  private final IAccessRightsSpecificationService accessRightsSpecificationService;


  @Transactional
  public void importFundCashFlows(File file, AIUser user, ImportTypeEnum importTypeEnum) throws IOException {
    try {
      LinkedHashMap<FundCashflow, ImportInfoDto> generatedContacts = this.sheetToFundCashFlows(new FileInputStream(file),
          user, false, importTypeEnum);
      List<FundCashflow> fundCashFlowsToImport = generatedContacts.keySet().stream().toList();
      if (!fundCashFlowsToImport.isEmpty()) {
        fundCashFlowsToImport.forEach(
            fundCashFlow -> fundCashflowService.saveFundCashflow(getFundCashFlowDto(fundCashFlow)));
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

  @Override
  public List<EnabledEntity> saveFundCashFlowsDynamic(Long templateId, Long fileId,
      List<ExtractedFundCashFlowDto> fundCashFlowsInfo, List<EnabledEntity> enabledEntities,
      List<String> selectedSheets, List<String> selectedColumns, AIUser user, ImportTypeEnum importTypeEnum)
      throws IOException, InvalidFormatException {
    Workbook templateWorkbook = ImportUtils.getWorkbook(importService.getFileInputStream(templateId));
    Workbook fileWorkbook = ImportUtils.getWorkbook(importService.getFileInputStream(fileId));
    Sheet templateSheet = templateWorkbook.getSheetAt(1);
    ArrayList<Integer> deletedRows = new ArrayList<>();
    for (ExtractedFundCashFlowDto info : fundCashFlowsInfo) {
      fundCashflowService.saveFundCashflow(info.getEntity());
      deletedRows.add(info.getRow());
    }
    ImportUtils.removeRowsAndShift(templateSheet, fileWorkbook, selectedSheets, selectedColumns,
        deletedRows, enabledEntities);
    importService.writeWorkbooks(templateId, fileId, templateWorkbook, fileWorkbook);
    this.notificationUtil.sendImportNotification(fundCashFlowsInfo.isEmpty(), importTypeEnum, user);
    return enabledEntities;
  }

  @Override
  public List<ExtractedFundCashFlowDto> getFundCashFlowsDynamic(Long id, AIUser user, ImportTypeEnum importTypeEnum) {
    InputStream fileInputStream = importService.getFileInputStream(id);
    List<ExtractedFundCashFlowDto> fundCashFlowsToImport = new ArrayList<>();
    try {
      LinkedHashMap<FundCashflow, ImportInfoDto> generatedFundCashFlows = this.sheetToFundCashFlows(
          fileInputStream, user, true, importTypeEnum);
      for (Map.Entry<FundCashflow, ImportInfoDto> entry : generatedFundCashFlows.entrySet()) {
        ExtractedFundCashFlowDto extractedFundCashFlowDto = new ExtractedFundCashFlowDto(
            this.getFundCashFlowDto(entry.getKey()), entry.getValue().getRow(),
            entry.getValue().getErrors());
        fundCashFlowsToImport.add(extractedFundCashFlowDto);
      }
    } catch (SecurityException | NotUniqueResultException | InvalidContentException |
             ResultNotFoundException | MandatoryFieldException | IOException | BooleanException |
             IncorrectException | AlreadyExistException | InvalidFormatException | AccessRightsException e) {
      logger.error("An error occurred", e);
    }
    return fundCashFlowsToImport;
  }

  private FundCashflowDto getFundCashFlowDto(FundCashflow fundCashflow) {
    return fundCashflowMapper.fundCashflowToFundCashflowDto(fundCashflow);
  }

  @Override
  public List<String> getCashFlowFieldsLabels() {
    return cashflowFieldsRepository.findByActiveTrueAndIsPrincipalFieldFalseOrderBySortRankAsc().stream().map(CashflowFields::getLabel).toList();
  }

  @Override
  public List<CashflowFields> getCashFlowFields() {
    return cashflowFieldsRepository.findByActiveTrueAndIsPrincipalFieldFalseOrderBySortRankAsc();
  }

  private LinkedHashMap<FundCashflow, ImportInfoDto> sheetToFundCashFlows(InputStream fileInputStream, AIUser user,
      boolean isDynamic, ImportTypeEnum importTypeEnum)
      throws NotUniqueResultException, ResultNotFoundException, MandatoryFieldException, IOException, InvalidContentException, IncorrectException, BooleanException, AlreadyExistException, InvalidFormatException, AccessRightsException {
    Workbook workbook = WorkbookFactory.create(fileInputStream);
    Sheet sheet = ImportUtils.getSheet(workbook, (String) ImportUtils.getImportInfo(importTypeEnum, ImportInfoEnum.SHEET_NAME));
    fileInputStream.close();
    workbook.close();
    if (sheet == null) {
      notificationUtil.fileErrorNotification(importTypeEnum, ImportErrorType.WRONG_TEMPLATE, user);
      return new LinkedHashMap<>();
    } else {
      return getAllFundCashFlowsFromSheet(sheet, user, isDynamic, importTypeEnum, workbook);
    }
  }

  private LinkedHashMap<FundCashflow, ImportInfoDto> getAllFundCashFlowsFromSheet(Sheet sheet,
      AIUser user, boolean isDynamic, ImportTypeEnum importTypeEnum,Workbook workbook)
      throws ResultNotFoundException, MandatoryFieldException, IOException, NotUniqueResultException, InvalidContentException, IncorrectException, BooleanException, AlreadyExistException, AccessRightsException {
    Integer MAX_ROWS = (Integer) ImportUtils.getImportInfo(importTypeEnum,
        ImportInfoEnum.MAX_ROWS);
    Integer headerRow = (Integer) ImportUtils.getImportInfo(importTypeEnum,
        ImportInfoEnum.TEMPLATE_HEADERS_ROW);
    int colNumber = sheet.getRow(0).getLastCellNum();
    LinkedHashMap<FundCashflow, ImportInfoDto> fundCashFlows = new LinkedHashMap<>();
    if (ImportUtils.isSheetEmpty(sheet)) {
      notificationUtil.fileErrorNotification(importTypeEnum, ImportErrorType.EMPTYSHEET, user);
    } else {
      List<String> requiredHeaders = TemplateExportHeaderUtils.getRequiredHeaders(
          TemplateExportHeaderUtils.getCashFlowsHeaders(new ArrayList<>()));
      List<CashflowFields> cashflowFieldsList=cashflowFieldsRepository.findByActiveTrueAndIsPrincipalFieldFalseOrderBySortRankAsc();
      List<FundCashflow> allFundCashflows=fundCashflowRepo.findAll();
      Map<String, CashflowFields> cashflowFieldsMap= new HashMap<>();
      Map<String, CashflowFields> cashflowFieldsMapWithLabelKey= new HashMap<>();

      cashflowFieldsList.forEach(cashflowFields ->
              {
                cashflowFieldsMapWithLabelKey.put(cashflowFields.getLabelKey(),cashflowFields);
                cashflowFieldsMap.put(cashflowFields.getLabel(),cashflowFields);
              }
              );
      for (int i = headerRow + 1; i <= MAX_ROWS + headerRow + 1; i++) {
        if (!ImportUtils.isRowEmpty(sheet.getRow(i))) {
          List<ImportErrorDto> errorsList = new ArrayList<>();
          FundCashflow fundCashflow = new FundCashflow();
          List<String> requiredCashFlowFields = new ArrayList<>();
          List<String> displayedCashFlowFields = new ArrayList<>();
          ImportErrorInfo errorInfo = ImportErrorInfo.builder()
              .importInfo(new ImportInfo(importTypeEnum, isDynamic, errorsList, i, CELL_NUM, user))
              .colName("Transaction Nature")
              .cellValue(sheet.getRow(i).getCell(CELL_NUM).getStringCellValue().trim())
              .build();
          InvestementCashflowType transactionNature = cashFlowImportParameters.getInvestementCashFlowType(
              errorInfo); //get transaction Nature First
          if (transactionNature != null) {
            requiredCashFlowFields = cashFlowImportParameters.getRequiredCashFlowFields(
                transactionNature.getCode());
            displayedCashFlowFields = cashFlowImportParameters.getDisplayedCashFlowFields(
                transactionNature.getCode());
            fundCashflow.setTransactionNature(transactionNature);
            Map<String,List<CashflowFieldSingularValue>> fundCashflowValuesMap=new HashMap<>();
            for (int j = 0; j < colNumber; j++) {
              ImportInfo info = new ImportInfo(importTypeEnum, isDynamic, errorsList, i, j, user);
              this.setCashFlowFieldFromCell(sheet, info, fundCashflow, requiredHeaders,
                  requiredCashFlowFields, displayedCashFlowFields, importTypeEnum,cashflowFieldsMap,fundCashflowValuesMap,
                      allFundCashflows,cashflowFieldsMapWithLabelKey, workbook);

            }
            fundCashflowValuesMap.forEach(((label, cashflowFieldSingularValues) ->{
              CashflowFieldValues cashflowFieldValues=new CashflowFieldValues();
              CashflowFields cashflowFields=cashflowFieldsMap.get(label);
              cashflowFieldValues.setCashflowField(cashflowFields);
              cashflowFieldValues.setValues(cashflowFieldSingularValues);
              fundCashflow.getCashflowFieldValues().add(cashflowFieldValues);
            } ));
            boolean hasAccessRights = hasDealFundCashflowAccessRights(fundCashflow, importTypeEnum);
            if (!hasAccessRights) {
              ImportErrorInfo accessRightsErrorInfo = ImportErrorInfo.builder()
                  .importInfo(new ImportInfo(importTypeEnum, isDynamic, errorsList, i, 0, user))
                  .colName("Fund-Company")
                  .cellValue(
                      sheet.getRow(i).getCell(0).getStringCellValue().trim() + " " + sheet.getRow(i).getCell(1).getStringCellValue().trim())
                  .build();
              accessRightsErrorInfo.setErrorType(ImportErrorType.FORBIDDEN);
              errorHandler.handleError(accessRightsErrorInfo);
            }
          }
          ImportInfoDto importInfo = new ImportInfoDto(i, errorsList);
          fundCashFlows.put(fundCashflow, importInfo);
        }
      }
    }
    return fundCashFlows;
  }

  private boolean hasDealFundCashflowAccessRights(FundCashflow fundCashflow, ImportTypeEnum importTypeEnum) {
    Company company = fundCashflow.getCompany();
    Fund fund = fundCashflow.getFund();
    if (fund != null && company != null) {
      Deal deal = dealRepository.findDealByFundIdAndCompanyId(fund.getId(), company.getId());
      if (deal != null) {
        if (importTypeEnum.equals(ImportTypeEnum.FUNDCASHFLOW)) {
          return accessRightsSpecificationService.hasAccessToDealCashflow(deal.getId());
        } else {
          return accessRightsSpecificationService.hasAccessToDealValuation(deal.getId());
        }
      }
    }
    return true;
  }

  private void setCashFlowFieldFromCell(Sheet sheet, ImportInfo importInfo,
                                        FundCashflow fundCashflow, List<String> requiredHeaders, List<String> requiredCashFlowFields, List<String> displayedCashFlowFields,
                                        ImportTypeEnum importTypeEnum, Map<String, CashflowFields> cashflowFieldsMap,
                                        Map<String,List<CashflowFieldSingularValue>> fundCashflowValuesMap, List<FundCashflow> allFundCashflows,
                                        Map<String, CashflowFields> cashflowFieldsMapWithLabelKey,Workbook workbook)
      throws MandatoryFieldException, IOException, NotUniqueResultException, ResultNotFoundException, InvalidContentException, IncorrectException, BooleanException, AlreadyExistException, AccessRightsException {
    Row row = sheet.getRow(importInfo.getRowNum());
    Cell cell = row.getCell(importInfo.getCellNum());
    FormulaEvaluator evaluator = workbook.getCreationHelper().createFormulaEvaluator();
    String cellValue = ImportUtils.getCellValue(cell,evaluator);
    Double cellNumberValue = ImportUtils.getNumericValue(cell);
    Integer rowNum = (Integer) ImportUtils.getImportInfo(importTypeEnum,
        ImportInfoEnum.TEMPLATE_HEADERS_ROW);
    String colName = sheet.getRow(rowNum).getCell(importInfo.getCellNum()).getStringCellValue()
        .trim().replace(" (*)", "");
    String colNameWithCurrencySuffix="";
    if (colName.endsWith(" (ICY)")||colName.endsWith(" (CCY)")||colName.endsWith(" (FCY)")) {
      colNameWithCurrencySuffix= colName.substring(0, colName.length() - 6).trim();
    }
    else
    {
      colNameWithCurrencySuffix= colName;
    }
    CurrencyEnum currency=null;
    if(colName.contains("(ICY)"))
      currency=CurrencyEnum.INSTRUMENT;
    else if(colName.contains("(CCY)"))
      currency=CurrencyEnum.COMPANY;
    if(colName.contains("(FCY)"))
      currency=CurrencyEnum.FUND;
    boolean required = (currency == null || CurrencyEnum.INSTRUMENT.equals(currency)) && requiredCashFlowFields.contains(colNameWithCurrencySuffix);
    boolean displayed = displayedCashFlowFields.contains(colNameWithCurrencySuffix);
    ImportErrorInfo errorInfo = ImportErrorInfo.builder()
        .importInfo(importInfo).colName(colName).cellValue(cellValue)
        .build();
    importParameters.checkRequiredFields(errorInfo, requiredHeaders);
    if (colName.equalsIgnoreCase("Fund Name")) {
      fundCashflow.setFund(accessRightsImportParameters.getFund(errorInfo, false));
    }
    else if (colName.equalsIgnoreCase("Company") && fundCashflow.getFund() != null) {
      fundCashflow.setCompany(
              cashFlowImportParameters.getCompany(errorInfo, fundCashflow.getFund()));

    }else if (colName.equalsIgnoreCase("SubFund") && fundCashflow.getFund() != null) {
      fundCashflow.setSubFund(
          cashFlowImportParameters.getSubFund(errorInfo, fundCashflow.getFund()));
    }
    else if (colName.equalsIgnoreCase("Committee") && fundCashflow.getFund() != null && fundCashflow.getCompany() != null) {
      fundCashflow.setCommitteeMeeting(
              cashFlowImportParameters.getCommitteeMeeting(errorInfo, fundCashflow.getFund(),fundCashflow.getCompany()));
    }
    else if (colName.equalsIgnoreCase("Instrument") && fundCashflow.getCompany() != null) {
      fundCashflow.setInstrument(
              cashFlowImportParameters.getInstrument(errorInfo, fundCashflow.getCompany()));
    }
    else if (colName.equalsIgnoreCase("Investment scope")) {
      fundCashflow.setInvestmentScope(
              cashFlowImportParameters.getInvestmentScope(errorInfo));
    }
    else if (colName.equalsIgnoreCase("date")) {
      Date date = dateUtileService.getDateValueAndHandleError(errorInfo, cell);
      fundCashflow.setDate(date);
    } else if (colName.equalsIgnoreCase("Stage") && displayed) {
      if (cellValue.trim().isEmpty() && required) {
        errorInfo.setErrorType(ImportErrorType.REQUIRED);
        errorHandler.handleError(errorInfo);
      } else if (!cellValue.trim().isEmpty()) {
        fundCashflow.setCashflowStage(cashFlowImportParameters.getCashFlowStage(errorInfo));
      }
    } else if (colName.equalsIgnoreCase("Exit Type") && displayed) {
      if (cellValue.trim().isEmpty() && required) {
        errorInfo.setErrorType(ImportErrorType.REQUIRED);
        errorHandler.handleError(errorInfo);
      }
      else if (!cellValue.trim().isEmpty()) {
        fundCashflow.setExitType(cashFlowImportParameters.getExitType(errorInfo));
      }
    }else if (colName.equalsIgnoreCase("Options") && displayed) {
      if (cellValue.trim().isEmpty() && required) {
        errorInfo.setErrorType(ImportErrorType.REQUIRED);
        errorHandler.handleError(errorInfo);
      }
      else if (!cellValue.trim().isEmpty()) {
        fundCashflow.setOptions(cashFlowImportParameters.getOptions(errorInfo));
      }
    } else if (colName.equalsIgnoreCase("Valuation Method") && displayed) {
      if (cellValue.trim().isEmpty() && required) {
        errorInfo.setErrorType(ImportErrorType.REQUIRED);
        errorHandler.handleError(errorInfo);
      } else if (!cellValue.trim().isEmpty()) {
        fundCashflow.setValuationMethod(cashFlowImportParameters.getValMethod(errorInfo));
      }
    } else if (colName.equalsIgnoreCase("Currency") && displayed) {
      if (cellValue.trim().isEmpty() && required) {
        errorInfo.setErrorType(ImportErrorType.REQUIRED);
        errorHandler.handleError(errorInfo);
      } else if (!cellValue.trim().isEmpty()) {
        fundCashflow.setCurrency(allGeneralImportParameters.getCurrency(errorInfo));
      }
    } else if (colName.equalsIgnoreCase("Loan") && displayed) {
      if (cellValue.trim().isEmpty() && required) {
        errorInfo.setErrorType(ImportErrorType.REQUIRED);
        errorHandler.handleError(errorInfo);
      } else if (!cellValue.trim().isEmpty() && fundCashflow.getCompany() != null) {
        fundCashflow.setLoan(
            cashFlowImportParameters.getLoan(errorInfo, fundCashflow.getCompany()));
      }
    }else if (colName.equalsIgnoreCase("Calculation method") && displayed) {
      if (cellValue.trim().isEmpty() && required) {
        errorInfo.setErrorType(ImportErrorType.REQUIRED);
        errorHandler.handleError(errorInfo);
      } else if (!cellValue.trim().isEmpty() ) {
        fundCashflow.setCalculationMethod(
                cashFlowImportParameters.getCalculationMethod(errorInfo));
      }
    }  else if (colName.equalsIgnoreCase("Realized") && displayed) {
      Double numValue = cashFlowImportParameters.getFundCashFlowNumValue(errorInfo, cellNumberValue,
          required, true);
      fundCashflow.setRealized(numValue == null ? 0 : numValue);
    } else if (colName.equalsIgnoreCase("description")) {
      if (!cellValue.trim().isEmpty()) {
        fundCashflow.setDescription(cellValue);
      }
    }
    else if (colName.equalsIgnoreCase("Amount In Fcy")) {
      Double numValue = cashFlowImportParameters.getFundCashFlowNumValue(errorInfo, cellNumberValue,
              required, displayed);
      fundCashflow.setAmountInFcy(numValue == null ? 0 : numValue);
    } else if (colName.equalsIgnoreCase("Amount In Lcy")) {
      Double numValue = cashFlowImportParameters.getFundCashFlowNumValue(errorInfo, cellNumberValue,
              required, displayed);
      fundCashflow.setAmountInLcy(numValue == null ? 0 : numValue);
    } else if (colName.equalsIgnoreCase("Number Of Shares")) {
      Double numValue = cashFlowImportParameters.getFundCashFlowNumValue(errorInfo, cellNumberValue,
              required, displayed);
      fundCashflow.setNumberOfShares(numValue == null ? null : numValue.longValue());
    } else if (colName.equalsIgnoreCase("Price Per Share")) {
      Double numValue = cashFlowImportParameters.getFundCashFlowNumValue(errorInfo, cellNumberValue,
              required, displayed);
      fundCashflow.setPricePerShare(numValue == null ? 0 : numValue);
    } else if (colName.equalsIgnoreCase("Nominal Value")) {
      Double numValue = cashFlowImportParameters.getFundCashFlowNumValue(errorInfo, cellNumberValue,
              required, displayed);
      fundCashflow.setNominalValue(numValue == null ? null : numValue.longValue());
    } else if (colName.equalsIgnoreCase("Avg Cost Price Per Share")) {
      Double numValue = cashFlowImportParameters.getFundCashFlowNumValue(errorInfo, cellNumberValue,
              required, displayed);
      fundCashflow.setAverageCostPricePerShare(numValue == null ? 0 : numValue);
    } else if (colName.equalsIgnoreCase("Balance Loan")) {
      Double numValue = cashFlowImportParameters.getFundCashFlowNumValue(errorInfo, cellNumberValue,
              required, displayed);
      fundCashflow.setBalanceLoan(numValue);
    } else if (colName.equalsIgnoreCase("Number of CB")) {
      Double numValue = cashFlowImportParameters.getFundCashFlowNumValue(errorInfo, cellNumberValue,
              required, displayed);
      fundCashflow.setNumberOfCB(numValue == null ? null : numValue.longValue());
    } else if (colName.equalsIgnoreCase("Price Per CB")) {
      Double numValue = cashFlowImportParameters.getFundCashFlowNumValue(errorInfo, cellNumberValue,
              required, displayed);
      fundCashflow.setPricePerCB(numValue == null ? 0 : numValue);
    } else if (colName.equalsIgnoreCase("Pre-money Valuation")) {
      Double numValue = cashFlowImportParameters.getFundCashFlowNumValue(errorInfo, cellNumberValue,
              required, displayed);
      fundCashflow.setPreMoneyValuation(numValue == null ? 0 : numValue);
    } else if (colName.equalsIgnoreCase("Post-money Valuation")) {
      Double numValue = cashFlowImportParameters.getFundCashFlowNumValue(errorInfo, cellNumberValue,
              required, displayed);
      fundCashflow.setPostMoneyValuation(numValue == null ? 0 : numValue);
    } else if (colName.equalsIgnoreCase("Ebitda multiples")) {
      Double numValue = cashFlowImportParameters.getFundCashFlowNumValue(errorInfo, cellNumberValue,
              required, displayed);
      fundCashflow.setEbitdaMultiple(numValue == null ? 0 : numValue);
    } else if (colName.equalsIgnoreCase("Year Of Reference")) {
      Double numValue = cashFlowImportParameters.getFundCashFlowNumValue(errorInfo, cellNumberValue,
              required, displayed);
      fundCashflow.setYearOfReference(numValue == null ? null : numValue.intValue());
    } else if (colName.equalsIgnoreCase("Sales Multiple")) {
      Double numValue = cashFlowImportParameters.getFundCashFlowNumValue(errorInfo, cellNumberValue,
              required, displayed);
      fundCashflow.setMultipleSales(numValue);
    } else if (colName.equalsIgnoreCase("PER")) {
      Double numValue = cashFlowImportParameters.getFundCashFlowNumValue(errorInfo, cellNumberValue,
              required, displayed);
      fundCashflow.setPer(numValue == null ? 0 : numValue);
    } else if (colName.equalsIgnoreCase("Price To Book")) {
      Double numValue = cashFlowImportParameters.getFundCashFlowNumValue(errorInfo, cellNumberValue,
              required, displayed);
      fundCashflow.setPriceToBook(numValue == null ? 0 : numValue);
    }
    else if (colName.equalsIgnoreCase("Amount invested/received by SPV")) {
      Double numValue = cashFlowImportParameters.getFundCashFlowNumValue(errorInfo, cellNumberValue,
              required, displayed);
      fundCashflow.setPriceToBook(numValue == null ? 0 : numValue);
    }
    else
    {
      if(cashflowFieldsMap.containsKey(colNameWithCurrencySuffix))
      {
        CashflowFields cashflowFields=cashflowFieldsMap.get(colNameWithCurrencySuffix);
        cashFlowImportParameters.setFundCashflowValue(fundCashflow,errorInfo,required, displayed,cashflowFields,
                fundCashflowValuesMap, currency, cell ,allFundCashflows,cashflowFieldsMapWithLabelKey);
      }
    }
  }


}
