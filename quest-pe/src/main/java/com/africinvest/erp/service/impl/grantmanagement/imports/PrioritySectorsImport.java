package com.africinvest.erp.service.impl.grantmanagement.imports;

import com.africinvest.erp.domain.grantManagement.FtiGrant;
import com.africinvest.erp.domain.grantManagement.PrioritySectors;
import com.africinvest.erp.domain.grantManagement.Project;
import com.africinvest.erp.domain.grantManagement.UnlockRequestHistory;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.dto.importExcel.ImportTypeEnum;
import com.africinvest.erp.enumerations.GrantSubCategoryEnum;
import com.africinvest.erp.enumerations.grantmanagement.GrantStatusEnum;
import com.africinvest.erp.enumerations.grantmanagement.GrantTypeEnum;
import com.africinvest.erp.exception.GrantManagement.DuplicatedParameterException;
import com.africinvest.erp.exception.GrantManagement.GrantNotFoundException;
import com.africinvest.erp.exception.GrantManagement.ParameterNotFoundException;
import com.africinvest.erp.exception.GrantManagement.RequiredFieldEmptyException;
import com.africinvest.erp.repository.grantmanagement.PrioritySectorsRepository;
import com.africinvest.erp.service.grantmanagement.IFtiGrantService;
import com.africinvest.erp.service.grantmanagement.IImportExceptionHistoryService;
import com.africinvest.erp.service.grantmanagement.IUnlockRequestHistoryService;
import com.africinvest.erp.service.impl.importExcel.PrioritySectorsImportParameters;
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
public class PrioritySectorsImport {

  private static final int PRIORITY_SECTORS_SHEET_INDEX = 3;
  private static final int CATEGORY_ROW_INDEX = 10;
  private static final int VALUE_CELL_INDEX = 1;
  private static final Double CATEGORY_A_PERCENTAGE = 30.0;
  private static final Double CATEGORY_B_PERCENTAGE = 15.0;
  private static final Double GRANT_MAX_AMOUNT = 1000000.0;
  public static final int PERCENTAGE_BASE = 100;

  private final GrantImportUtils grantImportUtils;
  private final PrioritySectorsRepository prioritySectorsRepository;
  private final PrioritySectorsImportParameters prioritySectorsImportParameters;
  private final FolderService folderService;
  private final GrantCalculationsUtils grantCalculationsUtils;
  private final IImportExceptionHistoryService importExceptionHistoryService;
  private final IUnlockRequestHistoryService unlockRequestHistoryService;
  private final IFtiGrantService ftiGrantService;


  public FtiGrant importPrioritySectorsDetails(String filePath, GrantStatusEnum status, Project importedProject) {
    PrioritySectors generatedPrioritySectors = sheetToPrioritySectors(filePath, status);
    if (generatedPrioritySectors != null) {
      return this.calculateGeneratedPrioritySectors(generatedPrioritySectors, status, importedProject);
    }
    return null;
  }

  private PrioritySectors calculateGeneratedPrioritySectors(PrioritySectors prioritySectorsGrant, GrantStatusEnum status,
      Project importedProject) {
    Parameter sector = importedProject == null ? null : importedProject.getSector();
    Parameter activity = importedProject == null ? null : importedProject.getActivity();
    Parameter grantCategory = this.grantCalculationsUtils.getGrantCategory(sector, activity);
    GrantSubCategoryEnum grantSubCategory = this.grantCalculationsUtils.getGrantSubCategory(grantCategory,
        prioritySectorsGrant.getInvestmentAmount());
    Double benefitPercentage = this.calculateBenefitPercentage(grantSubCategory);
    Double premiumToBeVerified = this.calculatePremiumToBeVerified(prioritySectorsGrant.getInvestmentAmount(), benefitPercentage);
    prioritySectorsGrant.setCategory(grantCategory);
    prioritySectorsGrant.setSubCategory(grantSubCategory);
    prioritySectorsGrant.setBenefitPercentage(benefitPercentage);
    prioritySectorsGrant.setPremiumToBeVerified(premiumToBeVerified);
    if (status.equals(GrantStatusEnum.FIRST_UNLOCK_REQUEST) && importedProject != null) {
      prioritySectorsGrant.setFirstSliceAmount(
          GrantImportUtils.calculateFirstSliceAmount(importedProject.getInvestmentProcessProgressPercentage(), premiumToBeVerified));
    } else if (status.equals(GrantStatusEnum.SECOND_UNLOCK_REQUEST) && importedProject != null) {
      prioritySectorsGrant.setSecondSliceAmount(
          GrantImportUtils.calculateSecondSliceAmount(premiumToBeVerified, importedProject.getInvestmentProcessProgressPercentage(),
              prioritySectorsGrant.getFirstSliceAmount()));
    }

    return prioritySectorsGrant;
  }

  private Double calculateBenefitPercentage(GrantSubCategoryEnum grantSubCategory) {
    if (grantSubCategory != null && grantSubCategory.equals(GrantSubCategoryEnum.CATEGORY_A)) {
      return CATEGORY_A_PERCENTAGE;
    } else {
      return CATEGORY_B_PERCENTAGE;
    }
  }

  private Double calculatePremiumToBeVerified(Double investmentAmount, Double benefitPercentage) {
    double premiumToBeVerified = 0;
    if (investmentAmount != null && benefitPercentage != null) {
      premiumToBeVerified = Math.min(investmentAmount * (benefitPercentage / PERCENTAGE_BASE), GRANT_MAX_AMOUNT);
    }
    return premiumToBeVerified;
  }

  public PrioritySectors save(PrioritySectors grant) {
    prioritySectorsRepository.findByBenefitGrantDecisionNumberAndBenefitName(grant.getBenefitGrantDecisionNumber(),
        GrantTypeEnum.PRIORITY_SECTORS).ifPresent(existingPrioritySectors -> grant.setId(existingPrioritySectors.getId()));
    return prioritySectorsRepository.save(grant);
  }

  private PrioritySectors sheetToPrioritySectors(String filePath, GrantStatusEnum status) {
    Sheet sheet = GrantImportUtils.getSheet(filePath, PRIORITY_SECTORS_SHEET_INDEX);
    if (sheet != null) {
      return gePrioritySectorsInfosFromSheet(filePath, status);
    }
    return null;
  }

  private PrioritySectors gePrioritySectorsInfosFromSheet(String filePath, GrantStatusEnum status) {
    return setGrantField(filePath, status);
  }

  public PrioritySectors setGrantField(String filePath, GrantStatusEnum status) {
    Sheet sheet = GrantImportUtils.getSheet(filePath, PRIORITY_SECTORS_SHEET_INDEX);
    String benefitDecisionNumber;
    final int BENEFIT_DECISION_NUMBER_ROW_INDEX = 8;
    try {
      benefitDecisionNumber = grantImportUtils.getBenefitDecisionNumberFromSheet(filePath, status);
    } catch (RequiredFieldEmptyException r) {
      importExceptionHistoryService.save(
          importExceptionHistoryService.createMissingRequiredFieldException(status, BENEFIT_DECISION_NUMBER_ROW_INDEX,
              ImportTypeEnum.PRIORITY_SECTORS, filePath));
      throw new RequiredFieldEmptyException(" Benefit Decision Number not found ");
    }
    GrantTypeEnum benefitName = ftiGrantService.getBenefitName(filePath, status);

    PrioritySectors prioritySectors = prioritySectorsRepository.findByBenefitGrantDecisionNumberAndBenefitName(benefitDecisionNumber,
        benefitName).orElse(new PrioritySectors());
    prioritySectors.setAmount(GrantImportUtils.getRelatedGrantAmount(filePath));
    prioritySectors.setInvestmentAmount(GrantImportUtils.getInvestmentAmount(filePath));
    prioritySectors.setBenefitName(benefitName);
    if (status.equals(GrantStatusEnum.FIRST_UNLOCK_REQUEST)) {
      prioritySectors.setStatus(GrantStatusEnum.DECISION);
    } else if (status.equals(GrantStatusEnum.SECOND_UNLOCK_REQUEST)) {
      prioritySectors.setStatus(GrantStatusEnum.FIRST_UNLOCK_REQUEST);
    } else {
      prioritySectors.setStatus(GrantStatusEnum.DECISION);
    }
    prioritySectors.setFolderName(folderService.getGrantCodeFromFolderName(status));

    Row row = sheet.getRow(CATEGORY_ROW_INDEX);
    Cell cell = row.getCell(VALUE_CELL_INDEX);
    String cellValue = GrantImportUtils.getCellValue(cell);
    try {
      prioritySectors.setCategory(prioritySectorsImportParameters.getCategory(cellValue));
    } catch (ParameterNotFoundException p) {
      importExceptionHistoryService.createParameterNotFoundException(status, row.getRowNum(), ImportTypeEnum.PRIORITY_SECTORS, filePath);
      throw new ParameterNotFoundException("Priority Sectors Parameter Category Not Found");
    } catch (DuplicatedParameterException pr) {
      importExceptionHistoryService.createDuplicatedParameterException(status, row.getRowNum(), ImportTypeEnum.PRIORITY_SECTORS, filePath);
      throw new DuplicatedParameterException("Priority Sectors Parameter Category Duplicated");
    }

    if (status.equals(GrantStatusEnum.DECISION)) {
      if (prioritySectors.getId() == null) {
        prioritySectors.setBenefitGrantDecisionNumber(benefitDecisionNumber);
      }
      UnlockRequestHistory unlockRequestHistory = unlockRequestHistoryService.createUnlockRequestHistory(GrantStatusEnum.DECISION);
      UnlockRequestHistory savedUnlockRequestHistory = unlockRequestHistoryService.save(unlockRequestHistory);
      Set<UnlockRequestHistory> unlockRequestHistorySet = new HashSet<>();
      unlockRequestHistorySet.add(savedUnlockRequestHistory);
      prioritySectors.setUnlockRequestHistory(unlockRequestHistorySet);

      if (prioritySectors.getFirstRequestInitiationDays().isEmpty()) {
        Calendar calendar = Calendar.getInstance();
        Date currentDate = calendar.getTime();
        Set<Date> dates = new HashSet<>();
        dates.add(currentDate);
        prioritySectors.setFirstRequestInitiationDays(dates);
      }
    }
    return prioritySectors;
  }


  public PrioritySectors getExistingPrioritySectors(String benefitDecisionNumber) {
    return prioritySectorsRepository.findByBenefitGrantDecisionNumberAndBenefitName(benefitDecisionNumber, GrantTypeEnum.PRIORITY_SECTORS)
        .orElseThrow(
            () -> new GrantNotFoundException("Priority Sectors Grant not found with benefit decision number =  " + benefitDecisionNumber));

  }

  public void rollBackImportedGrant(FtiGrant importedGrant, PrioritySectors prioritySectors) {
    if (prioritySectors != null) {
      prioritySectorsRepository.save(prioritySectors);
    } else {
      prioritySectorsRepository.deleteById(importedGrant.getId());
    }
  }
}
