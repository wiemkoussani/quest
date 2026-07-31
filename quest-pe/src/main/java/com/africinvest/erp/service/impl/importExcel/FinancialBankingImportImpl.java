package com.africinvest.erp.service.impl.importExcel;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.financial.FinancialBanking;
import com.africinvest.erp.domain.parameter.Currency;
import com.africinvest.erp.domain.parameter.FinancialType;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.task.Notification;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.enumerations.NotificationStatusEnum;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.exception.InvalidContentException;
import com.africinvest.erp.exception.MandatoryFieldException;
import com.africinvest.erp.exception.NotUniqueResultException;
import com.africinvest.erp.exception.ResultNotFoundException;
import com.africinvest.erp.repository.parameter.CurrencyRepository;
import com.africinvest.erp.repository.parameter.FinancialTypeRepository;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import com.africinvest.erp.repository.task.NotificationRepository;
import com.africinvest.erp.service.importExcel.IFinancialBankingImport;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.logging.Logger;
import lombok.AllArgsConstructor;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.ss.usermodel.Cell;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class FinancialBankingImportImpl implements IFinancialBankingImport {

  private final CurrencyRepository currencyRepository;
  private final ParameterRepository parameterRepository;
  private final FinancialTypeRepository financialTypeRepository;
  private final NotificationRepository notifRepository;

  @Override
  public FinancialBanking getFinancialBankingFromSheet(HSSFSheet sheet, int colNumber, int rowNum,
      FileInputStream fileInputStream, Logger logger, AIUser user, Company company)
      throws ResultNotFoundException, NotUniqueResultException, InvalidContentException, MandatoryFieldException,
      IOException {
    String cellValue = null;
    String cellIntValue = null;
    FinancialBanking financialBanking = new FinancialBanking();
    financialBanking.setCompany(company);
    financialBanking.setFinancialSector(company.getFinancialESGSector());
    for (int j = 1; j < colNumber; j++) {
      // String cellValue = sheet.getRow(rowNum).getCell(j).getStringCellValue();
      String colName = sheet.getRow(0).getCell(j).getStringCellValue().replace(" (*)", "");
      ;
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
      setFieldValue(rowNum, fileInputStream, logger, user, colName, cellValue, j, financialBanking, cellIntValue);
    }
    financialBanking.setCreationDate(new Date());

    return financialBanking;
  }

  public void setFieldValue(int rowNum, FileInputStream fileInputStream, Logger logger, AIUser user, String colName, String cellValue,
      int j, FinancialBanking financialBanking, String cellIntValue)
      throws ResultNotFoundException, NotUniqueResultException, IOException, MandatoryFieldException, InvalidContentException {
    Map<String, Consumer<Double>> doubleSetters = new HashMap<>();
    doubleSetters.put("total Assets", financialBanking::setTotalAssets);
    doubleSetters.put("net Equity", financialBanking::setNetEquity);
    doubleSetters.put("gross Loan Portfolio", financialBanking::setGrossLoanPortfolio);
    doubleSetters.put("par Or Non Performing Loans", financialBanking::setParOrNonPerformingLoans);
    doubleSetters.put("loss Loan Reserve", financialBanking::setLossLoanReserve);
    doubleSetters.put("net Loan Portfolio", financialBanking::setNetLoanPortfolio);
    doubleSetters.put("international Loans And Lines", financialBanking::setInternationalLoansAndLines);
    doubleSetters.put("local Institutional Deposits", financialBanking::setLocalInstitutionalDeposits);
    doubleSetters.put("individual Deposits And Savings", financialBanking::setIndividualDepositsAndSavings);
    doubleSetters.put("off Balance Sheet Guarantees", financialBanking::setOffBalanceSheetGuarantees);
    doubleSetters.put("profit After Taxes", financialBanking::setProfitAfterTaxes);
    doubleSetters.put("gross Interest Income", financialBanking::setGrossInterestIncome);
    doubleSetters.put("gross Interest Expense", financialBanking::setGrossInterestExpense);
    doubleSetters.put("net Interest Income", financialBanking::setNetInterestIncome);
    doubleSetters.put("net Banking Income", financialBanking::setNetBankingIncome);
    doubleSetters.put("operating Expense", financialBanking::setOperatingExpense);
    doubleSetters.put("cost Of Risk", financialBanking::setCostOfRisk);
    doubleSetters.put("return On Assets", financialBanking::setReturnOnAssets);
    doubleSetters.put("return On Equity", financialBanking::setReturnOnEquity);
    doubleSetters.put("deposits Loans", financialBanking::setDepositsLoans);
    doubleSetters.put("car", financialBanking::setCar);
    doubleSetters.put("par Or Npl", financialBanking::setParOrNpl);
    doubleSetters.put("coverage Ratio", financialBanking::setCoverageRatio);
    doubleSetters.put("other Banking Income", financialBanking::setOtherBankingIncome);
    doubleSetters.put("cost To Income Ratio", financialBanking::setCostToIncomeRatio);
    doubleSetters.put("cost Of Risk Or Net Banking Income", financialBanking::setCostOfRiskOrNetBankingIncome);
    doubleSetters.put("average Lending Rate", financialBanking::setAverageLendingRate);
    doubleSetters.put("average Cost Of Funding", financialBanking::setAverageCostOfFunding);
    doubleSetters.put("average Of Outstanding Loans", financialBanking::setAverageOfOutstandingLoans);
    doubleSetters.put("average Of Individual Deposit And Savings Accounts",
        financialBanking::setAverageOfIndividualDepositAndSavingsAccounts);
    doubleSetters.put("average Of Employees", financialBanking::setAverageOfEmployees);
    doubleSetters.put("average Of Branches And Outlets", financialBanking::setAverageOfBranchesAndOutlets);
    doubleSetters.put("total Cost Of Technical Assistance", financialBanking::setTotalCostOfTechnicalAssistance);
    doubleSetters.put("grants Received Through Holding", financialBanking::setGrantsReceivedThroughHolding);
    doubleSetters.put("technical Assistance Coverage By Grants", financialBanking::setTechnicalAssistanceCoverageByGrants);
    doubleSetters.put("grants Received Directly By Company", financialBanking::setGrantsReceivedDirectlyByCompany);

    if (colName.equalsIgnoreCase("financial Type")) {
      setFinancialType(rowNum, user, cellValue, j, financialBanking);
    } else if (colName.equalsIgnoreCase("financial Status")) {
      setFinancialStatus(rowNum, user, cellValue, j, financialBanking);
    } else if (colName.equalsIgnoreCase("year")) {
      setYear(rowNum, fileInputStream, logger, user, cellValue, j, financialBanking, cellIntValue);
    } else if (colName.equalsIgnoreCase("currency")) {
      setCurrency(rowNum, user, cellValue, j, financialBanking);
    } else if (colName.equalsIgnoreCase("consolidated")) {
      setConsolidated(rowNum, fileInputStream, logger, user, cellValue, j, financialBanking);
    } else if (colName.equalsIgnoreCase("comment")) {
      financialBanking.setComment(cellValue);
    } else if (doubleSetters.containsKey(colName)) {
      doubleSetters.get(colName).accept(parseDouble(cellValue));
    } else {
      saveNotification(user, "Invalid file content: Please check your file structure !!");
      throw new InvalidContentException();
    }
  }

  public void setConsolidated(int rowNum, FileInputStream fileInputStream, Logger logger, AIUser user, String cellValue, int j,
      FinancialBanking financialBanking) throws IOException, MandatoryFieldException {
    if (cellValue == null || cellValue.trim().isEmpty()) {
      logger.info("consolidated Required");
      fileInputStream.close();
      saveNotification(user, "Consolidation is required! (Ligne:" + rowNum + " cell:" + j + ")");
      throw new MandatoryFieldException();
    }
    if (cellValue.equalsIgnoreCase("oui")) {
      financialBanking.setConsolidated(true);
    } else {
      financialBanking.setConsolidated(false);
    }
  }

  public void setYear(int rowNum, FileInputStream fileInputStream, Logger logger, AIUser user, String cellValue, int j,
      FinancialBanking financialBanking, String cellIntValue) throws IOException, MandatoryFieldException {
    if (cellValue == null || cellValue.trim().isEmpty()) {
      logger.info("year Required");
      fileInputStream.close();
      saveNotification(user, "year is required! (Ligne:" + rowNum + " cell:" + j + ")");
      throw new MandatoryFieldException();
    }
    financialBanking.setYear(Integer.parseInt(cellIntValue));
  }

  public void setCurrency(int rowNum, AIUser user, String cellValue, int j, FinancialBanking financialBanking)
      throws ResultNotFoundException, NotUniqueResultException {
    List<Currency> currencies = currencyRepository.findByNameAndActiveTrue(cellValue);
    if (currencies.isEmpty()) {
      saveNotification(user, "Currency is required! (Ligne:" + rowNum + " cell:" + j + ")");
      throw new ResultNotFoundException();
    } else if (currencies.size() > 1) {
      saveNotification(user, "Too many currencies found! (Ligne:" + rowNum + " cell:" + j + ")");
      throw new NotUniqueResultException();
    } else {
      financialBanking.setCurrency(currencies.get(0));
    }
  }

  public void setFinancialStatus(int rowNum, AIUser user, String cellValue, int j, FinancialBanking financialBanking)
      throws ResultNotFoundException, NotUniqueResultException {
    List<Parameter> financialStatus = parameterRepository
        .findParameterByValueAndTypeAndActiveTrue(cellValue,
            ParameterTypeEnum.FINANCIAL_STATUS);
    if (financialStatus.isEmpty()) {
      saveNotification(user, "Financial Status is required! (Ligne:" + rowNum + " cell:" + j + ")");
      throw new ResultNotFoundException();
    } else if (financialStatus.size() > 1) {
      saveNotification(user, "Too many financial types found! (Ligne:" + rowNum + " cell:" + j + ")");
      throw new NotUniqueResultException();
    } else {
      financialBanking.setFinancialStatus(financialStatus.get(0));
    }
  }

  public void setFinancialType(int rowNum, AIUser user, String cellValue, int j, FinancialBanking financialBanking)
      throws ResultNotFoundException, NotUniqueResultException {
    List<FinancialType> financialTypes = financialTypeRepository.findByValueAndActiveTrue(
        cellValue);
    if (financialTypes.isEmpty()) {
      saveNotification(user, "Financial type is required! (Ligne:" + rowNum + " cell:" + j + ")");
      throw new ResultNotFoundException();
    } else if (financialTypes.size() > 1) {
      saveNotification(user, "Too many financial types found! (Ligne:" + rowNum + " cell:" + j + ")");
      throw new NotUniqueResultException();
    } else {
      financialBanking.setFinancialType(financialTypes.get(0));
    }
  }

  public void saveNotification(AIUser user, String rowNum) {
    Notification notification = new Notification();
    notification.setUser(user);
    notification.setDate(new Date());
    notification.setStatus(NotificationStatusEnum.ERROR);
    notification.setTitle("Import Financials");
    notification.setDescription(
        rowNum);
    notifRepository.save(notification);
  }

  public Double parseDouble(String str) {
    if (str == null || str.trim().isEmpty()) {
      return null;
    }
    return Double.parseDouble(str);
  }


}
