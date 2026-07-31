package com.africinvest.erp.service.impl.importExcel;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.impactData.ImpactBanking;
import com.africinvest.erp.domain.impactData.ImpactClassic;
import com.africinvest.erp.domain.impactData.ImpactData;
import com.africinvest.erp.domain.impactData.ImpactInsurance;
import com.africinvest.erp.domain.parameter.Currency;
import com.africinvest.erp.domain.task.Notification;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.enumerations.NotificationStatusEnum;
import com.africinvest.erp.exception.*;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.impactData.ImpactDataRepository;
import com.africinvest.erp.repository.parameter.CurrencyRepository;
import com.africinvest.erp.repository.task.NotificationRepository;
import com.africinvest.erp.service.importExcel.IImpactESGImport;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.logging.FileHandler;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;
import lombok.RequiredArgsConstructor;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Cell;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ImpactESGImportImpl implements IImpactESGImport {

  private final org.slf4j.Logger logger = LoggerFactory.getLogger(this.getClass());
  private final CurrencyRepository currencyRepository;
  private final CompanyRepository companyRepository;
  private final ImpactDataRepository impactDataRepository;
  private final NotificationRepository notifRepository;
  @Value("${application.temporaryFileImport}")
  private String importPath;

  @Transactional
  public void importImpacts(File file, AIUser user) {
    List<ImpactData> impactDatasToImport = new ArrayList<ImpactData>();
    try {
      impactDatasToImport = fileToImpacts(file, user);
      createImportImpactSuccessNotification(user,
          "The import of " + file.getName() + " has been successfully made!");
    } catch (SecurityException | NotUniqueResultException | InvalidContentException |
             ResultNotFoundException
             | MandatoryFieldException | IOException | BooleanException e) {

      logger.error("An error occurred", e);
    }

    impactDataRepository.saveAll(impactDatasToImport);
  }

  private List<ImpactData> fileToImpacts(File file, AIUser user)
      throws NotUniqueResultException, InvalidContentException, ResultNotFoundException, MandatoryFieldException,
      SecurityException, IOException, BooleanException {
    FileInputStream fileInputStream = new FileInputStream(file);
    HSSFSheet sheet = getSheet(fileInputStream);
    List<ImpactData> impacts = new ArrayList<ImpactData>();
    impacts = getAllImpactsFromSheet(sheet, fileInputStream, user);
    file.delete();
    return impacts;
  }

  private List<ImpactData> getAllImpactsFromSheet(HSSFSheet sheet, FileInputStream fileInputStream,
      AIUser user)
      throws SecurityException, IOException, MandatoryFieldException, BooleanException, InvalidContentException,
      ResultNotFoundException, NotUniqueResultException {
    Logger logger = logger();
    List<ImpactData> impacts = new ArrayList<ImpactData>();
    String cellValue = null;
    int colNumber = sheet.getRow(0).getLastCellNum();
    for (int i = 1; i <= sheet.getLastRowNum(); i++) {
      for (int j = 0; j < colNumber; j++) {
        String colName = sheet.getRow(0).getCell(j).getStringCellValue();
        cellValue = sheet.getRow(i).getCell(j).getStringCellValue();
        if (colName.equalsIgnoreCase("company")) {
          List<Company> company = companyRepository.findByShortName(cellValue);
          if (company.isEmpty()) {
            createImportImpactErrorNotification(user, "Company does not exist! (Ligne:" + i + " cell:" + j + ")");
            throw new ResultNotFoundException();
          } else if (company.size() > 1) {
            createImportImpactErrorNotification(user,
                "Too many companies found! (Ligne:" + i + " cell:" + j + ")");
            throw new NotUniqueResultException();
          } else {

            if (company.get(0).getFinancialESGSector().getValue().equalsIgnoreCase("Classic")) {
              impacts.add(
                  (ImpactData) getImpactClassicFromSheet(sheet, colNumber, i, fileInputStream,
                      logger, user, company.get(0)));
              break;
            } else if (company.get(0).getFinancialESGSector().getValue()
                .equalsIgnoreCase("Insurance")) {
              impacts.add(
                  (ImpactData) getImpactInsuranceFromSheet(sheet, colNumber, i, fileInputStream,
                      logger, user, company.get(0)));
              break;
            } else if (company.get(0).getFinancialESGSector().getValue()
                .equalsIgnoreCase("Banking")) {
              impacts.add(
                  (ImpactData) getImpactBankingFromSheet(sheet, colNumber, i, fileInputStream,
                      logger, user, company.get(0)));
              break;
            }
          }

        }

      }
      if (sheet.getLastRowNum() >= i + 1 && sheet.getRow(i + 1).getCell(0) == null) {
        break;
      }

    }
    return impacts;
  }

  private ImpactClassic getImpactClassicFromSheet(HSSFSheet sheet, int colNumber, int rowNum,
      FileInputStream fileInputStream, Logger logger, AIUser user, Company company)
      throws ResultNotFoundException, NotUniqueResultException, IOException, MandatoryFieldException,
      InvalidContentException {
    String cellValue = null;
    String cellIntValue = null;
    String colName = null;
    ImpactClassic impactClassic = new ImpactClassic();
    impactClassic.setCompany(company);
    impactClassic.setFinancialSector(company.getFinancialESGSector());
    for (int j = 0; j < colNumber; j++) {
      CellData cellData = getCellData(sheet, rowNum, j);
      cellValue = cellData.cellValue();
      cellIntValue = cellData.cellIntValue();
      colName = cellData.colName();
      setImpactClassicField(rowNum, fileInputStream, logger, user, colName, cellValue, j, impactClassic, cellIntValue);
    }
    impactClassic.setCreationDate(new Date());
    return impactClassic;
  }

  public void setImpactClassicField(int rowNum, FileInputStream fileInputStream, Logger logger, AIUser user, String colName,
      String cellValue, int j,
      ImpactClassic impactClassic, String cellIntValue)
      throws IOException, MandatoryFieldException, ResultNotFoundException, NotUniqueResultException {
    if (colName.equalsIgnoreCase("year")) {
      setImpactClassicYearFromSheet(rowNum, fileInputStream, logger, user, cellValue, j, impactClassic, cellIntValue);
    } else if (colName.equalsIgnoreCase("currency")) {
      setImpactClassicCurrencyFromSheet(rowNum, fileInputStream, logger, user, cellValue, j, impactClassic);
    }
    if (cellValue == null || cellValue.trim().isEmpty()) {
      return;
    }
    if (colName.equalsIgnoreCase("exports")) {
      impactClassic.setExports(Double.parseDouble(cellValue));

    } else if (colName.equalsIgnoreCase("imports")) {
      impactClassic.setImports(Double.parseDouble(cellValue));

    } else if (colName.equalsIgnoreCase("number Of Employees Received Training")) {
      impactClassic.setNumberOfEmployeesReceivedTraining(Integer.parseInt(cellIntValue));

    } else if (colName.equalsIgnoreCase("amount Invested In Training")) {
      impactClassic.setAmountInvestedInTraining(Double.parseDouble(cellValue));

    } else if (colName.equalsIgnoreCase("amount Of Wages Paid")) {
      impactClassic.setAmountOfWagesPaid(Double.parseDouble(cellValue));

    } else if (colName.equalsIgnoreCase("average Annual Salary")) {
      impactClassic.setAverageAnnualSalary(Double.parseDouble(cellValue));

    } else if (colName.equalsIgnoreCase("corporate taxes")) {
      impactClassic.setCorporateTaxes(Double.parseDouble(cellValue));

    } else if (colName.equalsIgnoreCase("taxes And Other Payments Government")) {
      impactClassic.setTaxesAndOtherPaymentsGovernment(Double.parseDouble(cellValue));

    } else if (colName.equalsIgnoreCase("number Of Direct Jobs")) {
      impactClassic.setNumberOfDirectJobs(Integer.parseInt(cellIntValue));

    } else if (colName.equalsIgnoreCase("number Of Permanent Jobs")) {
      impactClassic.setNumberOfPermanentJobs(Integer.parseInt(cellIntValue));

    } else if (colName.equalsIgnoreCase("number Of Part Time Seasonal Jobs")) {
      impactClassic.setNumberOfPartTimeSeasonalJobs(Integer.parseInt(cellIntValue));

    } else if (colName.equalsIgnoreCase("number Of Women Employed")) {
      impactClassic.setNumberOfWomenEmployed(Integer.parseInt(cellIntValue));

    } else if (colName.equalsIgnoreCase("number Of Management Jobs")) {
      impactClassic.setNumberOfManagementJobs(Integer.parseInt(cellIntValue));

    } else if (colName.equalsIgnoreCase("number Women Holding Managerial Positions")) {
      impactClassic.setNumberWomenHoldingManagerialPositions(Integer.parseInt(cellIntValue));

    } else if (colName.equalsIgnoreCase("number Of Women Board Company")) {
      impactClassic.setNumberOfWomenBoardCompany(Integer.parseInt(cellIntValue));

    } else if (colName.equalsIgnoreCase("number Employees Aged GT Fifty")) {
      impactClassic.setNumberEmployeesAgedGTFifty(Integer.parseInt(cellIntValue));

    } else if (colName.equalsIgnoreCase("number Employees Aged LT Thirty")) {
      impactClassic.setNumberEmployeesAgedLTThirty(Integer.parseInt(cellIntValue));

    } else if (colName.equalsIgnoreCase("number Of Dismissals")) {
      impactClassic.setNumberOfDismissals(Integer.parseInt(cellIntValue));

    }
  }

  public void setImpactClassicYearFromSheet(int rowNum, FileInputStream fileInputStream, Logger logger, AIUser user, String cellValue,
      int j,
      ImpactClassic impactClassic, String cellIntValue) throws IOException, MandatoryFieldException {
    if (cellValue == null || cellValue.trim().isEmpty()) {
      logger.info("year Required");
      fileInputStream.close();
      createImportImpactErrorNotification(user, "year is required! (Ligne:" + rowNum + " cell:" + j + ")");
      throw new MandatoryFieldException();
    }
    impactClassic.setYear(Integer.parseInt(cellIntValue));
  }

  public void setImpactClassicCurrencyFromSheet(int rowNum, FileInputStream fileInputStream, Logger logger, AIUser user, String cellValue,
      int j,
      ImpactClassic impactClassic) throws IOException, MandatoryFieldException, ResultNotFoundException, NotUniqueResultException {
    if (cellValue == null || cellValue.trim().isEmpty()) {
      logger.info("currency Required");
      fileInputStream.close();
      createImportImpactErrorNotification(user,
          "Currency is required! (Ligne:" + rowNum + " cell:" + j + ")");
      throw new MandatoryFieldException();
    }
    List<Currency> currencies = currencyRepository.findByNameAndActiveTrue(cellValue);
    if (currencies.isEmpty()) {
      createImportImpactErrorNotification(user, "Currency not found! (Ligne:" + rowNum + " cell:" + j + ")");
      throw new ResultNotFoundException();
    } else if (currencies.size() > 1) {
      createImportImpactErrorNotification(user,
          "Too many currencies found! (Ligne:" + rowNum + " cell:" + j + ")");
      throw new NotUniqueResultException();
    } else {
      impactClassic.setCurrency(currencies.get(0));
    }
  }

  private ImpactInsurance getImpactInsuranceFromSheet(HSSFSheet sheet, int colNumber, int rowNum,
      FileInputStream fileInputStream, Logger logger, AIUser user, Company company)
      throws ResultNotFoundException, NotUniqueResultException, IOException, MandatoryFieldException,
      InvalidContentException {
    String cellValue = null;
    String cellIntValue = null;
    String colName = null;

    ImpactInsurance impactInsurance = new ImpactInsurance();
    impactInsurance.setCompany(company);
    impactInsurance.setFinancialSector(company.getFinancialESGSector());
    for (int j = 0; j < colNumber; j++) {
      CellData cellData = getCellData(sheet, rowNum, j);
      cellValue = cellData.cellValue();
      cellIntValue = cellData.cellIntValue();
      colName = cellData.colName();
      setImpactInsuranceField(rowNum, fileInputStream, logger, user, colName, cellValue, j, impactInsurance, cellIntValue);
    }
    impactInsurance.setCreationDate(new Date());
    return impactInsurance;
  }

  public void setImpactInsuranceField(int rowNum, FileInputStream fileInputStream, Logger logger, AIUser user, String colName,
      String cellValue, int j,
      ImpactInsurance impactInsurance, String cellIntValue)
      throws IOException, MandatoryFieldException, ResultNotFoundException, NotUniqueResultException {
    if (colName.equalsIgnoreCase("currency")) {
      setImpactInsuranceCurrencyFromSheet(rowNum, fileInputStream, logger, user, cellValue, j, impactInsurance);
    } else if (colName.equalsIgnoreCase("year")) {
      setImpactInsuranceYearFromSheet(rowNum, fileInputStream, logger, user, cellValue, j, impactInsurance, cellIntValue);
    } else if (colName.equalsIgnoreCase("list Of Memberships And Partnerships")) {
      impactInsurance.setListOfMembershipsAndPartnerships(cellValue);
    } else if (colName.equalsIgnoreCase("signed Audited Accounts")) {
      impactInsurance.setSignedAuditedAccounts(cellValue.equalsIgnoreCase("oui"));
    } else if (colName.equalsIgnoreCase("confirmation Letter From Auditors")) {
      impactInsurance.setConfirmationLetterFromAuditors(cellValue.equalsIgnoreCase("oui"));
    }
    if (cellValue == null || cellValue.trim().isEmpty()) {
      return;
    }
    if (colName.equalsIgnoreCase("total Gross Premiums")) {
      impactInsurance.setTotalGrossPremiums(Double.parseDouble(cellValue));
    } else if (colName.equalsIgnoreCase(
        "percentage of clients with no relationship with insurer")) {
      impactInsurance.setPercentage(Double.parseDouble(cellValue));

    } else if (colName.equalsIgnoreCase("gross Premiums Life Individuals")) {
      impactInsurance.setGrossPremiumsLifeIndividuals(Double.parseDouble(cellValue));

    } else if (colName.equalsIgnoreCase("gross Premiums Life Corporates")) {
      impactInsurance.setGrossPremiumsLifeCorporates(Double.parseDouble(cellValue));

    } else if (colName.equalsIgnoreCase("gross Premiums Non Life Individuals")) {
      impactInsurance.setGrossPremiumsNonLifeIndividuals(Double.parseDouble(cellValue));

    } else if (colName.equalsIgnoreCase("gross Premiums Non Life Corporates")) {
      impactInsurance.setGrossPremiumsNonLifeCorporates(Double.parseDouble(cellValue));

    } else if (colName.equalsIgnoreCase("gross Premiums Women")) {
      impactInsurance.setGrossPremiumsWomen(Double.parseDouble(cellValue));

    } else if (colName.equalsIgnoreCase("gross Premiums Men")) {
      impactInsurance.setGrossPremiumsMen(Double.parseDouble(cellValue));

    } else if (colName.equalsIgnoreCase("gross Premiums Rural")) {
      impactInsurance.setGrossPremiumsRural(Double.parseDouble(cellValue));

    } else if (colName.equalsIgnoreCase("gross Premiums Urban")) {
      impactInsurance.setGrossPremiumsUrban(Double.parseDouble(cellValue));

    } else if (colName.equalsIgnoreCase("claims Paid Life Individuals")) {
      impactInsurance.setClaimsPaidLifeIndividuals(Double.parseDouble(cellValue));

    } else if (colName.equalsIgnoreCase("claims Paid Life Collective")) {
      impactInsurance.setClaimsPaidLifeCollective(Double.parseDouble(cellValue));

    } else if (colName.equalsIgnoreCase("claims Paid Non Life Individuals")) {
      impactInsurance.setClaimsPaidNonLifeIndividuals(Double.parseDouble(cellValue));

    } else if (colName.equalsIgnoreCase("claims Paid Non Life Corporates")) {
      impactInsurance.setClaimsPaidNonLifeCorporates(Double.parseDouble(cellValue));

    } else if (colName.equalsIgnoreCase("breakdown Public")) {
      impactInsurance.setBreakdownPublic(Double.parseDouble(cellValue));

    } else if (colName.equalsIgnoreCase("breakdown Banks")) {
      impactInsurance.setBreakdownBanks(Double.parseDouble(cellValue));

    } else if (colName.equalsIgnoreCase("breakdown Insurance")) {
      impactInsurance.setBreakdownInsurance(Double.parseDouble(cellValue));

    } else if (colName.equalsIgnoreCase("breakdown Communication")) {
      impactInsurance.setBreakdownCommunication(Double.parseDouble(cellValue));

    } else if (colName.equalsIgnoreCase("breakdown Real Estate")) {
      impactInsurance.setBreakdownRealEstate(Double.parseDouble(cellValue));

    } else if (colName.equalsIgnoreCase("breakdown Other Placements")) {
      impactInsurance.setBreakdownOtherPlacements(Double.parseDouble(cellValue));

    } else if (colName.equalsIgnoreCase("number Of Inhouse Branches")) {
      impactInsurance.setNumberOfInhouseBranches(Integer.parseInt(cellIntValue));

    } else if (colName.equalsIgnoreCase("number Of Branches Of Brokers")) {
      impactInsurance.setNumberOfBranchesOfBrokers(Integer.parseInt(cellIntValue));

    } else if (colName.equalsIgnoreCase("number Of Branches Outside Capital City")) {
      impactInsurance.setNumberOfBranchesOutsideCapitalCity(Integer.parseInt(cellIntValue));

    } else if (colName.equalsIgnoreCase("percentage Of Claims Reimbursed")) {
      impactInsurance.setPercentageOfClaimsReimbursed(Double.parseDouble(cellValue));

    } else if (colName.equalsIgnoreCase("income Taxes")) {
      impactInsurance.setIncomeTaxes(Double.parseDouble(cellValue));

    } else if (colName.equalsIgnoreCase("other Taxes Paid Locally")) {
      impactInsurance.setOtherTaxesPaidLocally(Double.parseDouble(cellValue));

    } else if (colName.equalsIgnoreCase("list Of Certifications And Endorsements")) {
      impactInsurance.setListOfCertificationsAndEndorsements(cellValue);

    }
    setImpactInsuranceEmployeesData(colName, cellValue, impactInsurance, cellIntValue);
  }

  public void setImpactInsuranceEmployeesData(String colName, String cellValue, ImpactInsurance impactInsurance, String cellIntValue) {
    if (colName.equalsIgnoreCase("number Of Full Time Employees")) {
      impactInsurance.setNumberOfFullTimeEmployees(Integer.parseInt(cellIntValue));
    } else if (colName.equalsIgnoreCase("number Of Temporary Employees")) {
      impactInsurance.setNumberOfTemporaryEmployees(Integer.parseInt(cellIntValue));

    } else if (colName.equalsIgnoreCase("number Of Temporary Female employees")) {
      impactInsurance.setNumberOfTemporaryFemaleEmployees(Integer.parseInt(cellIntValue));

    } else if (colName.equalsIgnoreCase("number Of Full Time Female Employees")) {
      impactInsurance.setNumberOfFullTimeFemaleEmployees(Integer.parseInt(cellIntValue));

    } else if (colName.equalsIgnoreCase("number Of Jobs Created During Year")) {
      impactInsurance.setNumberOfJobsCreatedDuringYear(Integer.parseInt(cellIntValue));

    } else if (colName.equalsIgnoreCase("number Of Departures")) {
      impactInsurance.setNumberOfDepartures(Integer.parseInt(cellIntValue));

    } else if (colName.equalsIgnoreCase("total Salaries Paid")) {
      impactInsurance.setTotalSalariesPaid(Double.parseDouble(cellValue));

    } else if (colName.equalsIgnoreCase("full Time Wages")) {
      impactInsurance.setFullTimeWages(Double.parseDouble(cellValue));

    } else if (colName.equalsIgnoreCase("full Time Wages For Female")) {
      impactInsurance.setFullTimeWagesForFemale(Double.parseDouble(cellValue));

    } else if (colName.equalsIgnoreCase("training Expense")) {
      impactInsurance.setTrainingExpense(Double.parseDouble(cellValue));

    } else if (colName.equalsIgnoreCase("number Of Employees Trained")) {
      impactInsurance.setNumberOfEmployeesTrained(Integer.parseInt(cellIntValue));

    }
  }

  public void setImpactInsuranceYearFromSheet(int rowNum, FileInputStream fileInputStream, Logger logger, AIUser user, String cellValue,
      int j,
      ImpactInsurance impactInsurance, String cellIntValue) throws IOException, MandatoryFieldException {
    if (cellValue == null || cellValue.trim().isEmpty()) {
      logger.info("year Required");
      fileInputStream.close();
      createImportImpactErrorNotification(user, "year is required! (Ligne:" + rowNum + " cell:" + j + ")");
      throw new MandatoryFieldException();
    }
    impactInsurance.setYear(Integer.parseInt(cellIntValue));
  }

  public void setImpactInsuranceCurrencyFromSheet(int rowNum, FileInputStream fileInputStream, Logger logger, AIUser user, String cellValue,
      int j,
      ImpactInsurance impactInsurance) throws IOException, MandatoryFieldException, ResultNotFoundException, NotUniqueResultException {
    if (cellValue == null || cellValue.trim().isEmpty()) {
      logger.info("currency Required");
      fileInputStream.close();
      createImportImpactErrorNotification(user,
          "Currency is required! (Ligne:" + rowNum + " cell:" + j + ")");
      throw new MandatoryFieldException();
    }
    List<Currency> currencies = currencyRepository.findByNameAndActiveTrue(cellValue);
    if (currencies.isEmpty()) {
      createImportImpactErrorNotification(user,
          "Currency does not exist! (Ligne:" + rowNum + " cell:" + j + ")");
      throw new ResultNotFoundException();
    } else if (currencies.size() > 1) {
      createImportImpactErrorNotification(user,
          "Too many currencies found! (Ligne:" + rowNum + " cell:" + j + ")");
      throw new NotUniqueResultException();
    } else {
      impactInsurance.setCurrency(currencies.get(0));
    }
  }

  private CellData getCellData(HSSFSheet sheet, int rowNum, int j) {
    String cellValue = null;
    String cellIntValue = null;
    String colName = null;
    colName = sheet.getRow(0).getCell(j).getStringCellValue().replace(" (*)", "");
    Cell cell = sheet.getRow(rowNum).getCell(j);
    if (cell != null) {
      int cellType = sheet.getRow(rowNum).getCell(j).getCellType();
      if (cellType != 0) {
        cellValue = sheet.getRow(rowNum).getCell(j).getStringCellValue().trim();
      } else if (cellType == 0) {
        cellValue = String.valueOf(cell.getNumericCellValue());
        cellIntValue = String.valueOf((int) cell.getNumericCellValue());
      }
    } else {
      cellValue = "";
    }
    return new CellData(cellValue, cellIntValue, colName);
  }

  private ImpactBanking getImpactBankingFromSheet(HSSFSheet sheet, int colNumber, int rowNum,
      FileInputStream fileInputStream, Logger logger, AIUser user, Company company)
      throws ResultNotFoundException, NotUniqueResultException, InvalidContentException, IOException,
      MandatoryFieldException {
    String cellValue = null;
    String cellIntValue = null;
    String colName = null;
    ImpactBanking ImpactBanking = new ImpactBanking();
    ImpactBanking.setCompany(company);
    ImpactBanking.setFinancialSector(company.getFinancialESGSector());
    for (int j = 0; j < colNumber; j++) {
      CellData cellData = getCellData(sheet, rowNum, j);
      cellValue = cellData.cellValue();
      cellIntValue = cellData.cellIntValue();
      colName = cellData.colName();
      setImpactBankingField(rowNum, fileInputStream, logger, user, colName, cellValue, j, ImpactBanking, cellIntValue);
    }
    ImpactBanking.setCreationDate(new Date());
    return ImpactBanking;
  }

  public void setImpactBankingField(int rowNum, FileInputStream fileInputStream, Logger logger, AIUser user, String colName,
      String cellValue, int j,
      ImpactBanking ImpactBanking, String cellIntValue)
      throws IOException, MandatoryFieldException, ResultNotFoundException, NotUniqueResultException {
    if (colName.equalsIgnoreCase("currency")) {
      setImpactBankingCurrencyFromSheet(rowNum, fileInputStream, logger, user, cellValue, j, ImpactBanking);
    } else if (colName.equalsIgnoreCase("year")) {
      setImpactBankingYearFromSheet(rowNum, fileInputStream, logger, user, cellValue, j, ImpactBanking, cellIntValue);
    } else if (colName.equalsIgnoreCase("list Of Certifications And Endorsements")) {
      ImpactBanking.setListOfCertificationsAndEndorsements(cellValue);
    } else if (colName.equalsIgnoreCase("list Of Memberships And Partnerships")) {
      ImpactBanking.setListOfMembershipsAndPartnerships(cellValue);
    } else if (colName.equalsIgnoreCase("signed Audited Accounts")) {
      ImpactBanking.setSignedAuditedAccounts(cellValue.equalsIgnoreCase("oui"));
    } else if (colName.equalsIgnoreCase("confirmation Letter From Auditors")) {
      ImpactBanking.setConfirmationLetterFromAuditors(cellValue.equalsIgnoreCase("oui"));
    }
    if (cellValue == null || cellValue.trim().isEmpty()) {
      return;
    }
    if (colName.equalsIgnoreCase("total Loan Portfolio")) {
      ImpactBanking.setTotalLoanPortfolio(Double.parseDouble(cellValue));

    } else if (colName.equalsIgnoreCase("loans Disbursed During Year")) {
      ImpactBanking.setLoansDisbursedDuringYear(Double.parseDouble(cellValue));

    } else if (colName
        .equalsIgnoreCase(
            "percentage of borrowers with no relationship with a financial institution")) {
      ImpactBanking.setPercentage(Double.parseDouble(cellValue));

    } else if (colName.equalsIgnoreCase("agricultural Activities")) {
      ImpactBanking.setAgriculturalActivities(Double.parseDouble(cellValue));

    } else if (colName.equalsIgnoreCase("industry And Manufacturing")) {
      ImpactBanking.setIndustryAndManufacturing(Double.parseDouble(cellValue));

    } else if (colName.equalsIgnoreCase("services")) {
      ImpactBanking.setServices(Double.parseDouble(cellValue));

    } else if (colName.equalsIgnoreCase("infrastructure")) {
      ImpactBanking.setInfrastructure(Double.parseDouble(cellValue));

    } else if (colName.equalsIgnoreCase("consumption & others")) {
      ImpactBanking.setConsumption(Double.parseDouble(cellValue));

    } else if (colName.equalsIgnoreCase("number Of Branches")) {
      ImpactBanking.setNumberOfBranches(Integer.parseInt(cellIntValue));

    } else if (colName.equalsIgnoreCase("number Of Branches Outside CapitalCity")) {
      ImpactBanking.setNumberOfBranchesOutsideCapitalCity(Integer.parseInt(cellIntValue));

    } else if (colName.equalsIgnoreCase("percentage Of Loans Disbursed Within Twelve Days")) {
      ImpactBanking.setPercentageOfLoansDisbursedWithinTwelveDays(
          Double.parseDouble(cellValue));

    } else if (colName.equalsIgnoreCase("number Of Full Time Employees")) {
      ImpactBanking.setNumberOfFullTimeEmployees(Integer.parseInt(cellIntValue));

    } else if (colName.equalsIgnoreCase("number Of Temporary Employees")) {
      ImpactBanking.setNumberOfTemporaryEmployees(Integer.parseInt(cellIntValue));

    } else if (colName.equalsIgnoreCase("number Of Full Time Female Employees")) {
      ImpactBanking.setNumberOfFullTimeFemaleEmployees(Integer.parseInt(cellIntValue));

    } else if (colName.equalsIgnoreCase("number Of Temporary Female Employees")) {
      ImpactBanking.setNumberOfTemporaryFemaleEmployees(Integer.parseInt(cellIntValue));

    } else if (colName.equalsIgnoreCase("number Of Jobs Created During Year")) {
      ImpactBanking.setNumberOfJobsCeatedDuringYear(Integer.parseInt(cellIntValue));

    } else if (colName.equalsIgnoreCase("number Of Departures")) {
      ImpactBanking.setNumberOfDepartures(Integer.parseInt(cellIntValue));

    } else if (colName.equalsIgnoreCase("total Salaries Paid")) {
      ImpactBanking.setTotalSalariesPaid(Double.parseDouble(cellValue));

    } else if (colName.equalsIgnoreCase("full Time Wages")) {
      ImpactBanking.setFullTimeWages(Double.parseDouble(cellValue));

    } else if (colName.equalsIgnoreCase("full Time Wages Female")) {
      ImpactBanking.setFullTimeWagesFemale(Double.parseDouble(cellValue));

    } else if (colName.equalsIgnoreCase("training Expense")) {
      ImpactBanking.setTrainingExpense(Double.parseDouble(cellValue));

    } else if (colName.equalsIgnoreCase("number Of Employees Trained")) {
      ImpactBanking.setNumberOfEmployeesTrained(Integer.parseInt(cellIntValue));

    } else if (colName.equalsIgnoreCase("income Taxes")) {
      ImpactBanking.setIncomeTaxes(Double.parseDouble(cellValue));

    } else if (colName.equalsIgnoreCase("other Taxes Paid Locally")) {
      ImpactBanking.setOtherTaxesPaidLocally(Double.parseDouble(cellValue));

    }
    setImpactBankingLoanData(colName, cellValue, ImpactBanking);
  }

  public void setImpactBankingLoanData(String colName, String cellValue, ImpactBanking ImpactBanking) {
    if (colName.equalsIgnoreCase("total Housing Loan Portfolio")) {
      ImpactBanking.setTotalHousingLoanPortfolio(Double.parseDouble(cellValue));

    } else if (colName.equalsIgnoreCase("Net Loan Portfolio")) {
      ImpactBanking.setNetLoanportfolio(Double.parseDouble(cellValue));

    } else if (colName.equalsIgnoreCase("total Consumer Loan Portfolio")) {
      ImpactBanking.setTotalConsumerLoanPortfolio(Double.parseDouble(cellValue));

    } else if (colName.equalsIgnoreCase("total Microentreprises Loan Portfolio")) {
      ImpactBanking.setTotalMicroentreprisesLoanPortfolio(Double.parseDouble(cellValue));

    } else if (colName.equalsIgnoreCase("total Small Entreprises Loan Portfolio")) {
      ImpactBanking.setTotalSmallEntreprisesLoanPortfolio(Double.parseDouble(cellValue));

    } else if (colName.equalsIgnoreCase("total Medium Entreprises Loan Portfolio")) {
      ImpactBanking.setTotalMediumEntreprisesLoanPortfolio(Double.parseDouble(cellValue));

    } else if (colName.equalsIgnoreCase("total Corporate Loan Portfolio")) {
      ImpactBanking.setTotalCorporateLoanPortfolio(Double.parseDouble(cellValue));

    } else if (colName.equalsIgnoreCase("total Loan Portfolio Governments")) {
      ImpactBanking.setTotalLoanPortfolioGovernments(Double.parseDouble(cellValue));

    } else if (colName.equalsIgnoreCase("total Loan Portfolio Financial Insitutions")) {
      ImpactBanking.setTotalLoanPortfolioFinancialInsitutions(Double.parseDouble(cellValue));

    } else if (colName.equalsIgnoreCase("loan Portfolio Women")) {
      ImpactBanking.setLoanPortfolioWomen(Double.parseDouble(cellValue));

    } else if (colName.equalsIgnoreCase("loan Portfolio Men")) {
      ImpactBanking.setLoanPortfolioMen(Double.parseDouble(cellValue));

    } else if (colName.equalsIgnoreCase("Loan rural")) {
      ImpactBanking.setRural(Double.parseDouble(cellValue));

    } else if (colName.equalsIgnoreCase("Loan urban")) {
      ImpactBanking.setUrban(Double.parseDouble(cellValue));

    }
  }

  private void setImpactBankingYearFromSheet(int rowNum, FileInputStream fileInputStream, Logger logger, AIUser user, String cellValue,
      int j,
      ImpactBanking ImpactBanking, String cellIntValue) throws IOException, MandatoryFieldException {
    if (cellValue == null || cellValue.trim().isEmpty()) {
      logger.info("year Required");
      fileInputStream.close();
      createImportImpactErrorNotification(user, "year is required! (Ligne:" + rowNum + " cell:" + j + ")");
      throw new MandatoryFieldException();
    }
    ImpactBanking.setYear(Integer.parseInt(cellIntValue));
  }

  public void setImpactBankingCurrencyFromSheet(int rowNum, FileInputStream fileInputStream, Logger logger, AIUser user, String cellValue,
      int j,
      ImpactBanking ImpactBanking) throws IOException, MandatoryFieldException, ResultNotFoundException, NotUniqueResultException {
    if (cellValue == null || cellValue.trim().isEmpty()) {
      logger.info("currency Required");
      fileInputStream.close();
      createImportImpactErrorNotification(user,
          "Currency is required! (Ligne:" + rowNum + " cell:" + j + ")");
      throw new MandatoryFieldException();
    }
    List<Currency> currencies = currencyRepository.findByNameAndActiveTrue(cellValue);
    if (currencies.isEmpty()) {
      createImportImpactErrorNotification(user,
          "Curency does not exist! (Ligne:" + rowNum + " cell:" + j + ")");
      throw new ResultNotFoundException();
    } else if (currencies.size() > 1) {
      createImportImpactErrorNotification(user,
          "Too many currencies found! (Ligne:" + rowNum + " cell:" + j + ")");
      throw new NotUniqueResultException();
    } else {
      ImpactBanking.setCurrency(currencies.get(0));
    }
  }

  private Logger logger() throws SecurityException, IOException {
    FileHandler fh;
    String className = this.getClass().getSimpleName();
    Logger logger = Logger.getLogger(className);
    String filePath = importPath + "LogFile.log";
    fh = new FileHandler(filePath);
    logger.addHandler(fh);
    SimpleFormatter formatter = new SimpleFormatter();
    fh.setFormatter(formatter);
    fh.close();
    return logger;

  }

  private HSSFSheet getSheet(FileInputStream fileInputStream) {
    HSSFWorkbook workbook = null;
    try {
      workbook = new HSSFWorkbook(fileInputStream);
    } catch (IOException e) {
      logger.error("An error occurred", e);
    }
    HSSFSheet sheet = workbook.getSheetAt(1);
    return sheet;
  }

  public void createImportImpactErrorNotification(AIUser user, String description) {
    Notification notification = new Notification();
    notification.setUser(user);
    notification.setDate(new Date());
    notification.setStatus(NotificationStatusEnum.ERROR);
    notification.setTitle("Import Impacts");
    notification.setDescription(description);
    notifRepository.save(notification);

  }

  public void createImportImpactSuccessNotification(AIUser user, String description) {
    Notification notification = new Notification();
    notification.setUser(user);
    notification.setDate(new Date());
    notification.setStatus(NotificationStatusEnum.SUCCESS);
    notification.setTitle("Import Impacts");
    notification.setDescription(description);
    notifRepository.save(notification);
  }

  private record CellData(String cellValue, String cellIntValue, String colName) {

  }


}
