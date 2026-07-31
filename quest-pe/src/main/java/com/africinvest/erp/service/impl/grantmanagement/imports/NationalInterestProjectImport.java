package com.africinvest.erp.service.impl.grantmanagement.imports;

import com.africinvest.erp.domain.grantManagement.FtiGrant;
import com.africinvest.erp.domain.grantManagement.NationalInterestProject;
import com.africinvest.erp.domain.grantManagement.UnlockRequestHistory;
import com.africinvest.erp.dto.importExcel.ImportTypeEnum;
import com.africinvest.erp.enumerations.grantmanagement.GrantStatusEnum;
import com.africinvest.erp.enumerations.grantmanagement.GrantTypeEnum;
import com.africinvest.erp.exception.GrantManagement.DuplicatedParameterException;
import com.africinvest.erp.exception.GrantManagement.GrantNotFoundException;
import com.africinvest.erp.exception.GrantManagement.ParameterNotFoundException;
import com.africinvest.erp.exception.GrantManagement.RequiredFieldEmptyException;
import com.africinvest.erp.repository.grantmanagement.NationalInterestProjectRepository;
import com.africinvest.erp.service.grantmanagement.IFtiGrantService;
import com.africinvest.erp.service.grantmanagement.IImportExceptionHistoryService;
import com.africinvest.erp.service.grantmanagement.IUnlockRequestHistoryService;
import com.africinvest.erp.service.impl.importExcel.NationalInterestProjectImportParameters;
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
public class NationalInterestProjectImport {

  private static final int NATIONAL_INTEREST_PROJECT_SHEET_INDEX = 5;
  private final NationalInterestProjectRepository nationalInterestProjectRepository;
  private final NationalInterestProjectImportParameters nationalInterestProjectImportParameters;
  private final FolderService folderService;
  private final IFtiGrantService ftiGrantService;
  private final IImportExceptionHistoryService importExceptionHistoryService;
  private final IUnlockRequestHistoryService unlockRequestHistoryService;


  public FtiGrant importNationalInterestProjectDetails(String filePath, GrantStatusEnum status) {
    return sheetToNationalInterestProject(filePath, status);
  }

  public NationalInterestProject save(NationalInterestProject grant) {
    nationalInterestProjectRepository.findByBenefitGrantDecisionNumberAndBenefitName(grant.getBenefitGrantDecisionNumber(),
            GrantTypeEnum.NATIONAL_INTEREST_PROJECT)
        .ifPresent(existingNationalInterestProject -> grant.setId(existingNationalInterestProject.getId()));
    return nationalInterestProjectRepository.save(grant);
  }

  private NationalInterestProject sheetToNationalInterestProject(String filePath, GrantStatusEnum status) {
    Sheet sheet = GrantImportUtils.getSheet(filePath, NATIONAL_INTEREST_PROJECT_SHEET_INDEX);
    if (sheet != null) {
      return getNationalInterestProjectInfosFromSheet(filePath, status);
    }
    return null;
  }

  private NationalInterestProject getNationalInterestProjectInfosFromSheet(String filePath, GrantStatusEnum status) {
    return setGrantField(filePath, status);
  }

  public NationalInterestProject setGrantField(String filePath, GrantStatusEnum status) {
    Sheet sheet = GrantImportUtils.getSheet(filePath, NATIONAL_INTEREST_PROJECT_SHEET_INDEX);
    String benefitDecisionNumber;
    final int BENEFIT_DECISION_NUMBER_ROW_INDEX = 8;
    try {
      benefitDecisionNumber = GrantImportUtils.getBenefitDecisionNumberFromSheet(filePath, status);
    } catch (RequiredFieldEmptyException r) {
      importExceptionHistoryService.save(
          importExceptionHistoryService.createMissingRequiredFieldException(status, BENEFIT_DECISION_NUMBER_ROW_INDEX,
              ImportTypeEnum.NATIONAL_INTEREST_PROJECT, filePath));
      throw new RequiredFieldEmptyException(" Benefit Decision Number not found ");
    }
    GrantTypeEnum benefitName = ftiGrantService.getBenefitName(filePath, status);

    final int CATEGORY_ROW_INDEX = 10;
    final int DECREE_REFERENCES_ROW_INDEX = 11;
    final int VALUE_CELL_INDEX = 1;

    NationalInterestProject nationalInterestProject = nationalInterestProjectRepository.findByBenefitGrantDecisionNumberAndBenefitName(
        benefitDecisionNumber, benefitName).orElse(new NationalInterestProject());

    nationalInterestProject.setBenefitName(GrantTypeEnum.NATIONAL_INTEREST_PROJECT);

    Row row = sheet.getRow(CATEGORY_ROW_INDEX);
    Cell cell = row.getCell(VALUE_CELL_INDEX);
    String cellValue = GrantImportUtils.getCellValue(cell);
    try {
      nationalInterestProject.setCategory(nationalInterestProjectImportParameters.getCategory(cellValue));
    } catch (ParameterNotFoundException e) {
      importExceptionHistoryService.save(
          importExceptionHistoryService.createParameterNotFoundException(status, row.getRowNum(), ImportTypeEnum.NATIONAL_INTEREST_PROJECT,
              filePath));
      throw new ParameterNotFoundException("National Interest Project Category Not Found");
    } catch (DuplicatedParameterException e) {
      importExceptionHistoryService.save(importExceptionHistoryService.createDuplicatedParameterException(status, row.getRowNum(),
          ImportTypeEnum.NATIONAL_INTEREST_PROJECT, filePath));
      throw new DuplicatedParameterException("National Interest Project Category Duplicated");
    }
    Row decReferenceRow = sheet.getRow(DECREE_REFERENCES_ROW_INDEX);
    Cell decReferenceCell = decReferenceRow.getCell(VALUE_CELL_INDEX);
    String decReferenceCellValue = GrantImportUtils.getCellValue(decReferenceCell);
    if (decReferenceCellValue.isEmpty()) {
      importExceptionHistoryService.save(importExceptionHistoryService.createMissingRequiredFieldException(status, row.getRowNum(),
          ImportTypeEnum.NATIONAL_INTEREST_PROJECT, filePath));
      throw new RequiredFieldEmptyException("Decree References Required field Empty");
    } else {
      nationalInterestProject.setDecreeReferences(decReferenceCellValue);
    }

    if (status.equals(GrantStatusEnum.FIRST_UNLOCK_REQUEST)) {
      nationalInterestProject.setStatus(GrantStatusEnum.DECISION);
    } else if (status.equals(GrantStatusEnum.SECOND_UNLOCK_REQUEST)) {
      nationalInterestProject.setStatus(GrantStatusEnum.FIRST_UNLOCK_REQUEST);
    } else {
      nationalInterestProject.setStatus(GrantStatusEnum.DECISION);
    }
    nationalInterestProject.setAmount(GrantImportUtils.getRelatedGrantAmount(filePath));
    nationalInterestProject.setFolderName(folderService.getGrantCodeFromFolderName(status));
    nationalInterestProject.setBenefitName(benefitName);

    if (status.equals(GrantStatusEnum.DECISION)) {
      if (nationalInterestProject.getId() == null) {
        nationalInterestProject.setBenefitGrantDecisionNumber(benefitDecisionNumber);
      }
      UnlockRequestHistory unlockRequestHistory = unlockRequestHistoryService.createUnlockRequestHistory(GrantStatusEnum.DECISION);
      UnlockRequestHistory savedUnlockRequestHistory = unlockRequestHistoryService.save(unlockRequestHistory);
      Set<UnlockRequestHistory> unlockRequestHistorySet = new HashSet<>();
      unlockRequestHistorySet.add(savedUnlockRequestHistory);
      nationalInterestProject.setUnlockRequestHistory(unlockRequestHistorySet);

      if (nationalInterestProject.getFirstRequestInitiationDays().isEmpty()) {
        Calendar calendar = Calendar.getInstance();
        Date currentDate = calendar.getTime();
        Set<Date> dates = new HashSet<>();
        dates.add(currentDate);
        nationalInterestProject.setFirstRequestInitiationDays(dates);
      }
    }
    return nationalInterestProject;
  }

  public NationalInterestProject getExistingNationalInterestProject(String benefitDecisionNumber) {
    return nationalInterestProjectRepository.findByBenefitGrantDecisionNumberAndBenefitName(benefitDecisionNumber,
        GrantTypeEnum.NATIONAL_INTEREST_PROJECT).orElseThrow(() -> new GrantNotFoundException(
        "National Interest Project Grant not found with benefit decision number id =  " + benefitDecisionNumber));

  }

  public void rollBackImportedGrant(FtiGrant importedGrant, NationalInterestProject nationalInterestProject) {
    if (nationalInterestProject != null) {
      nationalInterestProjectRepository.save(nationalInterestProject);
    } else {
      nationalInterestProjectRepository.deleteById(importedGrant.getId());
    }
  }
}
