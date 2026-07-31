package com.africinvest.erp.service.impl.grantmanagement.imports;

import com.africinvest.erp.domain.grantManagement.EconomicPerformance;
import com.africinvest.erp.domain.grantManagement.FtiGrant;
import com.africinvest.erp.domain.grantManagement.Project;
import com.africinvest.erp.domain.grantManagement.UnlockRequestHistory;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.dto.importExcel.ImportTypeEnum;
import com.africinvest.erp.enumerations.GrantSubCategoryEnum;
import com.africinvest.erp.enumerations.grantmanagement.EconomicPerformanceFieldsEnum;
import com.africinvest.erp.enumerations.grantmanagement.GrantStatusEnum;
import com.africinvest.erp.enumerations.grantmanagement.GrantTypeEnum;
import com.africinvest.erp.exception.GrantManagement.DuplicatedParameterException;
import com.africinvest.erp.exception.GrantManagement.GrantNotFoundException;
import com.africinvest.erp.exception.GrantManagement.ParameterNotFoundException;
import com.africinvest.erp.exception.GrantManagement.RequiredFieldEmptyException;
import com.africinvest.erp.repository.grantmanagement.EconomicPerformanceRepository;
import com.africinvest.erp.service.grantmanagement.IFtiGrantService;
import com.africinvest.erp.service.grantmanagement.IImportExceptionHistoryService;
import com.africinvest.erp.service.grantmanagement.IUnlockRequestHistoryService;
import com.africinvest.erp.service.impl.importExcel.EconomicPerformanceImportParameters;
import com.africinvest.utils.ImportUtils;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;
import lombok.AllArgsConstructor;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
@SuppressWarnings("unused")
public class EconomicPerformanceImport {

  private static final int ECONOMIC_PERFORMANCE_SHEET_INDEX = 2;
  private static final int FIRST_ROW_INDEX = 10;
  private static final int LAST_ROW_INDEX = 13;
  private static final int VALUE_CELL_INDEX = 1;

  private final EconomicPerformanceRepository economicPerformanceRepository;
  private final EconomicPerformanceImportParameters economicPerformanceImportParameters;
  private final IFtiGrantService ftiGrantService;
  private final FolderService folderService;
  private final GrantCalculationsUtils grantCalculationsUtils;
  private final IImportExceptionHistoryService iImportExceptionHistoryService;
  private final IUnlockRequestHistoryService unlockRequestHistoryService;

  public FtiGrant importEconomicPerformanceDetails(String filePath, GrantStatusEnum status, Project imortedProject)
      throws InterruptedException {
    EconomicPerformance generatedEconomicPerformance = sheetToEconomicPerformance(filePath, status);
    if (generatedEconomicPerformance != null) {
      return this.calculateGeneratedEconomicPerformanceGrant(generatedEconomicPerformance, status, imortedProject);
    }
    return null;
  }

  private EconomicPerformance calculateGeneratedEconomicPerformanceGrant(EconomicPerformance economicPerformanceGrant,
      GrantStatusEnum status, Project importedProject) throws InterruptedException {
    Parameter sector = importedProject == null ? null : importedProject.getSector();
    Parameter activity = importedProject == null ? null : importedProject.getActivity();
    Parameter companyType =
        importedProject == null ? null : importedProject.getCompany() == null ? null : importedProject.getCompany().getLegalForm();
    Parameter grantCategory = this.grantCalculationsUtils.getGrantCategory(sector, activity);
    GrantSubCategoryEnum grantSubCategory = this.grantCalculationsUtils.getGrantSubCategory(grantCategory,
        economicPerformanceGrant.getInvestmentAmount());
    Double benefitPercentage = this.calculateBenefitPercentage(economicPerformanceGrant.getType(), companyType, grantCategory,
        grantSubCategory);
    Double premiumToBeVerified = this.calculatePremiumToBeVerified(economicPerformanceGrant.getType(),
        economicPerformanceGrant.getInvestmentAmount(), benefitPercentage);
    economicPerformanceGrant.setCategory(grantCategory);
    economicPerformanceGrant.setSubCategory(grantSubCategory);
    economicPerformanceGrant.setBenefitPercentage(benefitPercentage);
    economicPerformanceGrant.setPremiumToBeVerified(premiumToBeVerified);
    if (status.equals(GrantStatusEnum.FIRST_UNLOCK_REQUEST) && importedProject != null) {
      economicPerformanceGrant.setFirstSliceAmount(
          GrantImportUtils.calculateFirstSliceAmount(importedProject.getInvestmentProcessProgressPercentage(), premiumToBeVerified));
    } else if (status.equals(GrantStatusEnum.SECOND_UNLOCK_REQUEST) && importedProject != null) {
      economicPerformanceGrant.setSecondSliceAmount(
          GrantImportUtils.calculateSecondSliceAmount(premiumToBeVerified, importedProject.getInvestmentProcessProgressPercentage(),
              economicPerformanceGrant.getFirstSliceAmount()));
    }

    return economicPerformanceGrant;
  }


  private Double calculateBenefitPercentage(Parameter type, Parameter companyType, Parameter category, GrantSubCategoryEnum subCategory) {
    double benefitPercentage = 0;
    String typeValue = type != null && type.getValue() != null ? type.getValue().trim() : null;
    String companyTypeValue = companyType != null && companyType.getValue() != null ? companyType.getValue().trim() : null;
    String categoryValue = category != null && category.getValue() != null ? category.getValue().trim() : null;
    if (typeValue != null && subCategory != null) {
      if ((companyTypeValue != null && categoryValue != null) && (
          typeValue.equals("Investissement Materiels pour la maitrise des nouvelles technologies") ||
              typeValue.equals("Prime Investissement Matériel pour l’amélioration de la productivité")) &&
          ((companyTypeValue.equals("Société mutuelle") && categoryValue.equals("Agriculture")) || (
              companyTypeValue.equals("Groupement d'interêt économique") && (categoryValue.equals("Agriculture") || categoryValue.equals(
                  "Pêche"))))) {
        benefitPercentage = 60.0;
      } else if (typeValue.equals("Investissement Materiels pour la maitrise des nouvelles technologies") && !subCategory.equals(
          GrantSubCategoryEnum.CATEGORY_A)) {
        benefitPercentage = 50.0;
      } else if (typeValue.equals("Investissement Materiels pour la maitrise des nouvelles technologies") && subCategory.equals(
          GrantSubCategoryEnum.CATEGORY_A)) {
        benefitPercentage = 55.0;
      } else if (typeValue.equals("Prime Investissement Matériel pour l’amélioration de la productivité") && !subCategory.equals(
          GrantSubCategoryEnum.CATEGORY_A)) {
        benefitPercentage = 50.0;
      } else if (typeValue.equals("Prime Investissement Matériel pour l’amélioration de la productivité") && subCategory.equals(
          GrantSubCategoryEnum.CATEGORY_A)) {
        benefitPercentage = 55.0;
      } else if (typeValue.equals("Investissement Immateriels") || typeValue.equals("Prime de recherche et developpement (R ET D)")) {
        benefitPercentage = 50.0;
      }
    }
    return benefitPercentage;
  }

  private Double calculatePremiumToBeVerified(Parameter type, Double investmentAmount, Double benefitPercentage) {
    double premiumToBeVerified = 0;
    String typeValue = type != null && type.getValue() != null ? type.getValue().trim() : null;
    if (typeValue != null && investmentAmount != null && benefitPercentage != null) {
      if (typeValue.equals("Prime Investissement Matériel pour l’amélioration de la productivité")) {
        premiumToBeVerified = Math.min(investmentAmount * (benefitPercentage / 100), 500000);
      } else if (typeValue.equals("Investissement Materiels pour la maitrise des nouvelles technologies")) {
        premiumToBeVerified = Math.min(investmentAmount * (benefitPercentage / 100), 500000);
      } else if (typeValue.equals("Investissement Immateriels")) {
        premiumToBeVerified = Math.min(investmentAmount * (benefitPercentage / 100), 500000);
      } else if (typeValue.equals("Prime de recherche and developpement (R ET D)")) {
        premiumToBeVerified = Math.min(investmentAmount * (benefitPercentage / 100), 300000);
      }
    }
    return premiumToBeVerified;
  }

  public EconomicPerformance save(EconomicPerformance grant) {
    economicPerformanceRepository.findByBenefitGrantDecisionNumberAndBenefitName(grant.getBenefitGrantDecisionNumber(),
        GrantTypeEnum.ECONOMIC_PERFORMANCE).ifPresent(existingEconomicPerformance -> grant.setId(existingEconomicPerformance.getId()));
    return economicPerformanceRepository.save(grant);
  }

  private EconomicPerformance sheetToEconomicPerformance(String filePath, GrantStatusEnum status) {
    Sheet sheet = GrantImportUtils.getSheet(filePath, ECONOMIC_PERFORMANCE_SHEET_INDEX);
    if (sheet != null) {
      return getEconomicPerformanceInfosFromSheet(filePath, status);
    }
    return null;
  }

  private EconomicPerformance getEconomicPerformanceInfosFromSheet(String filePath, GrantStatusEnum status) {
    return setGrantField(filePath, status);

  }


  public EconomicPerformance setGrantField(String filePath, GrantStatusEnum status) {
    Sheet sheet = GrantImportUtils.getSheet(filePath, ECONOMIC_PERFORMANCE_SHEET_INDEX);
    String benefitDecisionNumber;
    int BENEFIT_DECISION_NUMBER_ROW_INDEX = 8;
    try {
      benefitDecisionNumber = GrantImportUtils.getBenefitDecisionNumberFromSheet(filePath, status);
    } catch (RequiredFieldEmptyException r) {
      iImportExceptionHistoryService.save(
          iImportExceptionHistoryService.createMissingRequiredFieldException(status, BENEFIT_DECISION_NUMBER_ROW_INDEX,
              ImportTypeEnum.ECONOMIC_PERFORMANCE_GRANT, filePath));
      throw new RequiredFieldEmptyException(" Benefit Decision Number not found ");
    }
    GrantTypeEnum benefitName = ftiGrantService.getBenefitName(filePath, status);

    EconomicPerformance economicPerformance = economicPerformanceRepository.findByBenefitGrantDecisionNumberAndBenefitName(
        benefitDecisionNumber, benefitName).orElse(new EconomicPerformance());

    if (!ImportUtils.isSheetEmpty(sheet)) {
      for (int currentRow = FIRST_ROW_INDEX; currentRow <= LAST_ROW_INDEX; currentRow++) {
        Row row = sheet.getRow(currentRow);
        if (!ImportUtils.isRowEmpty(row)) {
          this.setEconomicPerformanceField(sheet, currentRow, economicPerformance, status, filePath);
        }
      }
      economicPerformance.setBenefitName(benefitName);
      economicPerformance.setAmount(GrantImportUtils.getRelatedGrantAmount(filePath));
      economicPerformance.setInvestmentAmount(GrantImportUtils.getInvestmentAmount(filePath));
      economicPerformance.setFolderName(folderService.getGrantCodeFromFolderName(status));
      if (status.equals(GrantStatusEnum.FIRST_UNLOCK_REQUEST)) {
        economicPerformance.setStatus(GrantStatusEnum.DECISION);
      } else if (status.equals(GrantStatusEnum.SECOND_UNLOCK_REQUEST)) {
        economicPerformance.setStatus(GrantStatusEnum.FIRST_UNLOCK_REQUEST);
      } else {
        economicPerformance.setStatus(GrantStatusEnum.DECISION);
      }

      if (status.equals(GrantStatusEnum.DECISION)) {
        if (economicPerformance.getId() == null) {
          economicPerformance.setBenefitGrantDecisionNumber(benefitDecisionNumber);
        }
        UnlockRequestHistory unlockRequestHistory = unlockRequestHistoryService.createUnlockRequestHistory(GrantStatusEnum.DECISION);
        UnlockRequestHistory savedUnlockRequestHistory = unlockRequestHistoryService.save(unlockRequestHistory);
        Set<UnlockRequestHistory> unlockRequestHistorySet = new HashSet<>();
        unlockRequestHistorySet.add(savedUnlockRequestHistory);
        economicPerformance.setUnlockRequestHistory(unlockRequestHistorySet);

        if (economicPerformance.getFirstRequestInitiationDays().isEmpty()) {
          Calendar calendar = Calendar.getInstance();
          Date currentDate = calendar.getTime();
          Set<Date> dates = new HashSet<>();
          dates.add(currentDate);
          economicPerformance.setFirstRequestInitiationDays(dates);
        }
      }
    }
    return economicPerformance;
  }

  private void setEconomicPerformanceField(Sheet sheet, int currentRow, EconomicPerformance economicPerformance, GrantStatusEnum status,
      String filePath) {
    Row row = sheet.getRow(currentRow);
    Cell cell = row.getCell(VALUE_CELL_INDEX);
    String cellValue = GrantImportUtils.getCellValue(cell);
    if (cellValue.trim().isEmpty()) {
      iImportExceptionHistoryService.save(iImportExceptionHistoryService.createMissingRequiredFieldException(status, row.getRowNum(),
          ImportTypeEnum.ECONOMIC_PERFORMANCE_GRANT, filePath));
      throw new RequiredFieldEmptyException(
          "Required Field For economic Performance Grant at row " + currentRow + " required but not found");
    } else {
      try {
        if (row.getRowNum() == EconomicPerformanceFieldsEnum.TYPE.getValue()) {
          economicPerformance.setType(economicPerformanceImportParameters.getType(cellValue));
        } else if (row.getRowNum() == EconomicPerformanceFieldsEnum.COMPANY.getValue()) {
          economicPerformance.setCompanyType(economicPerformanceImportParameters.getCompanyType(cellValue));
        } else if (row.getRowNum() == EconomicPerformanceFieldsEnum.CATEGORY.getValue()) {
          economicPerformance.setCategory(economicPerformanceImportParameters.getCategory(cellValue));
        }
      } catch (ParameterNotFoundException e) {
        iImportExceptionHistoryService.save(iImportExceptionHistoryService.createParameterNotFoundException(status, row.getRowNum(),
            ImportTypeEnum.ECONOMIC_PERFORMANCE_GRANT, filePath));
        throw new ParameterNotFoundException("Economic Performance Parameter Not Found");
      } catch (DuplicatedParameterException e) {
        iImportExceptionHistoryService.save(iImportExceptionHistoryService.createDuplicatedParameterException(status, row.getRowNum(),
            ImportTypeEnum.ECONOMIC_PERFORMANCE_GRANT, filePath));
        throw new DuplicatedParameterException("Economic Performance Parameter Duplicated");
      }
    }
  }

  public EconomicPerformance getExistingEconomicPerformance(String benefitDecisionNumber) {
    return economicPerformanceRepository.findByBenefitGrantDecisionNumberAndBenefitName(benefitDecisionNumber,
        GrantTypeEnum.ECONOMIC_PERFORMANCE).orElseThrow(
        () -> new GrantNotFoundException("Economic Performance Grant not found with benefit decision number =  " + benefitDecisionNumber));

  }

  public void rollBackImportedGrant(FtiGrant importedGrant, EconomicPerformance economicPerformance) {
    if (economicPerformance != null) {
      economicPerformanceRepository.save(economicPerformance);
    } else {
      economicPerformanceRepository.deleteById(importedGrant.getId());
    }
  }
}
