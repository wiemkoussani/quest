package com.africinvest.erp.service.impl.importExcel;

import com.africinvest.erp.converters.mappers.AfricInvestEntityCommonDetailsMapper;
import com.africinvest.erp.converters.mappers.LoanMapper;
import com.africinvest.erp.domain.loan.Loan;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.company.CompanyDto;
import com.africinvest.erp.dto.fund.FundCashflowDto;
import com.africinvest.erp.dto.importExcel.*;
import com.africinvest.erp.dto.importExcel.loan.ExtractedLoanDto;
import com.africinvest.erp.dto.loan.LoanDto;
import com.africinvest.erp.dto.loan.LoanPortionDto;
import com.africinvest.erp.dto.loan.LoanSimulationVariationDto;
import com.africinvest.erp.dto.parameter.InvestementCashflowTypeDto;
import com.africinvest.erp.enumerations.LoanCategoryEnum;
import com.africinvest.erp.enumerations.LoanType;
import com.africinvest.erp.exception.*;
import com.africinvest.erp.service.Fund.IFundCashflowService;
import com.africinvest.erp.service.impl.Commons.AfricinvestEntityCompanyServiceImpl;
import com.africinvest.erp.service.importExcel.IDynamicErrorHandling;
import com.africinvest.erp.service.importExcel.IImportService;
import com.africinvest.erp.service.importExcel.ILoanImportService;
import com.africinvest.erp.service.loan.ILoanService;
import com.africinvest.erp.service.loan.ILoansConfigurationService;
import com.africinvest.utils.DateUtileService;
import com.africinvest.utils.ImportNotificationUtilService;
import com.africinvest.utils.ImportUtils;
import com.africinvest.utils.TemplateExportHeaderUtils;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.apache.poi.ss.usermodel.*;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LoanImportService implements ILoanImportService {

  private static ImportTypeEnum importTypeEnum = ImportTypeEnum.PORTFOLIO_LOAN;
  public static final Integer MAX_ROWS = (Integer) ImportUtils.getImportInfo(importTypeEnum, ImportInfoEnum.MAX_ROWS);
  private static final Integer numberOfSchedules = (Integer) ImportUtils.getImportInfo(importTypeEnum, ImportInfoEnum.MERGED_REGION_SIZE);
  private final Integer headerRow = (Integer) ImportUtils.getImportInfo(importTypeEnum, ImportInfoEnum.TEMPLATE_HEADERS_ROW);
  private final org.slf4j.Logger logger = LoggerFactory.getLogger(this.getClass());
  private final ImportNotificationUtilService notificationUtil;
  private final LoanImportParameters loanImportParameters;
  private final DateUtileService dateUtileService;
  private final ILoanService loanService;
  private final ILoansConfigurationService loansConfigurationService;
  private final LoanMapper loanMapper;
  private final ImportParameters importParams;
  private final IImportService importService;
  private final IFundCashflowService fundCashflowService;
  private final IDynamicErrorHandling errorHandler;
  private final AfricInvestEntityCommonDetailsMapper africInvestEntityCommonDetailsMapper;
  private final AccessRightsImportParameters accessRightsImportParameters;
  private final AllGeneralImportParameters allGeneralImportParameters;
  private final AfricinvestEntityCompanyServiceImpl africinvestEntityCompanyServiceImpl;

  @Override
  @Transactional
  public void importLoan(File file, AIUser user, ImportTypeEnum importType) {
    try {
      LinkedHashMap<LoanSimulationVariationDto, ImportInfoDto> generatedloans = sheetToLoans(new FileInputStream(file), user, false,
          importType);
      List<LoanSimulationVariationDto> loansToImport = generatedloans.keySet().stream().toList();
      if (!loansToImport.isEmpty()) {
        loansToImport.forEach(this::saveLoan);
        this.notificationUtil.sendSuccessNotification(file.getName(), importType, user);
      } else {
        notificationUtil.fileErrorNotification(importType, ImportErrorType.EMPTYSHEET, user);
      }
    } catch (IOException | ResultNotFoundException | NotUniqueResultException | MandatoryFieldException | InvalidContentException |
             IncorrectException | BooleanException | AlreadyExistException | InvalidFormatException | AccessRightsException e) {
      logger.error("An error occurred", e);
    }
  }

  @Override
  @Transactional
  public List<EnabledEntity> saveLoansDynamic(Long templateId, Long fileId, List<ExtractedLoanDto> entities,
      List<EnabledEntity> enabledEntities, List<String> selectedSheets, List<String> selectedColumns, AIUser user)
      throws IOException, InvalidFormatException {
    Workbook templateWorkbook = ImportUtils.getWorkbook(importService.getFileInputStream(templateId));
    Workbook fileWorkbook = ImportUtils.getWorkbook(importService.getFileInputStream(fileId));
    Sheet templateSheet = templateWorkbook.getSheetAt(1);
    ArrayList<Integer> deletedRows = new ArrayList<>();
    for (ExtractedLoanDto info : entities) {
      this.saveLoan(info.getEntity());
      deletedRows.add(info.getRow());
    }
    ImportUtils.removeRowsAndShiftWithMergedRegion(templateSheet, fileWorkbook, selectedSheets, selectedColumns, deletedRows,
        enabledEntities, numberOfSchedules);
    importService.writeWorkbooks(templateId, fileId, templateWorkbook, fileWorkbook);
    this.notificationUtil.sendImportNotification(entities.isEmpty(), importTypeEnum, user);
    return enabledEntities;
  }

  @Transactional
  public void saveLoan(LoanSimulationVariationDto loanSimulationVariationDto) {
    LoanDto savedLoan = loanService.saveLoan(loanSimulationVariationDto);
    this.generateLoanFundCashflowIfExists(savedLoan);
  }

  @Transactional
  public void generateLoanFundCashflowIfExists(LoanDto loanDto) {
    if (loanDto.isGenerateCashflow()) {
      FundCashflowDto fundCashflowDto = new FundCashflowDto();
      fundCashflowDto.setAmountInFcy(loanDto.getAmount());
      CompanyDto companyDto = new CompanyDto();
      companyDto.setId(loanDto.getBeneficiary().getId());
      fundCashflowDto.setCompany(companyDto);
      fundCashflowDto.setFund(africInvestEntityCommonDetailsMapper.africInvestEntityCommonDetailsDtoToFundNameDto(loanDto.getLender()));
      fundCashflowDto.setLoan(loanDto);
      fundCashflowDto.setDate(loanDto.getSignatureDate());
      InvestementCashflowTypeDto investementCashflowTypeDto = loansConfigurationService.getLoanConfigurationByLoanCategory(
          LoanCategoryEnum.PORTFOLIO).getInvestementCashflowType();
      fundCashflowDto.setTransactionNature(investementCashflowTypeDto);
      fundCashflowService.saveFundCashflow(fundCashflowDto);
    }
  }

  @Override
  public List<ExtractedLoanDto> getLoansDynamic(Long id, AIUser user, ImportTypeEnum importType) {
    InputStream fileInputStream = importService.getFileInputStream(id);
    List<ExtractedLoanDto> loansToImport = new ArrayList<>();
    try {
      LinkedHashMap<LoanSimulationVariationDto, ImportInfoDto> generatedloans = this.sheetToLoans(fileInputStream, user, true, importType);
      for (Map.Entry<LoanSimulationVariationDto, ImportInfoDto> entry : generatedloans.entrySet()) {
        ExtractedLoanDto extractedLoanDto = new ExtractedLoanDto(entry.getKey(), entry.getValue().getRow(), entry.getValue().getErrors());
        loansToImport.add(extractedLoanDto);
      }
    } catch (SecurityException | NotUniqueResultException | InvalidContentException | ResultNotFoundException | MandatoryFieldException |
             IOException | BooleanException | IncorrectException | AlreadyExistException | InvalidFormatException |
             AccessRightsException e) {
      logger.error("An error occurred", e);
    }
    return loansToImport;
  }

  public LinkedHashMap<LoanSimulationVariationDto, ImportInfoDto> sheetToLoans(InputStream fileInputStream, AIUser user, boolean isDynamic,
      ImportTypeEnum importType)
      throws IOException, InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, ResultNotFoundException, AlreadyExistException, InvalidFormatException, AccessRightsException {
    Workbook workbook = WorkbookFactory.create(fileInputStream);
    Sheet sheet = ImportUtils.getSheet(workbook, (String) ImportUtils.getImportInfo(importType, ImportInfoEnum.SHEET_NAME));
    fileInputStream.close();
    workbook.close();
    if (sheet == null) {
      notificationUtil.fileErrorNotification(importType, ImportErrorType.WRONG_TEMPLATE, user);
      return new LinkedHashMap<>();
    } else {
      return getAllLoansFromSheet(sheet, user, isDynamic, importType);
    }
  }

  public LinkedHashMap<LoanSimulationVariationDto, ImportInfoDto> getAllLoansFromSheet(Sheet sheet, AIUser user, boolean isDynamic,
      ImportTypeEnum importType)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    int colNumber = sheet.getRow(headerRow).getLastCellNum();
    LinkedHashMap<LoanSimulationVariationDto, ImportInfoDto> loans = new LinkedHashMap<>();
    if (ImportUtils.isSheetEmpty(sheet)) {
      notificationUtil.fileErrorNotification(importType, ImportErrorType.EMPTYSHEET, user);
    } else {
      List<String> infoRequiredHeaders = TemplateExportHeaderUtils.getRequiredHeaders(
          TemplateExportHeaderUtils.getLoansInfoHeaders(importType));
      List<String> scheduleRequiredHeaders = TemplateExportHeaderUtils.getRequiredHeaders(
          TemplateExportHeaderUtils.getLoansSchedulesHeaders());
      int infoHeaderSize = TemplateExportHeaderUtils.getLoansInfoHeaders(importType).size();
      for (int i = headerRow + 1; i <= sheet.getLastRowNum(); i++) {
        if ((i - 1) % numberOfSchedules == 1 && !ImportUtils.isRowPartEmpty(sheet.getRow(i), 0, infoHeaderSize)) {
          List<ImportErrorDto> errorsList = new ArrayList<>();
          LoanSimulationVariationDto loanSimulationVariationDto = new LoanSimulationVariationDto();
          Loan loan = new Loan();
          loan.setRegularPayment(true);
          List<LoanPortionDto> loanPortions = new ArrayList<>();
          Set<String> names = new HashSet<>();
          for (int j = 0; j < infoHeaderSize; j++) {
            ImportInfo info = new ImportInfo(importType, isDynamic, errorsList, i, j, user);
            this.setLoanInfoFromCell(sheet, info, loan, infoRequiredHeaders, names, importType);
          }
          if (loan.getName() != null) {
            names.add(loan.getName());
          }
          if (importType.equals(ImportTypeEnum.PORTFOLIO_LOAN)) {
            loanImportParameters.checkFundCompanyCompatibility(isDynamic, loan.getLender(), loan.getBeneficiary(), errorsList, user);
            checkAccessRightsPermission(sheet, user, isDynamic, errorsList, i, loan, importType);
            loan.setCategory(LoanCategoryEnum.PORTFOLIO);
          }

          if (importType.equals(ImportTypeEnum.INVESTOR_LOAN)) {
            loanImportParameters.checkFundInvestorCompatibility(isDynamic, loan.getLender(), loan.getBeneficiary(), errorsList, user);
            loan.setCategory(LoanCategoryEnum.INVESTORS);

          }
          for (int k = 0; k < numberOfSchedules; k++) {
            if (!ImportUtils.isRowPartEmpty(sheet.getRow(i + k), infoHeaderSize + 1, colNumber)) {
              LoanPortionDto loanPortion = new LoanPortionDto();
              for (int j = infoHeaderSize + 1; j < colNumber; j++) {
                ImportInfo info = new ImportInfo(importType, isDynamic, errorsList, i + k, j, user);
                this.setLoanScheduleFromCell(sheet, info, loan, loanPortion, scheduleRequiredHeaders);
              }
              if (loanImportParameters.checkPortionValidity(loan, loanPortion)) {
                loanPortions.add(loanPortion);
              }
            }
          }
          LoanDto loanDto = loanMapper.loanToLoanDto(loan);
          if (loan.getType() != null && !loanPortions.isEmpty()) {
            loanSimulationVariationDto.setPortions(this.getImportedLoanPortions(loanDto, loanPortions));
          }
          ImportInfoDto importInfo = new ImportInfoDto(i, errorsList);
          loanSimulationVariationDto.setLoan(loanDto);
          loans.put(loanSimulationVariationDto, importInfo);
        }
      }
    }
    return loans;
  }

  public void checkAccessRightsPermission(Sheet sheet, AIUser user, boolean isDynamic, List<ImportErrorDto> errorsList, int i, Loan loan,
      ImportTypeEnum importType)
      throws InvalidContentException, AccessRightsException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException {
    boolean hasDealEditLoanPermission = loanImportParameters.checkAccessRightsPermission(loan);
    if (!hasDealEditLoanPermission) {
      ImportInfo info = new ImportInfo(importType, isDynamic, errorsList, i, 9, user);
      ImportErrorInfo errorInfo = ImportErrorInfo.builder().importInfo(info).colName("Fund-Company")
          .cellValue(sheet.getRow(i).getCell(9).getStringCellValue().trim() + " " + sheet.getRow(i).getCell(10).getStringCellValue().trim())

          .build();
      errorInfo.setErrorType(ImportErrorType.FORBIDDEN);
      errorHandler.handleError(errorInfo);
    }
    if (loan.isGenerateCashflow() && loan.getBeneficiary() != null && loan.getLender() != null) {
      boolean hasAccessToCashflow = africinvestEntityCompanyServiceImpl.isCompanyAndFundWithActiveFundCashflowAccess(
          loan.getLender().getId(), loan.getBeneficiary().getId());
      if (!hasAccessToCashflow) {
        ImportInfo info = new ImportInfo(importType, isDynamic, errorsList, i, 17, user);
        ImportErrorInfo errorInfo = ImportErrorInfo.builder().importInfo(info).colName("Generate Cash Flow").cellValue("Yes").build();
        errorInfo.setErrorType(ImportErrorType.FORBIDDEN);
        errorHandler.handleError(errorInfo);
      }

    }
  }

  private List<LoanPortionDto> getImportedLoanPortions(LoanDto loanDto, List<LoanPortionDto> loanPortions) {
    if (loanDto.getType().equals(LoanType.BULLET)) {
      return this.importLoanPortionsWithCapitalizedInterests(loanDto, loanPortions);
    } else if (loanDto.getType().equals(LoanType.LINEAR)) {
      return this.importLinearLoanPortions(loanDto, loanPortions);
    } else {
      return this.importConstantLoanPortions(loanDto, loanPortions);
    }
  }

  private void setLoanInfoFromCell(Sheet sheet, ImportInfo importInfo, Loan loan, List<String> requiredHeaders, Set<String> names,
      ImportTypeEnum importType)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    Row row = sheet.getRow(importInfo.getRowNum());
    Cell cell = row.getCell(importInfo.getCellNum());
    String cellValue = ImportUtils.getCellValue(cell);
    String colName = sheet.getRow(headerRow).getCell(importInfo.getCellNum()).getStringCellValue().trim().replace(" (*)", "");
    ImportErrorInfo errorInfo = ImportErrorInfo.builder().importInfo(importInfo).colName(colName).cellValue(cellValue).build();
    importParams.checkRequiredFields(errorInfo, requiredHeaders);
    if (!cellValue.trim().isEmpty()) {
      if (colName.equalsIgnoreCase("Loan Name")) {
        if (loanImportParameters.checkNameExistence(cellValue, names)) {
          errorInfo.setErrorType(ImportErrorType.DUPLICATED);
          errorHandler.handleError(errorInfo);
        }
        loan.setName(cellValue);
      } else if (colName.equalsIgnoreCase("Amount")) {
        Double doubleVal = importParams.getNumValue(errorInfo, ImportUtils.getNumericValue(cell));
        loan.setAmount(doubleVal);
      } else if (colName.equalsIgnoreCase("Currency")) {
        loan.setCurrency(allGeneralImportParameters.getCurrency(errorInfo));
      } else if (colName.equalsIgnoreCase("Duration (Months)")) {
        Double doubleVal = importParams.getNumValue(errorInfo, ImportUtils.getNumericValue(cell));
        loan.setDuration(doubleVal == null ? null : doubleVal.intValue());
      } else if (colName.equalsIgnoreCase("Periodicity (Months)")) {
        Double doubleVal = importParams.getNumValue(errorInfo, ImportUtils.getNumericValue(cell));
        loan.setPeriodicity(doubleVal == null ? null : doubleVal.intValue());
      } else if (colName.equalsIgnoreCase("Interest Rate %")) {
        Double doubleVal = importParams.getNumValue(errorInfo, ImportUtils.getNumericValue(cell));
        loan.setRatePercentage(doubleVal);
      } else if (colName.equalsIgnoreCase("Type")) {
        loan.setType(loanImportParameters.getLoanType(errorInfo));
      } else if (colName.equalsIgnoreCase("Signature Date")) {
        Date date = dateUtileService.getDateValueAndHandleError(errorInfo, cell);
        loan.setSignatureDate(date);
      } else if (colName.equalsIgnoreCase("First Pay Date")) {
        Date date = dateUtileService.getDateValueAndHandleError(errorInfo, cell);
        loanImportParameters.checkDatesValidity(errorInfo, date, loan.getSignatureDate(), date);
        loan.setFirstPayDate(date);
      } else if (colName.equalsIgnoreCase("Beneficiary")) {
        if (ImportTypeEnum.PORTFOLIO_LOAN.equals(importType)) {
          loan.setBeneficiary(accessRightsImportParameters.getInPortfolioDealCompany(errorInfo));
        } else if (ImportTypeEnum.INVESTOR_LOAN.equals(importType)) {
          loan.setBeneficiary(accessRightsImportParameters.getFundWithEditPermissionOnPortfolioManagement(errorInfo, true));
        }
      } else if (colName.equalsIgnoreCase("Lender")) {
        if (ImportTypeEnum.PORTFOLIO_LOAN.equals(importType)) {
          loan.setLender(accessRightsImportParameters.getFundsRelatedToPortfolioLoan(errorInfo, true));
        } else if (ImportTypeEnum.INVESTOR_LOAN.equals(importType)) {
          loan.setLender(accessRightsImportParameters.getInvestor(errorInfo));
        }

      } else if (colName.equalsIgnoreCase("Spv")) {
        loan.setSpv(allGeneralImportParameters.getSpv(errorInfo));
      } else if (colName.equalsIgnoreCase("Comment")) {
        loan.setComment(cellValue);
      } else if (colName.equalsIgnoreCase("Capitalized Interest")) {
        boolean boolVal = importParams.getBooleanValueDefaultFalse(errorInfo);
        loan.setCapitalizedInterest(boolVal);
      } else if (colName.equalsIgnoreCase("Convertible Loan")) {
        boolean boolVal = importParams.getBooleanValueDefaultFalse(errorInfo);
        loan.setConvertible(boolVal);
      } else if (colName.equalsIgnoreCase("Generate Cash Flow")) {
        boolean boolVal = importParams.getBooleanValueDefaultFalse(errorInfo);
        loan.setGenerateCashflow(boolVal);
      } else if (colName.equalsIgnoreCase("Dates effect on interest repayment calculation")) {
        boolean boolVal = importParams.getBooleanValueDefaultFalse(errorInfo);
        loan.setDatesEffectCalculation(boolVal);
      } else if (colName.equalsIgnoreCase("Grace Period (Months)")) {
        Double gracePeriod = importParams.getNumValue(errorInfo, ImportUtils.getNumericValue(cell));
        loan.setGracePeriod(gracePeriod == null ? 0 : gracePeriod.intValue());
      }
    }
  }

  private void setLoanScheduleFromCell(Sheet sheet, ImportInfo importInfo, Loan loan, LoanPortionDto loanPortion,
      List<String> requiredHeaders)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    Row row = sheet.getRow(importInfo.getRowNum());
    Cell cell = row.getCell(importInfo.getCellNum());
    String cellValue = ImportUtils.getCellValue(cell);
    String colName = sheet.getRow(headerRow).getCell(importInfo.getCellNum()).getStringCellValue().trim().replace(" (*)", "");
    ImportErrorInfo errorInfo = ImportErrorInfo.builder().importInfo(importInfo).colName(colName).cellValue(cellValue).build();
    importParams.checkRequiredFields(errorInfo, requiredHeaders);
    if (colName.equalsIgnoreCase("Date of Repayment")) {
      Date date = dateUtileService.getDateValueAndHandleError(errorInfo, cell);
      loanPortion.setRepaymentDate(date);
    } else if (colName.equalsIgnoreCase("Principal")) {
      Double doubleVal = importParams.getNumValue(errorInfo, ImportUtils.getNumericValue(cell));
      loanPortion.setPrincipal(doubleVal);
    } else if (colName.equalsIgnoreCase("Interest Rate")) {
      Double doubleVal = importParams.getNumValue(errorInfo, ImportUtils.getNumericValue(cell));
      loanPortion.setInterestRate(doubleVal);
    } else if (colName.equalsIgnoreCase("Interest Repayment")) {
      Double doubleVal = importParams.getNumValue(errorInfo, ImportUtils.getNumericValue(cell));
      loanPortion.setInterests(doubleVal);
    } else if (colName.equalsIgnoreCase("Interest Capitalization")) {
      if ((loan.getType() == LoanType.BULLET || loan.isCapitalizedInterest()) && cellValue.trim().isEmpty()) {
        errorInfo.setErrorType(ImportErrorType.REQUIRED);
        errorHandler.handleError(errorInfo);
      }
      Double doubleVal = importParams.getNumValue(errorInfo, ImportUtils.getNumericValue(cell));
      loanPortion.setInterestsCapitalization(doubleVal);
    }
  }

  private List<LoanPortionDto> importConstantLoanPortions(LoanDto loan, List<LoanPortionDto> importedPortions) {
    Calendar calendar = Calendar.getInstance();
    calendar.setTimeZone(TimeZone.getTimeZone("Africa/Tunis"));
    int nbOfPortions = importedPortions.size();
    List<LoanPortionDto> portions = new ArrayList<>(nbOfPortions);
    LoanPortionDto previousPortion = null;
    Double amountToBePaid = (loan.getAmount() * loan.getRatePercentage() * 0.01 / (12 / loan.getPeriodicity())) / (1 - Math.pow(
        1 + (loan.getRatePercentage() * 0.01 / (12 / loan.getPeriodicity())), -(loan.getDuration() / loan.getPeriodicity())));
    for (int i = 0; i < nbOfPortions; i++) {
      LoanPortionDto importedPortion = importedPortions.get(i);
      LoanPortionDto portion = new LoanPortionDto();
      portion.setInterestRate(loan.getRatePercentage());
      if (i != 0) {
        previousPortion = portions.get(i - 1);
        portion.setPeriodCoeff(Double.valueOf(loan.getPeriodicity()));
      } else { //first one
        calendar.setTime(importedPortion.getRepaymentDate());
        Calendar signCalendar = Calendar.getInstance();
        signCalendar.setTimeZone(TimeZone.getTimeZone("Africa/Tunis"));
        signCalendar.setTime(loan.getSignatureDate());
        if (calendar.get(Calendar.DAY_OF_MONTH) == signCalendar.get(Calendar.DAY_OF_MONTH)) {
          int yearDifference = calendar.get(Calendar.YEAR) - signCalendar.get(Calendar.YEAR);
          double monthDiff = (yearDifference * 12 + calendar.get(Calendar.MONTH)) - signCalendar.get(Calendar.MONTH);
          portion.setPeriodCoeff(monthDiff);
        } else {
          calendar.add(Calendar.MONTH, loan.getPeriodicity());
          long PreviousDiffInMillies = Math.abs(importedPortion.getRepaymentDate().getTime() - loan.getSignatureDate().getTime()); //here
          long previousDiff = TimeUnit.DAYS.convert(PreviousDiffInMillies, TimeUnit.MILLISECONDS);
          long NextDiffInMillies = Math.abs(calendar.getTime().getTime() - importedPortion.getRepaymentDate().getTime());
          long nextDiff = TimeUnit.DAYS.convert(NextDiffInMillies, TimeUnit.MILLISECONDS);
          double coeff = ((double) previousDiff / nextDiff) * loan.getPeriodicity();
          portion.setPeriodCoeff(coeff);
        }
      }
      double initialCapital = (i == 0) ? loan.getAmount() : previousPortion.getRestCapital() - previousPortion.getPrincipal();
      portion.setRestCapital((i == 0) ? loan.getAmount() : previousPortion.getRestCapital() + previousPortion.getInterestsCapitalization());
      portion.setRepaymentDate(importedPortion.getRepaymentDate());
      portion.setInterestRate(importedPortion.getInterestRate());
      portion.setInterests(importedPortion.getInterests());
      portion.setInterestsCapitalization(0.0);
      portion.setTotalInterests(importedPortion.getTotalInterests());
      portion.setTotalRepayment(amountToBePaid);
      portion.setPrincipal(importedPortion.getPrincipal());
      double cap = ((i == 0) ? loan.getAmount() : initialCapital);
      portion.setRestCapital((Double.compare(cap, 0.0) < 0) ? 0 : cap);
      portions.add(portion);
    }
    return portions;
  }

  private List<LoanPortionDto> importLinearLoanPortions(LoanDto loan, List<LoanPortionDto> importedPortions) {
    Calendar calendar = Calendar.getInstance();
    calendar.setTimeZone(TimeZone.getTimeZone("Africa/Tunis"));
    int nbOfPortions = importedPortions.size();
    List<LoanPortionDto> portions = new ArrayList<>(nbOfPortions);
    LoanPortionDto previousPortion = null;
    for (int i = 0; i < nbOfPortions; i++) {
      LoanPortionDto importedPortion = importedPortions.get(i);
      LoanPortionDto portion = new LoanPortionDto();
      if (i != 0) {
        previousPortion = portions.get(i - 1);
        int nbOfDay = calendar.get(Calendar.DAY_OF_MONTH);
        calendar.set(Calendar.MONTH, calendar.get(Calendar.MONTH) + loan.getPeriodicity());
        calendar.set(Calendar.DAY_OF_MONTH, nbOfDay);
      }
      calendar.setTime((i == 0) ? loan.getFirstPayDate() : previousPortion.getRepaymentDate());
      portion.setRepaymentDate(importedPortion.getRepaymentDate());
      portion.setRestCapital((i == 0) ? loan.getAmount()
          : previousPortion.getRestCapital() - importedPortion.getPrincipal() + previousPortion.getInterestsCapitalization());
      portion.setPrincipal(importedPortion.getPrincipal());
      portion.setInterestRate(loan.getRatePercentage());
      if (i != 0) {
        portion.setPeriodCoeff(Double.valueOf(loan.getPeriodicity()));
      } else {
        calendar.setTime(importedPortion.getRepaymentDate());
        Calendar signCalendar = Calendar.getInstance();
        signCalendar.setTimeZone(TimeZone.getTimeZone("Africa/Tunis"));
        signCalendar.setTime(loan.getSignatureDate());
        if (calendar.get(Calendar.DAY_OF_MONTH) == signCalendar.get(Calendar.DAY_OF_MONTH)) {
          int yearDifference = calendar.get(Calendar.YEAR) - signCalendar.get(Calendar.YEAR);
          double monthDiff = (yearDifference * 12 + calendar.get(Calendar.MONTH)) - signCalendar.get(Calendar.MONTH);
          portion.setPeriodCoeff(monthDiff);
        } else {
          calendar.add(Calendar.MONTH, loan.getPeriodicity());
          long PreviousDiffInMillies = Math.abs(importedPortion.getRepaymentDate().getTime() - loan.getSignatureDate().getTime());
          long previousDiff = TimeUnit.DAYS.convert(PreviousDiffInMillies, TimeUnit.MILLISECONDS);
          long NextDiffInMillies = Math.abs(calendar.getTime().getTime() - portion.getRepaymentDate().getTime());
          long nextDiff = TimeUnit.DAYS.convert(NextDiffInMillies, TimeUnit.MILLISECONDS);
          double coeff = ((double) previousDiff / nextDiff) * loan.getPeriodicity();
          portion.setPeriodCoeff(coeff);
        }

      }
      double interests = (portion.getRestCapital() * loan.getRatePercentage() * 0.01) / (12 / portion.getPeriodCoeff());
      portion.setTotalInterests(interests);
      portion.setInterestsCapitalization(importedPortion.getInterestsCapitalization());
      portion.setInterests(importedPortion.getInterests());
      double principal = portion.getPrincipal() == null ? 0 : portion.getPrincipal();
      double interest = portion.getInterests() == null ? 0 : portion.getInterests();
      portion.setTotalRepayment(principal + interest);
      portions.add(portion);
    }
    if (loan.isCapitalizedInterest() && !portions.isEmpty()) {
      portions.get(portions.size() - 1).setTotalRepayment(
          portions.get(portions.size() - 1).getRestCapital() + portions.get(portions.size() - 1).getInterestsCapitalization());
    }
    return portions;
  }

  private List<LoanPortionDto> importLoanPortionsWithCapitalizedInterests(LoanDto loan, List<LoanPortionDto> importedPortions) {
    Calendar calendar = Calendar.getInstance();
    calendar.setTimeZone(TimeZone.getTimeZone("Africa/Tunis"));
    LoanPortionDto previousPortion = null;
    List<LoanPortionDto> portions = new ArrayList<>();
    int nbOfPortions = importedPortions.size();
    for (int i = 0; i < nbOfPortions; i++) {
      LoanPortionDto importedPortion = importedPortions.get(i);
      LoanPortionDto portion = new LoanPortionDto();
      if (i != 0) {
        previousPortion = portions.get(i - 1);
        int nbOfDay = calendar.get(Calendar.DAY_OF_MONTH);
        calendar.set(Calendar.MONTH, calendar.get(Calendar.MONTH) + loan.getPeriodicity());
        calendar.set(Calendar.DAY_OF_MONTH, nbOfDay);
      }
      calendar.setTime((i == 0) ? loan.getFirstPayDate() : previousPortion.getRepaymentDate());
      portion.setRepaymentDate(importedPortion.getRepaymentDate());
      portion.setRestCapital((i == 0) ? loan.getAmount() : previousPortion.getRestCapital() + previousPortion.getInterestsCapitalization());
      portion.setPrincipal(importedPortion.getPrincipal());
      portion.setInterestRate(importedPortion.getInterestRate());
      double interests = (portion.getRestCapital() * loan.getRatePercentage() * 0.01) / 12;
      portion.setTotalInterests(interests);
      portion.setTotalInterests(importedPortion.getTotalInterests());
      portion.setInterestsCapitalization(importedPortion.getInterestsCapitalization());
      portion.setTotalRepayment(portion.getRestCapital() + portion.getInterestsCapitalization());
      portion.setInterests(importedPortion.getInterests());
      if (!loan.isCapitalizedInterest()) {
        portion.setInterests(importedPortion.getInterests());
        portion.setInterestsCapitalization(0.0);
        portion.setTotalRepayment(portion.getPrincipal() + portion.getInterests());
      }
      portions.add(portion);
    }
    return portions;
  }
}
