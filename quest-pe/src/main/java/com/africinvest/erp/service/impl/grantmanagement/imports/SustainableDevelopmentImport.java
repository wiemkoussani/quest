package com.africinvest.erp.service.impl.grantmanagement.imports;

import com.africinvest.erp.domain.grantManagement.FtiGrant;
import com.africinvest.erp.domain.grantManagement.Project;
import com.africinvest.erp.domain.grantManagement.SustainableDevelopment;
import com.africinvest.erp.domain.grantManagement.UnlockRequestHistory;
import com.africinvest.erp.dto.importExcel.ImportTypeEnum;
import com.africinvest.erp.enumerations.grantmanagement.GrantStatusEnum;
import com.africinvest.erp.enumerations.grantmanagement.GrantTypeEnum;
import com.africinvest.erp.exception.GrantManagement.DuplicatedParameterException;
import com.africinvest.erp.exception.GrantManagement.GrantNotFoundException;
import com.africinvest.erp.exception.GrantManagement.ParameterNotFoundException;
import com.africinvest.erp.exception.GrantManagement.RequiredFieldEmptyException;
import com.africinvest.erp.repository.grantmanagement.SustainableDevelopmentRepository;
import com.africinvest.erp.service.grantmanagement.IFtiGrantService;
import com.africinvest.erp.service.grantmanagement.IImportExceptionHistoryService;
import com.africinvest.erp.service.grantmanagement.IUnlockRequestHistoryService;
import com.africinvest.erp.service.impl.importExcel.SustainableDevelopmentImportParameters;
import com.africinvest.utils.ImportUtils;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;
import lombok.AllArgsConstructor;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.springframework.stereotype.Component;

@SuppressWarnings("unused")
@Component
@AllArgsConstructor
public class SustainableDevelopmentImport {

  private static final int SUSTAINABLE_DEVELOPMENT_SHEET_INDEX = 6;
  private static final Double DEV_PERCENTAGE = 50.0;
  private static final Double DEV_MAX_AMOUNT = 300000.0;
  public static final int PERCENTAGE_DIVISOR = 100;
  private final SustainableDevelopmentRepository sustainableDevelopmentRepository;
  private final GrantImportUtils grantImportUtils;
  private final SustainableDevelopmentImportParameters sustainableDevelopmentImportParameters;
  private final FolderService folderService;
  private final IImportExceptionHistoryService importExceptionHistoryService;
  private final IUnlockRequestHistoryService unlockRequestHistoryService;
  private final IFtiGrantService ftiGrantService;


  public FtiGrant importSustainableDevelopmentDetails(String filePath, GrantStatusEnum status, Project importedProject) {
    SustainableDevelopment generatedSustainableDevelopment = sheetToSustainableDevelopment(filePath, status);
    if (generatedSustainableDevelopment != null) {
      return this.calculateGeneratedSustainableDevelopmentGrant(generatedSustainableDevelopment, status, importedProject);
    }
    return null;
  }

  private SustainableDevelopment calculateGeneratedSustainableDevelopmentGrant(SustainableDevelopment sustainableDevelopmentGrant,
      GrantStatusEnum status, Project importedProject) {
    Double premiumToBeVerified = 0.0;
    sustainableDevelopmentGrant.setBenefitPercentage(DEV_PERCENTAGE);
    if (sustainableDevelopmentGrant.getInvestmentAmount() != null) {
      premiumToBeVerified = Math.min(sustainableDevelopmentGrant.getInvestmentAmount() * (DEV_PERCENTAGE / PERCENTAGE_DIVISOR), DEV_MAX_AMOUNT);
      sustainableDevelopmentGrant.setPremiumToBeVerified(premiumToBeVerified);
    }
    if (status.equals(GrantStatusEnum.FIRST_UNLOCK_REQUEST) && importedProject != null) {
      sustainableDevelopmentGrant.setFirstSliceAmount(
          GrantImportUtils.calculateFirstSliceAmount(importedProject.getInvestmentProcessProgressPercentage(), premiumToBeVerified));
    } else if (status.equals(GrantStatusEnum.SECOND_UNLOCK_REQUEST) && importedProject != null) {
      sustainableDevelopmentGrant.setSecondSliceAmount(
          GrantImportUtils.calculateSecondSliceAmount(premiumToBeVerified, importedProject.getInvestmentProcessProgressPercentage(),
              sustainableDevelopmentGrant.getFirstSliceAmount()));
    }
    return sustainableDevelopmentGrant;
  }

  public SustainableDevelopment save(SustainableDevelopment grant) {
    sustainableDevelopmentRepository.findByBenefitGrantDecisionNumberAndBenefitName(grant.getBenefitGrantDecisionNumber(),
            GrantTypeEnum.SUSTAINABLE_DEVELOPMENT)
        .ifPresent(existingSustainableDevelopment -> grant.setId(existingSustainableDevelopment.getId()));
    return sustainableDevelopmentRepository.save(grant);
  }

  private SustainableDevelopment sheetToSustainableDevelopment(String filePath, GrantStatusEnum status) {
    Sheet sheet = GrantImportUtils.getSheet(filePath, SUSTAINABLE_DEVELOPMENT_SHEET_INDEX);
    if (sheet != null) {
      return getSustainableDevelopmentInfosFromSheet(filePath, status);
    }
    return null;
  }

  private SustainableDevelopment getSustainableDevelopmentInfosFromSheet(String filePath, GrantStatusEnum status) {
    return setGrantField(filePath, status);

  }

  public SustainableDevelopment setGrantField(String filePath, GrantStatusEnum status) {
    Sheet sheet = GrantImportUtils.getSheet(filePath, SUSTAINABLE_DEVELOPMENT_SHEET_INDEX);
    String benefitDecisionNumber;
    final int BENEFIT_DECISION_NUMBER_ROW_INDEX = 8;
    try {
      benefitDecisionNumber = grantImportUtils.getBenefitDecisionNumberFromSheet(filePath, status);
    } catch (RequiredFieldEmptyException r) {
      importExceptionHistoryService.save(
          importExceptionHistoryService.createMissingRequiredFieldException(status, BENEFIT_DECISION_NUMBER_ROW_INDEX,
              ImportTypeEnum.SUSTAINABLE_DEVELOPMENT, filePath));
      throw new RequiredFieldEmptyException(" Benefit Decision Number not found ");
    }
    GrantTypeEnum benefitName = ftiGrantService.getBenefitName(filePath, status);

    SustainableDevelopment sustainableDevelopment = sustainableDevelopmentRepository.findByBenefitGrantDecisionNumberAndBenefitName(
        benefitDecisionNumber, benefitName).orElse(new SustainableDevelopment());

    final int CATEGORY_ROW_INDEX = 10;
    final int INVESTMENT_AMOUNT_ROW_INDEX = 11;
    final int VALUE_CELL_INDEX = 1;

    sustainableDevelopment.setAmount(GrantImportUtils.getRelatedGrantAmount(filePath));
    sustainableDevelopment.setInvestmentAmount(GrantImportUtils.getInvestmentAmount(filePath));
    sustainableDevelopment.setBenefitName(benefitName);
    sustainableDevelopment.setFolderName(folderService.getGrantCodeFromFolderName(status));
    if (status.equals(GrantStatusEnum.FIRST_UNLOCK_REQUEST)) {
      sustainableDevelopment.setStatus(GrantStatusEnum.DECISION);
    } else if (status.equals(GrantStatusEnum.SECOND_UNLOCK_REQUEST)) {
      sustainableDevelopment.setStatus(GrantStatusEnum.FIRST_UNLOCK_REQUEST);
    } else {
      sustainableDevelopment.setStatus(GrantStatusEnum.DECISION);
    }

    Row row = sheet.getRow(CATEGORY_ROW_INDEX);
    Cell cell = row.getCell(VALUE_CELL_INDEX);
    String cellValue = ImportUtils.getCellValue(cell);
    try {
      sustainableDevelopment.setCategory(sustainableDevelopmentImportParameters.getCategory(cellValue));
    } catch (ParameterNotFoundException p) {
      importExceptionHistoryService.save(
          importExceptionHistoryService.createParameterNotFoundException(status, row.getRowNum(), ImportTypeEnum.SUSTAINABLE_DEVELOPMENT,
              filePath));
      throw new ParameterNotFoundException("Sustainable Development Parameter Category Not Found");
    } catch (DuplicatedParameterException pr) {
      importExceptionHistoryService.save(
          importExceptionHistoryService.createDuplicatedParameterException(status, row.getRowNum(), ImportTypeEnum.SUSTAINABLE_DEVELOPMENT,
              filePath));
      throw new DuplicatedParameterException("Sustainable Development Parameter Category Duplicated");
    }

    Row investmentAmountRow = sheet.getRow(INVESTMENT_AMOUNT_ROW_INDEX);
    Cell investmentAmountCell = investmentAmountRow.getCell(VALUE_CELL_INDEX);
    if (ImportUtils.getCellValue(investmentAmountCell).isEmpty()) {
      importExceptionHistoryService.save(
          importExceptionHistoryService.createMissingRequiredFieldException(status, row.getRowNum(), ImportTypeEnum.SUSTAINABLE_DEVELOPMENT,
              filePath));
      throw new RequiredFieldEmptyException("Investment Amount Field For Sustainable Development empty");
    }

    if (status.equals(GrantStatusEnum.DECISION)) {
      if (sustainableDevelopment.getId() == null) {
        sustainableDevelopment.setBenefitGrantDecisionNumber(benefitDecisionNumber);
      }
      UnlockRequestHistory unlockRequestHistory = unlockRequestHistoryService.createUnlockRequestHistory(GrantStatusEnum.DECISION);
      UnlockRequestHistory savedUnlockRequestHistory = unlockRequestHistoryService.save(unlockRequestHistory);
      Set<UnlockRequestHistory> unlockRequestHistorySet = new HashSet<>();
      unlockRequestHistorySet.add(savedUnlockRequestHistory);
      sustainableDevelopment.setUnlockRequestHistory(unlockRequestHistorySet);

      if (sustainableDevelopment.getFirstRequestInitiationDays().isEmpty()) {
        Calendar calendar = Calendar.getInstance();
        Date currentDate = calendar.getTime();
        Set<Date> dates = new HashSet<>();
        dates.add(currentDate);
        sustainableDevelopment.setFirstRequestInitiationDays(dates);
      }
    }
    return sustainableDevelopment;
  }

  public SustainableDevelopment getExistingSustainableDevelopment(String benefitDecisionNumber) {
    return sustainableDevelopmentRepository.findByBenefitGrantDecisionNumberAndBenefitName(benefitDecisionNumber,
        GrantTypeEnum.SUSTAINABLE_DEVELOPMENT).orElseThrow(() -> new GrantNotFoundException(
        "Sustainable Development Grant not found with benefit Decision Number =  " + benefitDecisionNumber));

  }

  public void rollBackImportedGrant(FtiGrant importedGrant, SustainableDevelopment sustainableDevelopment) {
    if (sustainableDevelopment != null) {
      sustainableDevelopmentRepository.save(sustainableDevelopment);
    } else {
      sustainableDevelopmentRepository.deleteById(importedGrant.getId());
    }
  }
}
