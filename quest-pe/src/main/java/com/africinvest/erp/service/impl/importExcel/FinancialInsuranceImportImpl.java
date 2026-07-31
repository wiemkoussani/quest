package com.africinvest.erp.service.impl.importExcel;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.financial.FinancialInsurance;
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
import com.africinvest.erp.service.importExcel.IFinancialInsuranceImport;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.logging.Logger;
import lombok.AllArgsConstructor;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.ss.usermodel.Cell;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class FinancialInsuranceImportImpl implements IFinancialInsuranceImport {

  private final CurrencyRepository currencyRepository;
  private final ParameterRepository parameterRepository;
  private final FinancialTypeRepository financialTypeRepository;
  private final NotificationRepository notifRepository;

  @Override
  public FinancialInsurance getFinancialInsuranceFromSheet(HSSFSheet sheet, int colNumber,
      int rowNum,
      FileInputStream fileInputStream, Logger logger, AIUser user, Company company)
      throws ResultNotFoundException, NotUniqueResultException, IOException, InvalidContentException,
      MandatoryFieldException {
    String cellValue = null;
    String cellIntValue = null;
    FinancialInsurance financialInsurance = new FinancialInsurance();
    financialInsurance.setCompany(company);
    financialInsurance.setFinancialSector(company.getFinancialESGSector());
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
      setFieldValue(rowNum, fileInputStream, logger, user, colName, cellValue, j, financialInsurance, cellIntValue);
    }
    financialInsurance.setCreationDate(new Date());
    return financialInsurance;
  }

  public void setFieldValue(int rowNum, FileInputStream fileInputStream, Logger logger, AIUser user, String colName, String cellValue,
      int j,
      FinancialInsurance financialInsurance, String cellIntValue)
      throws IOException, ResultNotFoundException, NotUniqueResultException, MandatoryFieldException, InvalidContentException {
    if (colName.equalsIgnoreCase("financial Type")) {
      setFinancialType(rowNum, fileInputStream, logger, user, cellValue, j, financialInsurance);
    } else if (colName.equalsIgnoreCase("financial Status")) {
      setFinancialStatus(rowNum, user, cellValue, j, financialInsurance);
    } else if (colName.equalsIgnoreCase("consolidated")) {
      setConsolidated(rowNum, fileInputStream, logger, user, cellValue, j, financialInsurance);
    } else if (colName.equalsIgnoreCase("currency")) {
      setCurrency(rowNum, user, cellValue, j, financialInsurance);
    } else if (colName.equalsIgnoreCase("year")) {
      setYear(rowNum, fileInputStream, logger, user, cellValue, j, financialInsurance, cellIntValue);
    } else if (colName.equalsIgnoreCase("gross Premiums")) {
      financialInsurance.setGrossPremiums(parseDouble(cellValue));
    } else if (colName.equalsIgnoreCase("net Premiums")) {
      financialInsurance.setNetPremiums(parseDouble(cellValue));
    } else if (colName.equalsIgnoreCase("claims")) {
      financialInsurance.setClaims(parseDouble(cellValue));
    } else if (colName.equalsIgnoreCase("paid Claims")) {
      financialInsurance.setPaidClaims(parseDouble(cellValue));
    } else if (colName.equalsIgnoreCase("increase In Provisions For Claims")) {
      financialInsurance.setIncreaseInProvisionsForClaims(parseDouble(cellValue));
    } else if (colName.equalsIgnoreCase("distribution Fees")) {
      financialInsurance.setDistributionFees(parseDouble(cellValue));
    } else if (colName.equalsIgnoreCase("reinsurance Balance")) {
      financialInsurance.setReinsuranceBalance(parseDouble(cellValue));
    } else if (colName.equalsIgnoreCase("net Technical Margin")) {
      financialInsurance.setNetTechnicalMargin(parseDouble(cellValue));
    } else if (colName.equalsIgnoreCase("operating Costs")) {
      financialInsurance.setOperatingCosts(parseDouble(cellValue));
    } else if (colName.equalsIgnoreCase("net Financial Revenues")) {
      financialInsurance.setNetFinancialRevenues(parseDouble(cellValue));
    } else if (colName.equalsIgnoreCase("operating Income")) {
      financialInsurance.setOperatingIncome(parseDouble(cellValue));
    } else if (colName.equalsIgnoreCase("net Result")) {
      financialInsurance.setNetResult(parseDouble(cellValue));
    } else if (colName.equalsIgnoreCase("equity")) {
      financialInsurance.setEquity(parseDouble(cellValue));
    } else if (colName.equalsIgnoreCase("share Capital")) {
      financialInsurance.setShareCapital(parseDouble(cellValue));
    } else if (colName.equalsIgnoreCase("reserves")) {
      financialInsurance.setReserves(parseDouble(cellValue));
    } else if (colName.equalsIgnoreCase("placements")) {
      financialInsurance.setPlacements(parseDouble(cellValue));
    } else if (colName.equalsIgnoreCase("underwriting Liabilities")) {
      financialInsurance.setUnderwritingLiabilities(parseDouble(cellValue));
    } else if (colName.equalsIgnoreCase("roe")) {
      financialInsurance.setRoe(parseDouble(cellValue));
    } else if (colName.equalsIgnoreCase("premiums Growth")) {
      financialInsurance.setPremiumsGrowth(parseDouble(cellValue));
    } else if (colName.equalsIgnoreCase("claims To Premiums")) {
      financialInsurance.setClaimsToPremiums(parseDouble(cellValue));
    } else if (colName.equalsIgnoreCase("return On Placements")) {
      financialInsurance.setReturnOnPlacements(parseDouble(cellValue));
    } else if (colName.equalsIgnoreCase("underwriting Liabilities Coverage")) {
      financialInsurance.setUnderwritingLiabilitiesCoverage(parseDouble(cellValue));
    } else if (colName.equalsIgnoreCase("solvency Margin")) {
      financialInsurance.setSolvencyMargin(parseDouble(cellValue));
    } else if (colName.equalsIgnoreCase("ratios Distribution Fees")) {
      financialInsurance.setRatiosDistributionFees(parseDouble(cellValue));
    } else if (colName.equalsIgnoreCase("ratio Operating Costs")) {
      financialInsurance.setRatioOperatingCosts(parseDouble(cellValue));
    } else if (colName.equalsIgnoreCase("combined Ratio")) {
      financialInsurance.setCombinedRatio(parseDouble(cellValue));
    } else if (colName.equalsIgnoreCase("reinsurance Ceded")) {
      financialInsurance.setReinsuranceCeded(parseDouble(cellValue));
    } else if (colName.equalsIgnoreCase("share Of Reinsurers")) {
      financialInsurance.setShareOfReinsurers(parseDouble(cellValue));
    } else {
      saveNotification(user, "Invalid file content: Please check your file structure !!");
      throw new InvalidContentException();
    }
  }

  public Double parseDouble(String str) {
    if (str == null || str.trim().isEmpty()) {
      return null;
    }
    return Double.parseDouble(str);
  }

  public void setYear(int rowNum, FileInputStream fileInputStream, Logger logger, AIUser user, String cellValue, int j,
      FinancialInsurance financialInsurance, String cellIntValue) throws IOException, MandatoryFieldException {
    if (cellValue == null || cellValue.trim().isEmpty()) {
      logger.info("year Required");
      fileInputStream.close();
      saveNotification(user, "year is required! (Ligne:" + rowNum + " cell:" + j + ")");
      throw new MandatoryFieldException();
    }
    financialInsurance.setYear(Integer.parseInt(cellIntValue));
  }

  public void setCurrency(int rowNum, AIUser user, String cellValue, int j, FinancialInsurance financialInsurance)
      throws ResultNotFoundException, NotUniqueResultException {
    List<Currency> currencies = currencyRepository.findByNameAndActiveTrue(cellValue);
    if (currencies.isEmpty()) {
      saveNotification(user, "Currency is required! (Ligne:" + rowNum + " cell:" + j + ")");
      throw new ResultNotFoundException();
    } else if (currencies.size() > 1) {
      saveNotification(user, "Too many currencies found! (Ligne:" + rowNum + " cell:" + j + ")");
      throw new NotUniqueResultException();
    } else {
      financialInsurance.setCurrency(currencies.get(0));
    }
  }

  public void setConsolidated(int rowNum, FileInputStream fileInputStream, Logger logger, AIUser user, String cellValue, int j,
      FinancialInsurance financialInsurance) throws IOException, MandatoryFieldException {
    if (cellValue == null || cellValue.trim().isEmpty()) {
      logger.info("consolidated Required");
      fileInputStream.close();
      saveNotification(user, "Consolidation is required! (Ligne:" + rowNum + " cell:" + j + ")");
      throw new MandatoryFieldException();
    }
    if (cellValue.equalsIgnoreCase("oui")) {
      financialInsurance.setConsolidated(true);
    } else {
      financialInsurance.setConsolidated(false);
    }
  }

  public void setFinancialStatus(int rowNum, AIUser user, String cellValue, int j, FinancialInsurance financialInsurance)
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
      financialInsurance.setFinancialStatus(financialStatus.get(0));
    }
  }

  public void setFinancialType(int rowNum, FileInputStream fileInputStream, Logger logger, AIUser user, String cellValue, int j,
      FinancialInsurance financialInsurance) throws IOException, ResultNotFoundException, NotUniqueResultException {
    List<FinancialType> financialTypes = financialTypeRepository.findByValueAndActiveTrue(
        cellValue);
    if (financialTypes.isEmpty()) {
      logger.info("financial Type Required");
      fileInputStream.close();
      saveNotification(user, "Financial type is required! (Ligne:" + rowNum + " cell:" + j + ")");
      throw new ResultNotFoundException();
    } else if (financialTypes.size() > 1) {
      saveNotification(user, "Too many financial types found! (Ligne:" + rowNum + " cell:" + j + ")");
      throw new NotUniqueResultException();
    } else {
      financialInsurance.setFinancialType(financialTypes.get(0));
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

}
