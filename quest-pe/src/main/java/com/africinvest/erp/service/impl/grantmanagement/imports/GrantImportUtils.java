package com.africinvest.erp.service.impl.grantmanagement.imports;

import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.grantManagement.FinancialPlan;
import com.africinvest.erp.domain.grantManagement.FtiGrant;
import com.africinvest.erp.domain.grantManagement.InvestmentPlan;
import com.africinvest.erp.domain.grantManagement.Project;
import com.africinvest.erp.domain.parameter.Delegation;
import com.africinvest.erp.domain.parameter.OtherGovernorate;
import com.africinvest.erp.dto.grantmanagement.GrantRelatedEntities;
import com.africinvest.erp.enumerations.grantmanagement.CompanyImportFieldsEnum;
import com.africinvest.erp.enumerations.grantmanagement.GrantStatusEnum;
import com.africinvest.erp.enumerations.grantmanagement.GrantTypeEnum;
import com.africinvest.erp.enumerations.grantmanagement.ProjectFieldsEnum;
import com.africinvest.erp.exception.GrantManagement.DuplicatedParameterException;
import com.africinvest.erp.exception.GrantManagement.ParameterNotFoundException;
import com.africinvest.erp.exception.GrantManagement.RequiredFieldEmptyException;
import com.africinvest.erp.exception.GrantManagement.ValueInSheetNotFoundException;
import com.africinvest.erp.exception.SheetNotFoundException;
import com.africinvest.erp.repository.grantmanagement.FinancialPlanRepository;
import com.africinvest.erp.repository.grantmanagement.InvestmentPlanRepository;
import com.africinvest.erp.repository.parameter.OtherGovernorateRepository;
import com.africinvest.erp.service.grantmanagement.IFtiGrantService;
import com.africinvest.utils.ImportUtils;
import com.africinvest.utils.constants.DateFormatConstants;
import java.io.FileInputStream;
import java.io.IOException;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.DateTimeException;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;
import lombok.AllArgsConstructor;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@AllArgsConstructor
public class GrantImportUtils {

  public static final int GENERAL_INFOS_SHEET_INDEX = 0;
  private static final int PROMOTER_CIN_ROW_INDEX = 3;
  private static final int VALUE_CELL_INDEX = 1;
  private static final int GRANT_BENEFIT_NAME_ROW_INDEX = 22;
  private static final int GRANT_AMOUNT_ROW_INDEX = 23;
  private static final int INVESTMENT_AMOUNT_ROW_INDEX = 20;
  private static final int GOVERNORATE_ROW_INDEX = 18;
  private static final int DELEGATION_ROW_INDEX = 19;
  private static final int BENEFIT_DECISION_NUMBER_ROW_INDEX = 8;
  private static final int[] GRANT_WORKSHEET_INDICES = {1,  // REGIONAL_DEVELOPMENT
      2,  // ECONOMIC_PERFORMANCE
      3,  // PRIORITY_SECTORS
      4,  // ECONOMIC_SECTORS
      5,  // NATIONAL_INTEREST_PROJECT
      6   // SUSTAINABLE_DEVELOPMENT
  };
  private static final Logger logger = Logger.getLogger(GrantImportUtils.class.getName());
  private final GrantExcelReader excelReader;
  private final GrantCalculationsUtils grantCalculationsUtils;
  private final IFtiGrantService ftiGrantService;
  private final OtherGovernorateRepository otherGovernorateRepository;
  private final InvestmentPlanRepository investmentPlanRepository;
  private final FinancialPlanRepository financialPlanRepository;

  public static Sheet getSheet(String filePath, int sheetIndex) {
    try (FileInputStream fileInputStream = new FileInputStream(filePath); Workbook workbook = WorkbookFactory.create(fileInputStream)) {
      return workbook.getSheetAt(sheetIndex);
    } catch (IOException | InvalidFormatException e) {
      logger.log(Level.WARNING, "No Folder In this file path");
    } catch (NullPointerException e) {
      logger.log(Level.WARNING, "File Path Empty");
    }
    return null;
  }

  public static String getGrantTypeFromCell(Sheet sheet) {
    try {
      Row row = sheet.getRow(GRANT_BENEFIT_NAME_ROW_INDEX);
      Cell cell = row.getCell(VALUE_CELL_INDEX);
      return getCellValue(cell);
    } catch (RequiredFieldEmptyException sh) {
      throw new RequiredFieldEmptyException("Benefit Name not found in row = " + GRANT_BENEFIT_NAME_ROW_INDEX);
    }
  }

  public static boolean shouldSkipRow(Set<Integer> rowsToSkip, int rowIndex) {
    return rowsToSkip.contains(rowIndex);
  }

  public static Double getRelatedGrantAmount(String filePath) {
    if (filePath == null) {
      return null;
    }
    Sheet sheet = getSheet(filePath, GENERAL_INFOS_SHEET_INDEX);
    if (sheet != null) {
      try {
        Row row = sheet.getRow(GRANT_AMOUNT_ROW_INDEX);
        Cell cell = row.getCell(VALUE_CELL_INDEX);
        return ImportUtils.getNumericValue(cell);
      } catch (ValueInSheetNotFoundException vn) {
        throw new ValueInSheetNotFoundException(
            "Value grant amount not found in row index = " + GRANT_AMOUNT_ROW_INDEX + " and cell index = " + VALUE_CELL_INDEX
                + " and sheet index = " + GENERAL_INFOS_SHEET_INDEX);
      }
    }
    return null;
  }

  public static Double getInvestmentAmount(String filePath) {
    if (filePath == null) {
      return null;
    }
    Sheet sheet = getSheet(filePath, GENERAL_INFOS_SHEET_INDEX);
    if (sheet != null) {
      try {
        Row row = sheet.getRow(INVESTMENT_AMOUNT_ROW_INDEX);
        Cell cell = row.getCell(VALUE_CELL_INDEX);
        return ImportUtils.getNumericValue(cell);
      } catch (ValueInSheetNotFoundException vn) {
        throw new ValueInSheetNotFoundException(
            "Value grant amount not found in row index = " + INVESTMENT_AMOUNT_ROW_INDEX + " and cell index = " + VALUE_CELL_INDEX
                + " and sheet index = " + GENERAL_INFOS_SHEET_INDEX);
      }
    }
    return null;
  }

  public static Double getNumericValue(Cell cell) {
    if (cell == null) {
      return null;
    } else {
      CellType cellType = cell.getCellTypeEnum();
      if (cellType == CellType.NUMERIC) {
        return cell.getNumericCellValue();
      } else if (cellType == CellType.STRING) {
        try {
          return Double.parseDouble(cell.getStringCellValue().trim());
        } catch (NumberFormatException nfe) {
          throw new NumberFormatException();
        }
      } else if (cellType == CellType.FORMULA) {
        switch (cell.getCachedFormulaResultTypeEnum()) {
          case NUMERIC:
            return cell.getNumericCellValue();
          case STRING:
            try {
              return Double.parseDouble(cell.getStringCellValue().trim());
            } catch (NumberFormatException nfe) {
              throw new NumberFormatException();
            }
          default:
            System.out.println(
                "Unsupported cached formula enum !");
        }
      } else {
        throw new NumberFormatException();
      }
    }
    return null;
  }

  public static String getCellValue(Cell cell) {
    if (cell == null) {
      return "";
    } else {
      CellType cellType = cell.getCellTypeEnum();
      if (cellType == CellType.STRING) {
        return cell.getStringCellValue().trim();
      } else if (cellType == CellType.NUMERIC) {
        long longValue = (long) cell.getNumericCellValue();
        return String.valueOf(longValue);
      } else if (cellType == CellType.FORMULA) {
        switch (cell.getCachedFormulaResultTypeEnum()) {
          case NUMERIC:
            return String.valueOf(cell.getNumericCellValue());
          case STRING:
            return cell.getRichStringCellValue().getString();
          default: {
            System.out.println("Unsupported cached formula enum !");
            break;
          }
        }
      }
      return "";
    }
  }

  public static String getPromoterCinPassportFromSheet(String filePath) {
    if (filePath == null) {
      return null;
    }
    Sheet sheet = getSheet(filePath, GENERAL_INFOS_SHEET_INDEX);
    String cinPassport = null;
    if (sheet != null) {
      try {
        Row row = sheet.getRow(PROMOTER_CIN_ROW_INDEX);
        Cell cell = row.getCell(VALUE_CELL_INDEX);
        cinPassport = getCellValue(cell);
      } catch (ValueInSheetNotFoundException vn) {
        throw new ValueInSheetNotFoundException(
            "Value Cin/Passport not found in row index = " + PROMOTER_CIN_ROW_INDEX + " and cell index = " + VALUE_CELL_INDEX
                + " and sheet index = " + GENERAL_INFOS_SHEET_INDEX);
      }
    }
    return cinPassport;
  }

  public static Double calculateSecondSliceAmount(Double premiumToBeVerified, Double investmentProcessProgressPercentage,
      Double firstSliceAmount) {
    return (premiumToBeVerified * investmentProcessProgressPercentage) - firstSliceAmount;
  }

  public static Double calculateFirstSliceAmount(Double investmentProcessProgressPercentage, Double premiumToBeVerified) {
    final Double MAX_INVESTMENT_PERCENTAGE = 0.4;
    if (investmentProcessProgressPercentage >= MAX_INVESTMENT_PERCENTAGE) {
      return (premiumToBeVerified * MAX_INVESTMENT_PERCENTAGE);
    } else {
      return 0.0;
    }
  }

  public static String getBenefitDecisionNumberFromSheet(String filePath, GrantStatusEnum status) {
    Sheet sheet = getSheet(filePath, GENERAL_INFOS_SHEET_INDEX);

    if (sheet == null) {
      logger.log(Level.WARNING, "Sheet not found in index  = " + GENERAL_INFOS_SHEET_INDEX);
    } else {

      Row row = sheet.getRow(BENEFIT_DECISION_NUMBER_ROW_INDEX);
      if (row == null) {
        throw new RequiredFieldEmptyException("Benefit Decision number row not found");
      }

      Cell cell = row.getCell(VALUE_CELL_INDEX);
      String cellValue = getCellValue(cell);

      if (cellValue.isEmpty()) {
        throw new RequiredFieldEmptyException("Benefit Decision number field empty");
      }

      return cellValue;
    }
    return null;
  }

  public int getGrantTypeSheetIndex(String filePath, GrantStatusEnum status)
      throws ParameterNotFoundException, DuplicatedParameterException {
    Sheet sheet = getSheet(filePath, GENERAL_INFOS_SHEET_INDEX);
    GrantTypeEnum benefitName;
    if (sheet != null) {
      String grantType = getGrantTypeFromCell(sheet);
      try {
        benefitName = ftiGrantService.getGrantType(filePath, status);
      } catch (ParameterNotFoundException p) {
        throw new ParameterNotFoundException(" Parameter Benefit Name  not found with value = " + grantType);
      } catch (DuplicatedParameterException d) {
        throw new DuplicatedParameterException("Duplicated Parameter Benefit Name with value = " + grantType);
      }
      for (int i = 0; i < GRANT_WORKSHEET_INDICES.length; i++) {
        if (benefitName.value.equalsIgnoreCase(GrantTypeEnum.values()[i].value)) {
          return GRANT_WORKSHEET_INDICES[i];
        }
      }

      throw new SheetNotFoundException("Sheet with benefit name = " + grantType + " not found");
    }

    return 0;
  }


  public OtherGovernorate getRelatedGovernorate(String filePath) {
    Sheet sheet = getSheet(filePath, GENERAL_INFOS_SHEET_INDEX);
    if (sheet != null) {
      Row row = sheet.getRow(GOVERNORATE_ROW_INDEX);
      Cell cell = row.getCell(VALUE_CELL_INDEX);
      String cellValue = getCellValue(cell);
      List<OtherGovernorate> governorates = otherGovernorateRepository.findByNameAndActiveTrue(cellValue);
      if (governorates.size() == 1) {
        return governorates.get(0);
      } else if (governorates.isEmpty()) {
        throw new ParameterNotFoundException("Governorate Parameter Not Found");
      } else {
        throw new DuplicatedParameterException("Duplicated Parameter Governorate with value = " + cellValue);
      }
    } else {
      throw new SheetNotFoundException("Sheet not found in index  = " + GENERAL_INFOS_SHEET_INDEX);
    }
  }

  public Delegation getRelatedDelegation(String filePath) {
    Sheet sheet = getSheet(filePath, GENERAL_INFOS_SHEET_INDEX);
    OtherGovernorate governorate = getRelatedGovernorate(filePath);
    List<Delegation> delegations = new ArrayList<>();

    if (sheet != null) {
      Row row = sheet.getRow(DELEGATION_ROW_INDEX);
      Cell cell = row.getCell(VALUE_CELL_INDEX);
      String cellValue = getCellValue(cell);
      if (governorate != null && !governorate.getDelegations().isEmpty()) {
        delegations = governorate.getDelegations().stream().filter(delegation -> delegation.getName().equalsIgnoreCase(cellValue)).toList();
      }
      if (delegations.size() == 1) {
        return delegations.get(0);
      } else if (delegations.isEmpty()) {
        throw new ParameterNotFoundException(" Parameter Delegation Not found");
      } else {
        throw new DuplicatedParameterException("Parameter Delegation Duplicated");
      }
    } else {
      throw new SheetNotFoundException("Sheet not found in index  = " + GENERAL_INFOS_SHEET_INDEX);
    }
  }

  public InvestmentPlan generateInvestmentPlan(String filePath, GrantStatusEnum status) {
    return excelReader.readGrantInvestmentPlanFromExcel(filePath, status);
  }

  public InvestmentPlan saveInvestmentPlan(InvestmentPlan investmentPlan) {
    return Optional.ofNullable(investmentPlan).map(investmentPlanRepository::save).orElse(null);
  }

  public FinancialPlan generateFinancialPlan(String filePath, GrantStatusEnum status) {
    return excelReader.readGrantFinancialPlanFromExcel(filePath, status);
  }

  public FinancialPlan saveFinancialPlan(FinancialPlan financialPlan) {
    return Optional.ofNullable(financialPlan).map(financialPlanRepository::save).orElse(null);
  }

  public void setGrantSavedFields(FtiGrant importedGrant, GrantRelatedEntities grantRelatedEntities, GrantStatusEnum status) {
    importedGrant.setInvestmentPlan(grantRelatedEntities.getInvestmentPlan());
    importedGrant.setFinancialPlan(grantRelatedEntities.getFinancialPlan());
    importedGrant.setPromoter(grantRelatedEntities.getPromoter());
    Project project = grantCalculationsUtils.calculateInvestmentProcessProgressPercentageCalculated(grantRelatedEntities);
    importedGrant.setProject(project);
    this.setDocumentsStatus(grantRelatedEntities.getDocuments(), status);
    if (importedGrant.getDocuments() != null) {
      if (importedGrant.getDocuments().isEmpty()) {
        importedGrant.setDocuments(grantRelatedEntities.getDocuments());
      } else {
        importedGrant.getDocuments().addAll(grantRelatedEntities.getDocuments());
      }
    }
  }

  @Transactional
  public void deleteInvestmentPlan(InvestmentPlan savedInvestmentPlan, InvestmentPlan oldInvestmentPlan) {
    if (oldInvestmentPlan != null) {
      investmentPlanRepository.save(oldInvestmentPlan);
    } else if (savedInvestmentPlan != null) {
      investmentPlanRepository.deleteById(savedInvestmentPlan.getId());
    }

  }

  @Transactional
  public void deleteSavedFinancialPlan(FinancialPlan savedFinancialPlan, FinancialPlan oldFinancialPlan) {
    if (oldFinancialPlan != null) {
      financialPlanRepository.save(oldFinancialPlan);
    } else if (savedFinancialPlan != null) {
      financialPlanRepository.deleteById(savedFinancialPlan.getId());
    }

  }

  public Date getDateValue(Cell cell) {
    Date date = null;
    DateFormat formatter = new SimpleDateFormat(DateFormatConstants.DAY_MONTH_YEAR_SLASHED);
    formatter.setTimeZone(TimeZone.getDefault());
    if (cell == null) {
      return null;
    }
    if (cell.getCellTypeEnum().equals(CellType.NUMERIC) && DateUtil.isCellDateFormatted(cell)) {
      date = cell.getDateCellValue();
    } else if (cell.getCellTypeEnum().equals(CellType.STRING)) {
      try {
        String stringDate = cell.getStringCellValue();
        if (stringDate.length() == 8 && stringDate.charAt(2) == '/' && stringDate.charAt(5) == '/') {
          stringDate = stringDate.substring(0, 6) + "20" + stringDate.substring(6);
        }
        date = formatter.parse(stringDate);
      } catch (ParseException e) {
        throw new DateTimeException("could not parse date");
      }
    }
    return date;
  }

  public void setDocumentsStatus(List<Document> documents, GrantStatusEnum status) {
    documents.forEach(document -> document.setFtiGrantStatus(status));
  }

  public String getCompanyUniqueIdentifierFromSheet(String filePath) {
    Sheet sheet = GrantImportUtils.getSheet(filePath, GENERAL_INFOS_SHEET_INDEX);
    Row row = sheet.getRow(CompanyImportFieldsEnum.UNIQUE_IDENTIFIER.getValue());
    Cell cell = row.getCell(VALUE_CELL_INDEX);
    return ImportUtils.getCellValue(cell);
  }

  public String getProjectDeclarationDepositCertificateNumberFromSheet(String filePath) {
    final int DECLARATION_DEPOSIT_CERTIFICATE_NUMBER_ROW_INDEX = ProjectFieldsEnum.DECLARATION_DEPOSIT_CERTIFICATE_NUMBER.getValue();
    if (filePath == null) {
      return null;
    }
    Sheet sheet = getSheet(filePath, GENERAL_INFOS_SHEET_INDEX);
    String declartionDepositCertificateNumber = null;
    if (sheet != null) {
      try {
        Row row = sheet.getRow(DECLARATION_DEPOSIT_CERTIFICATE_NUMBER_ROW_INDEX);
        Cell cell = row.getCell(VALUE_CELL_INDEX);
        declartionDepositCertificateNumber = getCellValue(cell);
      } catch (ValueInSheetNotFoundException vn) {
        throw new ValueInSheetNotFoundException(
            "Value Declartion Deposit Certificate Number not found in row index = " + DECLARATION_DEPOSIT_CERTIFICATE_NUMBER_ROW_INDEX
                + " and cell index = " + VALUE_CELL_INDEX + " and sheet index = " + GENERAL_INFOS_SHEET_INDEX);
      }
    }
    return declartionDepositCertificateNumber;
  }

  public int getGrantWorksheetIndexByGrantType(String filePath, GrantStatusEnum status)
      throws ParameterNotFoundException, DuplicatedParameterException {
    Sheet sheet = GrantImportUtils.getSheet(filePath, GENERAL_INFOS_SHEET_INDEX);
    if (sheet != null) {
      return this.getGrantTypeSheetIndex(filePath, status);
    }
    return -1;
  }

}
