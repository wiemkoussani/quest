package com.africinvest.erp.service.impl.grantmanagement.imports;

import com.africinvest.erp.domain.grantManagement.EconomicSectors;
import com.africinvest.erp.domain.grantManagement.FtiGrant;
import com.africinvest.erp.domain.grantManagement.Project;
import com.africinvest.erp.domain.grantManagement.UnlockRequestHistory;
import com.africinvest.erp.dto.importExcel.ImportTypeEnum;
import com.africinvest.erp.enumerations.grantmanagement.GrantStatusEnum;
import com.africinvest.erp.enumerations.grantmanagement.GrantTypeEnum;
import com.africinvest.erp.exception.GrantManagement.DuplicatedParameterException;
import com.africinvest.erp.exception.GrantManagement.GrantNotFoundException;
import com.africinvest.erp.exception.GrantManagement.ParameterNotFoundException;
import com.africinvest.erp.exception.GrantManagement.RequiredFieldEmptyException;
import com.africinvest.erp.repository.grantmanagement.EconomicSectorsRepository;
import com.africinvest.erp.service.grantmanagement.IFtiGrantService;
import com.africinvest.erp.service.grantmanagement.IImportExceptionHistoryService;
import com.africinvest.erp.service.grantmanagement.IUnlockRequestHistoryService;
import com.africinvest.erp.service.impl.importExcel.EconomicSectorsImportParameters;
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
public class EconomicSectorsImport {

  private static final int ECONOMIC_SECTORS_SHEET_INDEX = 4;
  private static final Double SECTOR_PERCENTAGE = 15.0;
  private static final Double SECTOR_MAX_AMOUNT = 1000000.0;
  public static final int HUNDRED_BASE = 100;
  private final EconomicSectorsRepository economicSectorsRepository;
  private final EconomicSectorsImportParameters economicSectorsImportParameters;
  private final FolderService folderService;
  private final IFtiGrantService ftiGrantService;
  private final IImportExceptionHistoryService importExceptionsHistoryService;
  private final IUnlockRequestHistoryService unlockRequestHistoryService;


  public FtiGrant importEconomicSectorsDetails(String filePath, GrantStatusEnum status, Project importedProject) {
    EconomicSectors generatedEconomicSectors = sheetToEconomicSectors(filePath, status);
    if (generatedEconomicSectors != null) {
      return this.calculateGeneratedEconomicSectorsGrant(generatedEconomicSectors, status, importedProject);
    }
    return null;
  }

  private EconomicSectors calculateGeneratedEconomicSectorsGrant(EconomicSectors economicSectorsGrant, GrantStatusEnum status,
      Project importedProject) {
    Double premiumToBeVerified = 0.0;
    economicSectorsGrant.setBenefitPercentage(SECTOR_PERCENTAGE);
    if (economicSectorsGrant.getInvestmentAmount() != null) {
      premiumToBeVerified = Math.min(economicSectorsGrant.getInvestmentAmount() * (SECTOR_PERCENTAGE / HUNDRED_BASE), SECTOR_MAX_AMOUNT);
      economicSectorsGrant.setPremiumToBeVerified(premiumToBeVerified);
    }
    if (status.equals(GrantStatusEnum.FIRST_UNLOCK_REQUEST) && importedProject != null) {
      economicSectorsGrant.setFirstSliceAmount(
          GrantImportUtils.calculateFirstSliceAmount(importedProject.getInvestmentProcessProgressPercentage(), premiumToBeVerified));
    } else if (status.equals(GrantStatusEnum.SECOND_UNLOCK_REQUEST) && importedProject != null) {
      economicSectorsGrant.setSecondSliceAmount(
          GrantImportUtils.calculateSecondSliceAmount(premiumToBeVerified, importedProject.getInvestmentProcessProgressPercentage(),
              economicSectorsGrant.getFirstSliceAmount()));
    }

    return economicSectorsGrant;
  }

  public EconomicSectors save(EconomicSectors grant) {
    economicSectorsRepository.findByBenefitGrantDecisionNumberAndBenefitName(grant.getBenefitGrantDecisionNumber(),
        GrantTypeEnum.ECONOMIC_SECTORS).ifPresent(existingEconomicSectors -> grant.setId(existingEconomicSectors.getId()));
    return economicSectorsRepository.save(grant);
  }

  private EconomicSectors sheetToEconomicSectors(String filePath, GrantStatusEnum status) {
    Sheet sheet = GrantImportUtils.getSheet(filePath, ECONOMIC_SECTORS_SHEET_INDEX);
    if (sheet != null) {
      return getEconomicSectorsInfosFromSheet(filePath, status);
    }
    return null;
  }

  private EconomicSectors getEconomicSectorsInfosFromSheet(String filePath, GrantStatusEnum status) {
    return setGrantField(filePath, status);
  }

  private EconomicSectors setGrantField(String filePath, GrantStatusEnum status) {

    final int CATEGORY_ROW_INDEX = 10;
    final int VALUE_CELL_INDEX = 1;
    GrantTypeEnum benefitName = ftiGrantService.getBenefitName(filePath, status);
    String benefitDecisionNumber;
    int BENEFIT_DECISION_NUMBER_ROW_INDEX = 8;
    Sheet sheet = GrantImportUtils.getSheet(filePath, ECONOMIC_SECTORS_SHEET_INDEX);
    try {
      benefitDecisionNumber = GrantImportUtils.getBenefitDecisionNumberFromSheet(filePath, status);
    } catch (RequiredFieldEmptyException r) {
      importExceptionsHistoryService.save(
          importExceptionsHistoryService.createMissingRequiredFieldException(status, BENEFIT_DECISION_NUMBER_ROW_INDEX,
              ImportTypeEnum.ECONOMIC_SECTORS, filePath));
      throw new RequiredFieldEmptyException(" Benefit Decision Number not found ");
    }

    EconomicSectors economicSectors = economicSectorsRepository.findByBenefitGrantDecisionNumberAndBenefitName(benefitDecisionNumber,
        benefitName).orElse(new EconomicSectors());
    economicSectors.setInvestmentAmount(GrantImportUtils.getInvestmentAmount(filePath));
    economicSectors.setAmount(GrantImportUtils.getRelatedGrantAmount(filePath));
    economicSectors.setBenefitName(benefitName);
    if (status.equals(GrantStatusEnum.FIRST_UNLOCK_REQUEST)) {
      economicSectors.setStatus(GrantStatusEnum.DECISION);
    } else if (status.equals(GrantStatusEnum.SECOND_UNLOCK_REQUEST)) {
      economicSectors.setStatus(GrantStatusEnum.FIRST_UNLOCK_REQUEST);
    } else {
      economicSectors.setStatus(GrantStatusEnum.DECISION);
    }
    economicSectors.setFolderName(folderService.getGrantCodeFromFolderName(status));

    Row row = sheet.getRow(CATEGORY_ROW_INDEX);
    Cell cell = row.getCell(VALUE_CELL_INDEX);
    String cellValue = GrantImportUtils.getCellValue(cell);
    try {
      economicSectors.setCategory(economicSectorsImportParameters.getCategory(cellValue));
    } catch (ParameterNotFoundException e) {
      importExceptionsHistoryService.save(
          importExceptionsHistoryService.createParameterNotFoundException(status, row.getRowNum(), ImportTypeEnum.ECONOMIC_SECTORS,
              filePath));
      throw new ParameterNotFoundException("Economic Sectors Category Parameter not Found");
    } catch (DuplicatedParameterException e) {
      importExceptionsHistoryService.save(
          importExceptionsHistoryService.createDuplicatedParameterException(status, row.getRowNum(), ImportTypeEnum.ECONOMIC_SECTORS,
              filePath));
      throw new DuplicatedParameterException("Economic Sectors Category Parameter duplicated");
    }

    if (status.equals(GrantStatusEnum.DECISION)) {
      if (economicSectors.getId() == null) {
        economicSectors.setBenefitGrantDecisionNumber(benefitDecisionNumber);
      }
      UnlockRequestHistory unlockRequestHistory = unlockRequestHistoryService.createUnlockRequestHistory(GrantStatusEnum.DECISION);
      UnlockRequestHistory savedUnlockRequestHistory = unlockRequestHistoryService.save(unlockRequestHistory);
      Set<UnlockRequestHistory> unlockRequestHistorySet = new HashSet<>();
      unlockRequestHistorySet.add(savedUnlockRequestHistory);
      economicSectors.setUnlockRequestHistory(unlockRequestHistorySet);

      if (economicSectors.getFirstRequestInitiationDays().isEmpty()) {
        Calendar calendar = Calendar.getInstance();
        Date currentDate = calendar.getTime();
        Set<Date> dates = new HashSet<>();
        dates.add(currentDate);
        economicSectors.setFirstRequestInitiationDays(dates);
      }
    }
    return economicSectors;
  }

  public EconomicSectors getExistingEconomicSectors(String benefitDecisionNumber) {
    return economicSectorsRepository.findByBenefitGrantDecisionNumberAndBenefitName(benefitDecisionNumber, GrantTypeEnum.ECONOMIC_SECTORS)
        .orElseThrow(
            () -> new GrantNotFoundException("Economic Sectors Grant not found with benefit decision number =  " + benefitDecisionNumber));
  }

  public void rollBackImportedGrant(FtiGrant importedGrant, EconomicSectors economicSectors) {
    if (economicSectors != null) {
      economicSectorsRepository.save(economicSectors);
    } else {
      economicSectorsRepository.deleteById(importedGrant.getId());
    }
  }
}
