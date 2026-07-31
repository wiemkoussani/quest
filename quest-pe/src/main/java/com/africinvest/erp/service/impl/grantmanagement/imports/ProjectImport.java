package com.africinvest.erp.service.impl.grantmanagement.imports;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.grantManagement.Project;
import com.africinvest.erp.dto.importExcel.ImportTypeEnum;
import com.africinvest.erp.enumerations.grantmanagement.GrantStatusEnum;
import com.africinvest.erp.enumerations.grantmanagement.ProjectFieldsEnum;
import com.africinvest.erp.exception.GrantManagement.DateValueNotAcceptedException;
import com.africinvest.erp.exception.GrantManagement.DuplicatedParameterException;
import com.africinvest.erp.exception.GrantManagement.ParameterNotFoundException;
import com.africinvest.erp.exception.GrantManagement.RequiredFieldEmptyException;
import com.africinvest.erp.exception.SheetNotFoundException;
import com.africinvest.erp.repository.grantmanagement.ProjectRepository;
import com.africinvest.erp.service.grantmanagement.IImportExceptionHistoryService;
import com.africinvest.erp.service.impl.importExcel.ProjectImportParameters;
import com.africinvest.utils.ImportUtils;
import com.africinvest.utils.constants.DateFormatConstants;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.DateTimeException;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;
import lombok.AllArgsConstructor;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@SuppressWarnings("unused")
@Service
@AllArgsConstructor
public class ProjectImport {

  private static final int PROJECT_SHEET_INDEX = 0;
  private static final int VALUE_CELL_INDEX = 1;
  private static final int FIRST_ROW_INDEX = 7;
  private static final int LAST_ROW_INDEX = 25;


  private static final Set<Integer> INDEXES_TO_SKIP = new HashSet<>(Arrays.asList(8, 10, 11, 15, 16, 17, 22));
  public static final Set<Integer> OPTIONAL_FIELDS_INDEXES = new HashSet<>(List.of(16, 25));

  private static final Logger logger = Logger.getLogger(ProjectImport.class.getName());
  private final GrantImportUtils grantImportUtils;
  private final IImportExceptionHistoryService importExceptionHistoryService;
  private final ProjectRepository projectRepository;
  private final ProjectImportParameters projectImportParameters;
  private final IImportExceptionHistoryService importExceptionsHistoryService;

  @Transactional
  public Project importProject(String filePath, GrantStatusEnum status) {
    return this.sheetToProject(filePath, status);
  }

  public Project saveProject(Project generatedProject, Company savedCompany, Contact savedPromoter) {
    if (generatedProject != null) {
      this.setProjectCompanyAndPromoter(generatedProject, savedCompany, savedPromoter);
      Optional<Project> existingProject = isExistProject(generatedProject.getDeclarationDepositCertificateNumber());
      if (existingProject.isEmpty()) {
        return projectRepository.save(generatedProject);
      } else {
        return updateProject(generatedProject, existingProject);
      }
    } else {
      return null;
    }
  }

  private Project updateProject(Project generatedProject, Optional<Project> existingProject) {
    if (existingProject.isPresent()) {
      generatedProject.setId(existingProject.get().getId());
      return projectRepository.save(generatedProject);
    }
    return null;
  }

  private Optional<Project> isExistProject(String declarationDepositCertificateNumber) {
    return projectRepository.findByDeclarationDepositCertificateNumber(declarationDepositCertificateNumber);
  }

  private Project sheetToProject(String filePath, GrantStatusEnum status) {
    Sheet sheet = GrantImportUtils.getSheet(filePath, PROJECT_SHEET_INDEX);
    if (sheet != null) {
      return getProjectInfosFromSheet(filePath, sheet, status);
    }
    return null;
  }

  private Project getProjectInfosFromSheet(String filePath, Sheet sheet, GrantStatusEnum status) {
    Project project = new Project();
    if (!ImportUtils.isSheetEmpty(sheet)) {
      for (int currentRow = FIRST_ROW_INDEX; currentRow <= LAST_ROW_INDEX; currentRow++) {
        if (GrantImportUtils.shouldSkipRow(INDEXES_TO_SKIP, currentRow)) {
          continue;
        }
        Row row = sheet.getRow(currentRow);
        if (!ImportUtils.isRowEmpty(row)) {
          boolean isRequired = this.isRequiredField(currentRow, status);
          this.setProjectField(filePath, sheet, currentRow, project, isRequired, status);
        }
      }
    }
    return project;
  }

  private boolean isRequiredField(int currentRow, GrantStatusEnum status) {
    Set<Integer> optionalFieldsIndexes = new HashSet<>();
    if (status.equals(GrantStatusEnum.DECISION)) {
      optionalFieldsIndexes = OPTIONAL_FIELDS_INDEXES;
    }
    return !optionalFieldsIndexes.contains(currentRow);
  }

  private void setProjectField(String filePath, Sheet sheet, int currentRow, Project project, boolean isRequiredField,
      GrantStatusEnum status) {
    Row row = sheet.getRow(currentRow);
    Cell cell = row.getCell(VALUE_CELL_INDEX);
    String cellValue = GrantImportUtils.getCellValue(cell);

    if (isRequiredField && cellValue.trim().isEmpty()) {
      importExceptionHistoryService.save(
          importExceptionHistoryService.createMissingRequiredFieldException(status, row.getRowNum(), ImportTypeEnum.PROJECT, filePath));
      throw new RequiredFieldEmptyException("Required field for project details empty in row " + currentRow);
    } else if (!cellValue.trim().isEmpty()) {
      try {
        if (row.getRowNum() == ProjectFieldsEnum.DECLARATION_DEPOSIT_CERTIFICATE_NUMBER.getValue()) {
          project.setDeclarationDepositCertificateNumber(cellValue);
        } else if (row.getRowNum() == ProjectFieldsEnum.NATURE_OF_INVESTMENT.getValue()) {
          project.setNatureOfInvestment(projectImportParameters.getNatureOfInvestmentType(cellValue));
        } else if (row.getRowNum() == ProjectFieldsEnum.SECTOR.getValue()) {
          project.setSector(projectImportParameters.getSectorType(cellValue));
        } else if (row.getRowNum() == ProjectFieldsEnum.ACTIVITY.getValue()) {
          project.setActivity(projectImportParameters.getActivityType(cellValue));
        } else if (row.getRowNum() == ProjectFieldsEnum.GOVERNORATE.getValue()) {
          project.setGovernorate(grantImportUtils.getRelatedGovernorate(filePath));
        } else if (row.getRowNum() == ProjectFieldsEnum.DELEGATION.getValue()) {
          project.setDelegation(grantImportUtils.getRelatedDelegation(filePath));
        } else if (row.getRowNum() == ProjectFieldsEnum.APPROVED_INVESTMENT_COST.getValue()) {
          Double approvedInvestmentCost = GrantImportUtils.getNumericValue(cell);
          project.setApprovedInvestmentCost(approvedInvestmentCost);
        } else if (row.getRowNum() == ProjectFieldsEnum.OCCUPATIONS_NUMBER.getValue()) {
          Double occupationsNumber = GrantImportUtils.getNumericValue(cell);
          project.setOccupationsNumber(occupationsNumber);
        } else if (row.getRowNum() == ProjectFieldsEnum.GRANT_AMOUNT.getValue()) {
          Double grantAmount = GrantImportUtils.getNumericValue(cell);
          project.setGrantAmount(grantAmount);
        } else if (row.getRowNum() == ProjectFieldsEnum.ACTIVITY_START_DATE.getValue()) {
          Date activityStartDate = grantImportUtils.getDateValue(cell);
          validateActivityStartDate(activityStartDate, status, row.getRowNum(), ImportTypeEnum.COMPANY, filePath);
          project.setActivityStartDate(activityStartDate);
        } else if (row.getRowNum() == ProjectFieldsEnum.INVESTMENT_PROCESS_PROGRESS_PERCENTAGE.getValue()) {
          Double investmentProcessProgressPercentage = GrantImportUtils.getNumericValue(cell);
          project.setInvestmentProcessProgressPercentage(investmentProcessProgressPercentage);
        }
      } catch (ParameterNotFoundException pr) {
        importExceptionHistoryService.save(
            importExceptionHistoryService.createParameterNotFoundException(status, row.getRowNum(), ImportTypeEnum.PROJECT, filePath));
        throw new ParameterNotFoundException("Project Parameter Not Found");
      } catch (DuplicatedParameterException dp) {
        importExceptionHistoryService.save(
            importExceptionHistoryService.createDuplicatedParameterException(status, row.getRowNum(), ImportTypeEnum.PROJECT, filePath));
        throw new DuplicatedParameterException("Project Parameter Duplicated");
      } catch (NumberFormatException nfe) {
        importExceptionHistoryService.save(
            importExceptionHistoryService.createDataFormatException(status, row.getRowNum(), "Number", ImportTypeEnum.PROJECT, filePath));
        throw new NumberFormatException("Number Value expected at row " + row.getRowNum());
      } catch (DateTimeException e) {
        importExceptionHistoryService.save(
            importExceptionHistoryService.createDataFormatException(status, row.getRowNum(), "Date", ImportTypeEnum.PROJECT, filePath));
        throw new DateTimeException("Date Value expected at row " + row.getRowNum());
      }
    }
  }

  public void validateActivityStartDate(Date activityStartDate, GrantStatusEnum status, int field, ImportTypeEnum relatedEntity,
      String filePath) {
    SimpleDateFormat dateFormat = new SimpleDateFormat(DateFormatConstants.DAY_MONTH_YEAR_SLASHED);
    String formattedDate = dateFormat.format(new Date());
    try {
      Date currentDate = dateFormat.parse(formattedDate);
      int comparisonResult = activityStartDate.compareTo(currentDate);
      if (comparisonResult < 0) {
        logger.log(Level.INFO, "Activity start date : " + activityStartDate + " is before current date : " + currentDate);
      } else {
        logger.log(Level.INFO, "Activity start date : " + activityStartDate + " is after current date :" + currentDate);
        importExceptionsHistoryService.save(
            importExceptionsHistoryService.createDateFieldValueException(status, field, activityStartDate, relatedEntity, filePath));
        throw new DateValueNotAcceptedException("Activity start date is after current date");
      }
    } catch (ParseException e) {
      throw new RuntimeException(e);
    }
  }

  public void deleteImportedProject(Project importedProject, Project oldProject) {
    if (oldProject != null) {
      projectRepository.save(oldProject);
    } else if (importedProject != null) {
      projectRepository.delete(importedProject.getId());
    }
  }

  public Optional<Project> getExistingProjectIfExist(String filePath) {
    try {
      Sheet sheet = GrantImportUtils.getSheet(filePath, PROJECT_SHEET_INDEX);
      Row row = sheet.getRow(ProjectFieldsEnum.DECLARATION_DEPOSIT_CERTIFICATE_NUMBER.getValue());
      Cell cell = row.getCell(VALUE_CELL_INDEX);
      return isExistProject(ImportUtils.getCellValue(cell));
    } catch (SheetNotFoundException sh) {
      throw new SheetNotFoundException("Sheet with index " + PROJECT_SHEET_INDEX + "not found");
    }
  }

  private void setProjectCompanyAndPromoter(Project generatedProject, Company savedCompany, Contact savedPromoter) {
    if (savedPromoter != null) {
      generatedProject.setPromoter(savedPromoter);
    }
    if (savedCompany != null) {
      generatedProject.setCompany(savedCompany);
    }
  }
}
