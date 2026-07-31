package com.africinvest.erp.service.impl.importExcel;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.notice.Drawdown;
import com.africinvest.erp.domain.notice.DrawdownSubType;
import com.africinvest.erp.domain.notice.DrawdownSubTypeRecord;
import com.africinvest.erp.domain.parameter.InvestorCashflowType;
import com.africinvest.erp.dto.importExcel.*;
import com.africinvest.erp.dto.notice.NoticeInvestorDto;
import com.africinvest.erp.enumerations.AllocationTypeEnum;
import com.africinvest.erp.enumerations.NoticeSubTypeEnum;
import com.africinvest.erp.exception.*;
import com.africinvest.erp.repository.parameter.InvestorCashflowTypeRepository;
import com.africinvest.erp.service.importExcel.IDynamicErrorHandling;
import com.africinvest.utils.DateUtileService;
import com.africinvest.utils.ImportUtils;
import com.africinvest.utils.constants.DateFormatConstants;
import java.io.IOException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Sheet;
import org.springframework.stereotype.Component;

@SuppressWarnings("unused")
@Component
@RequiredArgsConstructor
public class NoticeImportParameters {

  private static final ImportTypeEnum importTypeEnum = ImportTypeEnum.NOTICE;
  public static final int AMOUNT_DIVISOR = 100;
  public static final int ROW_INDEX = 3;
  private final IDynamicErrorHandling errorHandler;
  private final ImportCheckDataService importCheckDataservice;
  private final DateUtileService dateUtileService;
  private final InvestorCashflowTypeRepository investorCashflowTypeRepository;
  private final AccessRightsImportParameters accessRightsImportParameters;

  public ImportErrorInfo setError(int row, int cell, String colName, String cellValue,
      ImportTempInfo tempInfo) {
    ImportInfo importInfo = new ImportInfo(importTypeEnum, tempInfo.isDynamic(),
        tempInfo.getErrorsList(), row, cell, tempInfo.getUser());
    return ImportErrorInfo.builder()
        .importInfo(importInfo).colName(colName).cellValue(cellValue)
        .build();
  }

  public Fund getFund(Sheet sheet, int row, int cell, String colName, ImportTempInfo tempInfo)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    String cellValue = ImportUtils.getCellValue(sheet.getRow(row).getCell(cell));
    ImportErrorInfo errorInfo = this.setError(row, cell, colName, cellValue, tempInfo);
    if (cellValue == null || cellValue.trim().isEmpty()) {
      errorInfo.setErrorType(ImportErrorType.REQUIRED);
      errorHandler.handleError(errorInfo);
      return null;
    } else {
      return accessRightsImportParameters.getFund(errorInfo, true);
    }
  }

  public String getSubject(Sheet sheet, int row, int cell, String colName, ImportTempInfo tempInfo)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    String cellValue = ImportUtils.getCellValue(sheet.getRow(row).getCell(cell));
    ImportErrorInfo errorInfo = this.setError(row, cell, colName, cellValue, tempInfo);
    if (cellValue == null || cellValue.trim().isEmpty()) {
      errorInfo.setErrorType(ImportErrorType.REQUIRED);
      errorHandler.handleError(errorInfo);
      return null;
    } else {
      return cellValue;
    }
  }


  public Date getDate(Sheet sheet, int row, int cellNum, String colName, ImportTempInfo tempInfo,
      boolean required)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    Cell cell = sheet.getRow(row).getCell(cellNum);
    String cellValue = ImportUtils.getCellValue(cell);
    ImportErrorInfo errorInfo = this.setError(row, cellNum, colName, cellValue, tempInfo);
    Date date = dateUtileService.getDateValueAndHandleError(errorInfo, cell);
    if (required && date == null) {
      errorInfo.setErrorType(ImportErrorType.REQUIRED);
      errorHandler.handleError(errorInfo);
    }
    return date;
  }

  public void validateDate(Sheet sheet, int row, int cellNum, String colName,
      ImportTempInfo tempInfo, boolean exists)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    Cell cell = sheet.getRow(row).getCell(cellNum);
    String cellValue = ImportUtils.getCellValue(cell);
    ImportErrorInfo errorInfo = this.setError(row, cellNum, colName, cellValue, tempInfo);
    if (exists) {
      errorInfo.setErrorType(ImportErrorType.DUPLICATED);
      errorHandler.handleError(errorInfo);
    }
  }

  public void checkDateExistenceInFile(Date dueDate, Set<Date> dueDates, ImportTempInfo tempInfo)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    DateFormat dateFormat = new SimpleDateFormat(DateFormatConstants.DAY_MONTH_YEAR_SLASHED);
    String strDate = dueDate != null ? dateFormat.format(dueDate) : "";
    ImportErrorInfo errorInfo = this.setError(ROW_INDEX, 1, "Due Date", strDate, tempInfo);
    if (dueDates.contains(dueDate)) {
      errorInfo.setErrorType(ImportErrorType.DUPLICATED);
      errorHandler.handleError(errorInfo);
    } else {
      dueDates.add(dueDate);
    }
  }

  public NoticeSubTypeEnum getDDType(Sheet sheet, int row, int cell, String colName,
      ImportTempInfo tempInfo)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    String cellValue = ImportUtils.getCellValue(sheet.getRow(row).getCell(cell));
    ImportErrorInfo errorInfo = this.setError(row, cell, colName, cellValue, tempInfo);
    if (cellValue == null || cellValue.trim().isEmpty()) {
      errorInfo.setErrorType(ImportErrorType.REQUIRED);
      errorHandler.handleError(errorInfo);
      return null;
    } else {
      if (cellValue.trim().equals("Drawdown")) {
        return NoticeSubTypeEnum.DRAWDOWN;
      } else if (cellValue.trim().equals("Distribution")) {
        return NoticeSubTypeEnum.DISTRIBUTION;
      } else {
        errorInfo.setErrorType(ImportErrorType.NOTFOUND);
        errorHandler.handleError(errorInfo);
        return null;
      }
    }
  }

  public String getDDLabel(Cell cell, Drawdown drawdown) {
    String cellValue = ImportUtils.getCellValue(cell);
    if ((cell == null || cellValue == null) && drawdown.getType() != null) {
      if (drawdown.getType().equals(NoticeSubTypeEnum.DRAWDOWN)) {
        return ("Drawdown");
      } else {
        return ("Distribution");
      }
    } else {
      return cellValue;
    }
  }

  public InvestorCashflowType getSubTypeType(Sheet sheet, int row, int cell, String colName,
      ImportTempInfo tempInfo)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    String cellValue = ImportUtils.getCellValue(sheet.getRow(row).getCell(cell));
    ImportErrorInfo errorInfo = this.setError(row, cell, colName, cellValue, tempInfo);
    if (cellValue == null || cellValue.trim().isEmpty()) {
      errorInfo.setErrorType(ImportErrorType.REQUIRED);
      errorHandler.handleError(errorInfo);
      return null;
    } else {
      List<InvestorCashflowType> types = investorCashflowTypeRepository.findByCodeAndActiveTrue(
          cellValue);
      return importCheckDataservice.checkArraySize(errorInfo, types.size()) ? types.get(0) : null;
    }
  }

  public Company getCompany(Sheet sheet, int row, int cell, String colName, ImportTempInfo tempInfo)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    String cellValue = ImportUtils.getCellValue(sheet.getRow(row).getCell(cell));
    if (cellValue.trim().isEmpty()) {
      return null;
    } else {
      ImportErrorInfo errorInfo = this.setError(row, cell, colName, cellValue, tempInfo);
      return accessRightsImportParameters.getCompany(errorInfo, true);
    }
  }

  public Investor findInvestor(Sheet sheet, int row, List<Investor> contributors) {
    String contributorName = ImportUtils.getCellValue(sheet.getRow(row).getCell(0));
    return contributors.stream().filter(investor -> {
      String investorName = investor.getSummary().getName();
      return investorName.equals(contributorName);

    }).findFirst().orElse(null);
  }

  public double getRecordAmountPercentage(Investor investor,
      List<NoticeInvestorDto> noticeInvestorDtos) {
    NoticeInvestorDto noticeInvestor = noticeInvestorDtos.stream()
        .filter(noticeInv -> {
          String investorName = investor.getSummary().getName();
          return noticeInv.getInvestor().getInvestorEntity().getName().equals(investorName);
        })
        .findFirst().orElse(null);
    return noticeInvestor.getStats().getTotalCommitmentPortion();
  }

  public Double getRecordAmount(Sheet sheet, int row, int cell, AllocationTypeEnum allocationType,
      Double amountp, double totalAmount) {
    boolean isManually =
        allocationType != null && allocationType.equals(AllocationTypeEnum.MANUALLY);
    if (!isManually && amountp != null && totalAmount != 0) {
      return (totalAmount * amountp) / AMOUNT_DIVISOR;
    } else {
      Double cellNumberValue = ImportUtils.getNumericValue(sheet.getRow(row).getCell(cell));
      return cellNumberValue == null ? 0 : cellNumberValue;
    }
  }

  public Double getSubTypeAmount(double amount, Set<DrawdownSubTypeRecord> records) {
    if (amount != 0) {
      return amount;
    } else {
      double newAmount = 0;
      for (DrawdownSubTypeRecord subRecord : records) {
        newAmount += subRecord.getAmount();
      }
      return newAmount;
    }
  }

  public void setSubTypeLabel(DrawdownSubType subType) {
    if (subType.getLabel() == null || subType.getLabel().trim().isEmpty()) {
      if (subType.getCompany() != null) {
        subType.setLabel(subType.getCompany().getShortName());
      } else if (subType.getInvestorCashflowType() != null) {
        subType.setLabel(subType.getInvestorCashflowType().getCode());
      }
    }
  }

  public AllocationTypeEnum getAllocationType(Sheet sheet, int row, int cell) {
    String cellValue = ImportUtils.getCellValue(sheet.getRow(row).getCell(cell));
    switch (cellValue) {
      case "% of commitment" -> {
        return AllocationTypeEnum.PERCENTAGE_OF_COMMITMENT;
      }
      case "% of drawn commitment" -> {
        return AllocationTypeEnum.PERCENTAGE_OF_DRAWN_COMMITMENT;
      }
      case "% of remaining commitment" -> {
        return AllocationTypeEnum.PERCENTAGE_OF_REMAINING_COMMITMENT;
      }
      case "Manually" -> {
        return AllocationTypeEnum.MANUALLY;
      }
      default -> {
        return null;
      }
    }
  }

  public int getSubTypesNumber(Sheet sheet, int row, int cell, String colName,
      ImportTempInfo tempInfo)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    String cellValue = ImportUtils.getCellValue(sheet.getRow(row).getCell(cell));
    Double subTypes = ImportUtils.getNumericValue(sheet.getRow(row).getCell(cell));
    ImportErrorInfo errorInfo = this.setError(row, cell, colName, cellValue, tempInfo);
    if (subTypes == null) {
      errorInfo.setErrorType(ImportErrorType.REQUIRED);
      errorHandler.handleError(errorInfo);
      return 0;
    } else {
      return subTypes.intValue();
    }
  }

  public boolean isSubColumnEmpty(Sheet sheet, int col, int rowStart, int rowEnd) {
    for (int i = rowStart; i < rowEnd; i++) {
      String cellValue = ImportUtils.getCellValue(sheet.getRow(i).getCell(col));
      if (cellValue != null && !cellValue.trim().isEmpty()) {
        return false;
      }
    }
    return true;
  }
}
