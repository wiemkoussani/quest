package com.africinvest.erp.service.impl.importExcel;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.financial.FinancialClassic;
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
import com.africinvest.erp.service.importExcel.IFinancialClassicImport;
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

public class FinancialClassicImportImpl implements IFinancialClassicImport {

  private final CurrencyRepository currencyRepository;
  private final ParameterRepository parameterRepository;
  private final FinancialTypeRepository financialTypeRepository;
  private final NotificationRepository notifRepository;

  @Override
  public FinancialClassic getFinancialClassicFromSheet(HSSFSheet sheet, int colNumber, int rowNum,
      FileInputStream fileInputStream, Logger logger, AIUser user, Company company)
      throws ResultNotFoundException, NotUniqueResultException, IOException, MandatoryFieldException,
      InvalidContentException {
    boolean reduced = false;
    String cellValue = null;
    String cellIntValue = null;
    FinancialClassic financialClassic = new FinancialClassic();
    financialClassic.setCompany(company);
    financialClassic.setFinancialSector(company.getFinancialESGSector());
    for (int j = 1; j < colNumber; j++) {
      String colName = sheet.getRow(0).getCell(j).getStringCellValue().replace(" (*)", "");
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
      boolean validColName = true;
      if (colName.equalsIgnoreCase("financial Type")) {
        reduced = setFinancialType(rowNum, fileInputStream, logger, user, cellValue, j, financialClassic);
      } else if (colName.equalsIgnoreCase("financial Status")) {
        setFinancialStatus(rowNum, user, cellValue, j, financialClassic);
      } else if (colName.equalsIgnoreCase("year")) {
        setYear(rowNum, fileInputStream, logger, user, cellValue, j, financialClassic, cellIntValue);
      } else if (colName.equalsIgnoreCase("consolidated")) {
        setConsolidated(rowNum, fileInputStream, logger, user, cellValue, j, financialClassic);
      } else if (colName.equalsIgnoreCase("currency")) {
        setCurrency(rowNum, fileInputStream, logger, user, cellValue, j, financialClassic);
      } else {
        validColName = false;
      }
      if (reduced) {
        validColName = validColName || setFieldValueForReducedType(colName, cellValue, financialClassic);
      } else {
        validColName = validColName || setFieldValueForNonReducedType(colName, cellValue, financialClassic);
      }
      if (!validColName) {
        saveNotification(user, "Import Contacts", "Invalid file content: Please check your file structure !!");
        throw new InvalidContentException();
      }
    }
    financialClassic.setCreationDate(new Date());
    return financialClassic;

  }

  public boolean setFieldValueForNonReducedType(String colName, String cellValue, FinancialClassic financialClassic) {
    Map<String, Consumer<Double>> setters = new HashMap<>();

    setters.put("fixed Assets", financialClassic::setFixedAssets);
    setters.put("intangibles assets", financialClassic::setIntangibleAssets);
    setters.put("tangibles assets", financialClassic::setTangibleAssets);
    setters.put("financial Assets", financialClassic::setFinancialAssets);
    setters.put("other Non Current Assets", financialClassic::setOtherNonCurrentAssets);
    setters.put("total Non Current Assets", financialClassic::setTotalNonCurrentAssets);
    setters.put("stocks", financialClassic::setStocks);
    setters.put("receivables", financialClassic::setReceivables);
    setters.put("other Current Assets", financialClassic::setOtherCurrentAssets);
    setters.put("cash Equivalents", financialClassic::setCashEquivalents);
    setters.put("total Assets", financialClassic::setTotalAssets);
    setters.put("share Capital", financialClassic::setShareCapital);
    setters.put("reserves", financialClassic::setReserves);
    setters.put("income surplus", financialClassic::setIncomeSurplus);
    setters.put("net income of period", financialClassic::setNetIncomeOfThePeriod);
    setters.put("total Shareholders Funds", financialClassic::setTotalShareholdersFunds);
    setters.put("non controlling interests", financialClassic::setNonControllingInterests);
    setters.put("long terms loans", financialClassic::setLongTermLoans);
    setters.put("provision", financialClassic::setProvisions);
    setters.put("suppliers", financialClassic::setSuppliers);
    setters.put("other Current Liabilities", financialClassic::setOtherCurrentLiabilities);
    setters.put("total Liabilities", financialClassic::setTotalLiabilities);
    setters.put("total Shareholders Funds Liabilities", financialClassic::setTotalShareholdersFundsLiabilities);
    setters.put("revenues", financialClassic::setRevenues);
    setters.put("cost of good", financialClassic::setCostOfGoods);
    setters.put("changes In Inventories", financialClassic::setChangesInInventories);
    setters.put("gross Margin", financialClassic::setGrossMargin);
    setters.put("salaries", financialClassic::setSalaries);
    setters.put("ebitda", financialClassic::setEbitda);
    setters.put("other operating expenses", financialClassic::setOtherOperationExpenses);
    setters.put("depreciation and amortization cost", financialClassic::setDepreciationAndAmortizationCost);
    setters.put("ebit", financialClassic::setEbit);
    setters.put("finance costs", financialClassic::setFinancialCosts);
    setters.put("finance income", financialClassic::setFinancialIncome);
    setters.put("ordinary Losses", financialClassic::setOrdinaryLosses);
    setters.put("ordinary Gains", financialClassic::setOrdinaryGains);
    setters.put("profit Before Taxes", financialClassic::setProfitBeforeTaxes);
    setters.put("taxes", financialClassic::setTaxes);
    setters.put("profit Of The Year", financialClassic::setProfitOfTheYear);
    setters.put("minority interests", financialClassic::setMinorityInterests);
    setters.put("profit Of The Year After Interests", financialClassic::setProfitOfTheYearAfterInterests);
    setters.put("gross Profit Margin", financialClassic::setGrossProfitMargin);
    setters.put("ebitda Margin", financialClassic::setEbitdaMargin);
    setters.put("profit Margin", financialClassic::setProfitMargin);
    setters.put("working Capital", financialClassic::setWorkingCapital);
    setters.put("working Capital Needs", financialClassic::setWorkingCapitalNeeds);
    setters.put("treasury WC", financialClassic::setTreasury);
    setters.put("treasury Cash", financialClassic::setTreasuryCashEq);
    setters.put("debt To Equity Ratio", financialClassic::setDebtToEquityRatio);
    setters.put("return On Equity", financialClassic::setReturnOnEquity);
    setters.put("return On Assets", financialClassic::setReturnOnAssets);
    setters.put("net Equity Funds", financialClassic::setNetEquityFunds);
    setters.put("net Debt", financialClassic::setNetDebt);
    setters.put("net Debt Ebitda", financialClassic::setNetDebtEbitda);
    setters.put("overdraft and short terms loans", financialClassic::setOverdraftAndShortTermLoans);
    setters.put("cash and cash equivalents", financialClassic::setCashEquivalents);

    if (setters.containsKey(colName.toLowerCase())) {
      setters.get(colName.toLowerCase()).accept(parseDouble(cellValue));
      return true;
    }

    return false;
  }

  public boolean setFieldValueForReducedType(String colName, String cellValue, FinancialClassic financialClassic) {
    if (colName.equalsIgnoreCase("cash and cash equivalents")) {
      financialClassic.setCashEquivalents(parseDouble(cellValue));
    } else if (colName.equalsIgnoreCase("total shareholders funds")) {
      financialClassic.setTotalShareholdersFunds(parseDouble(cellValue));
    } else if (colName.equalsIgnoreCase("long terms loans")) {
      financialClassic.setLongTermLoans(parseDouble(cellValue));
    } else if (colName.equalsIgnoreCase("revenues")) {
      financialClassic.setRevenues(parseDouble(cellValue));
    } else if (colName.equalsIgnoreCase("profit Before Taxes")) {
      financialClassic.setProfitBeforeTaxes(parseDouble(cellValue));
    } else if (colName.equalsIgnoreCase("net income of period")) {
      financialClassic.setNetIncomeOfThePeriod(parseDouble(cellValue));
    } else if (colName.equalsIgnoreCase("overdraft and short terms loans")) {
      financialClassic.setOverdraftAndShortTermLoans(parseDouble(cellValue));
    } else if (colName.equalsIgnoreCase("ebitda")) {
      financialClassic.setEbitda(parseDouble(cellValue));
    } else {
      return false;
    }
    return true;
  }

  public void setCurrency(int rowNum, FileInputStream fileInputStream, Logger logger, AIUser user, String cellValue, int j,
      FinancialClassic financialClassic) throws IOException, MandatoryFieldException, ResultNotFoundException, NotUniqueResultException {
    if (cellValue == null || cellValue.trim().isEmpty()) {
      logger.info("currency Required");
      fileInputStream.close();
      saveNotification(user, "Import Financials", "Currency is required! (Ligne:" + rowNum + " cell:" + j + ")");
      throw new MandatoryFieldException();
    }
    List<Currency> currencies = currencyRepository.findByNameAndActiveTrue(cellValue);
    if (currencies.isEmpty()) {
      saveNotification(user, "Import Financials", "Currency does not exist! (Ligne:" + rowNum + " cell:" + j + ")");
      throw new ResultNotFoundException();
    } else if (currencies.size() > 1) {
      saveNotification(user, "Import Financials", "Too many currencies found! (Ligne:" + rowNum + " cell:" + j + ")");
      throw new NotUniqueResultException();
    } else {
      financialClassic.setCurrency(currencies.get(0));
    }
  }

  public void setConsolidated(int rowNum, FileInputStream fileInputStream, Logger logger, AIUser user, String cellValue, int j,
      FinancialClassic financialClassic) throws IOException, MandatoryFieldException {
    if (cellValue == null || cellValue.trim().isEmpty()) {
      logger.info("consolidated Required");
      fileInputStream.close();
      saveNotification(user, "Import Financials", "Consolidation is required! (Ligne:" + rowNum + " cell:" + j + ")");
      throw new MandatoryFieldException();
    }

    if (cellValue.equalsIgnoreCase("oui")) {
      financialClassic.setConsolidated(true);
    } else {
      financialClassic.setConsolidated(false);
    }
  }

  public void setYear(int rowNum, FileInputStream fileInputStream, Logger logger, AIUser user, String cellValue, int j,
      FinancialClassic financialClassic, String cellIntValue) throws IOException, MandatoryFieldException {
    if (cellValue == null || cellValue.trim().isEmpty()) {
      logger.info("year Required");
      fileInputStream.close();
      saveNotification(user, "Import Financials", "year is required! (Ligne:" + rowNum + " cell:" + j + ")");
      throw new MandatoryFieldException();
    }
    financialClassic.setYear(Integer.parseInt(cellIntValue));
  }

  public void setFinancialStatus(int rowNum, AIUser user, String cellValue, int j, FinancialClassic financialClassic)
      throws ResultNotFoundException, NotUniqueResultException {
    List<Parameter> financialStatus = parameterRepository
        .findParameterByValueAndTypeAndActiveTrue(cellValue,
            ParameterTypeEnum.FINANCIAL_STATUS);
    if (financialStatus.isEmpty()) {
      saveNotification(user, "Import Financials", "Financial Status is required! (Ligne:" + rowNum + " cell:" + j + ")");
      throw new ResultNotFoundException();
    } else if (financialStatus.size() > 1) {
      saveNotification(user, "Import Financials", "Too many financial types found! (Ligne:" + rowNum + " cell:" + j + ")");
      throw new NotUniqueResultException();
    } else {
      financialClassic.setFinancialStatus(financialStatus.get(0));
    }
  }

  public boolean setFinancialType(int rowNum, FileInputStream fileInputStream, Logger logger, AIUser user, String cellValue, int j,
      FinancialClassic financialClassic)
      throws IOException, MandatoryFieldException, ResultNotFoundException, NotUniqueResultException {
    boolean reduced = false;
    if (cellValue == null || cellValue.trim().isEmpty()) {
      logger.info("financial Type Required");
      fileInputStream.close();
      saveNotification(user, "Import Financials", "Financial type is required! (Ligne:" + rowNum + " cell:" + j + ")");
      throw new MandatoryFieldException();
    }
    List<FinancialType> financialTypes = financialTypeRepository.findByValueAndActiveTrue(
        cellValue);
    if (financialTypes.isEmpty()) {
      saveNotification(user, "Import Financials", "Financial type does not exist! (Ligne:" + rowNum + " cell:" + j + ")");
      throw new ResultNotFoundException();
    } else if (financialTypes.size() > 1) {
      saveNotification(user, "Import Financials", "Too many financial types found! (Ligne:" + rowNum + " cell:" + j + ")");
      throw new NotUniqueResultException();
    } else {
      financialClassic.setFinancialType(financialTypes.get(0));
      if (financialTypes.get(0).isReduced()) {
        reduced = true;
      }
    }
    return reduced;
  }

  public void saveNotification(AIUser user, String Import_Financials, String rowNum) {
    Notification notification = new Notification();
    notification.setUser(user);
    notification.setDate(new Date());
    notification.setStatus(NotificationStatusEnum.ERROR);
    notification.setTitle(Import_Financials);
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
