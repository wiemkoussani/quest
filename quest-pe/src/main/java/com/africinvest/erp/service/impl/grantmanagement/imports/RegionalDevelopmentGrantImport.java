package com.africinvest.erp.service.impl.grantmanagement.imports;

import com.africinvest.erp.domain.grantManagement.*;
import com.africinvest.erp.domain.parameter.Delegation;
import com.africinvest.erp.dto.importExcel.ImportTypeEnum;
import com.africinvest.erp.enumerations.grantmanagement.GrantStatusEnum;
import com.africinvest.erp.enumerations.grantmanagement.GrantTypeEnum;
import com.africinvest.erp.exception.GrantManagement.GrantNotFoundException;
import com.africinvest.erp.exception.GrantManagement.RequiredFieldEmptyException;
import com.africinvest.erp.repository.grantmanagement.RegionalDevelopmentGrantRepository;
import com.africinvest.erp.service.grantmanagement.IFtiGrantService;
import com.africinvest.erp.service.grantmanagement.IImportExceptionHistoryService;
import com.africinvest.erp.service.grantmanagement.IUnlockRequestHistoryService;
import com.africinvest.erp.service.impl.importExcel.RegionalDevelopmentGrantImportParameters;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;
import lombok.AllArgsConstructor;
import org.apache.poi.ss.usermodel.Sheet;
import org.springframework.stereotype.Component;

@SuppressWarnings("unused")
@Component
@AllArgsConstructor
public class RegionalDevelopmentGrantImport {

  private static final int REGIONAL_DEVELOPMENT_GRANT_SHEET_INDEX = 1;
  private static final Double GROUP_1_PERCENTAGE = 15.0;
  private static final Double GROUP_2_PERCENTAGE = 30.0;
  private static final Double GROUP_1_INFRA_PERCENTAGE = 65.0;
  private static final Double GROUP_2_INFRA_PERCENTAGE = 85.0;
  private static final Double INFRA_MAX_AMOUNT = 1000000.0;
  public static final int PERCENTAGE_DIVISOR = 100;
  public static final int REGIONAL_DEVELOPMENT_GRANT_GROUP_1_REF = 1500000;
  public static final int REGIONAL_DEVELOPMENT_GRANT_GROUP_2_REF = 3000000;

  private final RegionalDevelopmentGrantImportParameters regionalDevelopmentGrantImportParameters;

  private final RegionalDevelopmentGrantRepository regionalDevelopmentGrantRepository;

  private final GrantImportUtils grantImportUtils;

  private final FolderService folderService;

  private final IImportExceptionHistoryService importExceptionHistoryService;

  private final IUnlockRequestHistoryService unlockRequestHistoryService;
  private final IFtiGrantService ftiGrantService;

  public FtiGrant importRegionalDevelopmentGrantDetails(String filePath, GrantStatusEnum status, Project importedProject) {
    RegionalDevelopmentGrant generatedRegionalDevelopmentGrant = sheetToRegionalDevelopmentGrant(filePath, status);
    if (generatedRegionalDevelopmentGrant != null) {
      return this.calculateGeneratedRegionalDevelopmentGrant(generatedRegionalDevelopmentGrant, status, importedProject);
    }
    return null;
  }

  private RegionalDevelopmentGrant calculateGeneratedRegionalDevelopmentGrant(RegionalDevelopmentGrant regionalDevelopmentGrant,
      GrantStatusEnum status, Project importedProject) {
    Delegation delegation = importedProject == null ? null : importedProject.getDelegation();
    Double investmentAmount = regionalDevelopmentGrant.getInvestmentAmount();
    double infraBenefitPercentage = 0;
    double benefitPercentage = 0;
    double premiumToBeVerified = 0;
    if (investmentAmount != null && delegation != null && delegation.getDelegationGroup() != null) {
      switch (delegation.getDelegationGroup()) {
        case GROUP_1:
          infraBenefitPercentage = GROUP_1_INFRA_PERCENTAGE;
          benefitPercentage = GROUP_1_PERCENTAGE;
          premiumToBeVerified = Math.min(investmentAmount * (GROUP_1_PERCENTAGE / PERCENTAGE_DIVISOR),
              REGIONAL_DEVELOPMENT_GRANT_GROUP_1_REF);
          break;
        case GROUP_2:
          infraBenefitPercentage = GROUP_2_INFRA_PERCENTAGE;
          benefitPercentage = GROUP_2_PERCENTAGE;
          premiumToBeVerified = Math.min(investmentAmount * (GROUP_2_PERCENTAGE / PERCENTAGE_DIVISOR),
              REGIONAL_DEVELOPMENT_GRANT_GROUP_2_REF);
          break;
        default:
          break;
      }
      if (status.equals(GrantStatusEnum.FIRST_UNLOCK_REQUEST)) {
        regionalDevelopmentGrant.setFirstSliceAmount(
            GrantImportUtils.calculateFirstSliceAmount(importedProject.getInvestmentProcessProgressPercentage(), premiumToBeVerified));
      } else if (status.equals(GrantStatusEnum.SECOND_UNLOCK_REQUEST)) {
        regionalDevelopmentGrant.setSecondSliceAmount(
            GrantImportUtils.calculateSecondSliceAmount(premiumToBeVerified, importedProject.getInvestmentProcessProgressPercentage(),
                regionalDevelopmentGrant.getFirstSliceAmount()));
      }
    }
    this.setRegionalDevelopmentGrantInfrastructure(regionalDevelopmentGrant, infraBenefitPercentage);
    regionalDevelopmentGrant.setBenefitPercentage(benefitPercentage);
    regionalDevelopmentGrant.setPremiumToBeVerified(premiumToBeVerified);
    regionalDevelopmentGrant.setHasInfrastructureRight(false);
    return regionalDevelopmentGrant;
  }

  public RegionalDevelopmentGrant save(RegionalDevelopmentGrant grant) {
    regionalDevelopmentGrantRepository.findByBenefitGrantDecisionNumberAndBenefitName(grant.getBenefitGrantDecisionNumber(),
            GrantTypeEnum.REGIONAL_DEVELOPMENT_GRANT)
        .ifPresent(existingRegionalDevelopmentGrant -> grant.setId(existingRegionalDevelopmentGrant.getId()));
    return regionalDevelopmentGrantRepository.save(grant);
  }

  private void setRegionalDevelopmentGrantInfrastructure(RegionalDevelopmentGrant regionalDevelopmentGrant, double infraBenefitPercentage) {
    InfrastructureExpenses infrastructureExpenses =
        regionalDevelopmentGrant.getInfrastructureExpenses() == null ? new InfrastructureExpenses()
            : regionalDevelopmentGrant.getInfrastructureExpenses();
    infrastructureExpenses.setMaximumAmount(INFRA_MAX_AMOUNT);
    infrastructureExpenses.setPercentage(infraBenefitPercentage);
    regionalDevelopmentGrant.setInfrastructureExpenses(infrastructureExpenses);
  }

  private RegionalDevelopmentGrant sheetToRegionalDevelopmentGrant(String filePath, GrantStatusEnum status) {
    Sheet sheet = GrantImportUtils.getSheet(filePath, REGIONAL_DEVELOPMENT_GRANT_SHEET_INDEX);
    if (sheet != null) {
      return getRegionalDevelopmentGrantInfosFromSheet(filePath, status);
    }
    return null;
  }


  private RegionalDevelopmentGrant getRegionalDevelopmentGrantInfosFromSheet(String filePath, GrantStatusEnum status) {
    return setGrantField(filePath, status);
  }


  public RegionalDevelopmentGrant setGrantField(String filePath, GrantStatusEnum status) {
    String benefitDecisionNumber;
    final int BENEFIT_DECISION_NUMBER_ROW_INDEX = 8;
    try {
      benefitDecisionNumber = grantImportUtils.getBenefitDecisionNumberFromSheet(filePath, status);
    } catch (RequiredFieldEmptyException r) {
      importExceptionHistoryService.save(
          importExceptionHistoryService.createMissingRequiredFieldException(status, BENEFIT_DECISION_NUMBER_ROW_INDEX,
              ImportTypeEnum.REGIONAL_DEVELOPMENT_GRANT, filePath));
      throw new RequiredFieldEmptyException(" Benefit Decision Number not found ");
    }
    GrantTypeEnum benefitName = ftiGrantService.getBenefitName(filePath, status);

    //get existing regional development grant for update or create new one
    RegionalDevelopmentGrant regionalDevelopmentGrant = regionalDevelopmentGrantRepository.findByBenefitGrantDecisionNumberAndBenefitName(
        benefitDecisionNumber, benefitName).orElse(new RegionalDevelopmentGrant());

    regionalDevelopmentGrant.setBenefitName(benefitName);
    regionalDevelopmentGrant.setAmount(GrantImportUtils.getRelatedGrantAmount(filePath));
    regionalDevelopmentGrant.setInvestmentAmount(GrantImportUtils.getInvestmentAmount(filePath));
    if (status.equals(GrantStatusEnum.FIRST_UNLOCK_REQUEST)) {
      regionalDevelopmentGrant.setStatus(GrantStatusEnum.DECISION);
    } else if (status.equals(GrantStatusEnum.SECOND_UNLOCK_REQUEST)) {
      regionalDevelopmentGrant.setStatus(GrantStatusEnum.FIRST_UNLOCK_REQUEST);
    } else {
      regionalDevelopmentGrant.setStatus(GrantStatusEnum.DECISION);
    }
    regionalDevelopmentGrant.setFolderName(folderService.getGrantCodeFromFolderName(status));
    regionalDevelopmentGrant.setType(regionalDevelopmentGrantImportParameters.getType("Prime d'investissement"));

    if (status.equals(GrantStatusEnum.DECISION)) {
      if (regionalDevelopmentGrant.getId() == null) {
        regionalDevelopmentGrant.setBenefitGrantDecisionNumber(benefitDecisionNumber);
      }
      UnlockRequestHistory unlockRequestHistory = unlockRequestHistoryService.createUnlockRequestHistory(GrantStatusEnum.DECISION);
      UnlockRequestHistory savedUnlockRequestHistory = unlockRequestHistoryService.save(unlockRequestHistory);
      Set<UnlockRequestHistory> unlockRequestHistorySet = new HashSet<>();
      unlockRequestHistorySet.add(savedUnlockRequestHistory);
      regionalDevelopmentGrant.setUnlockRequestHistory(unlockRequestHistorySet);

      if (regionalDevelopmentGrant.getFirstRequestInitiationDays().isEmpty()) {
        Calendar calendar = Calendar.getInstance();
        Date currentDate = calendar.getTime();
        Set<Date> dates = new HashSet<>();
        dates.add(currentDate);
        regionalDevelopmentGrant.setFirstRequestInitiationDays(dates);
      }
    }

    return regionalDevelopmentGrant;
  }


  public RegionalDevelopmentGrant getExistingRegionalDevelopmentGrant(String benefitDecisionNumber) {
    return regionalDevelopmentGrantRepository.findByBenefitGrantDecisionNumberAndBenefitName(benefitDecisionNumber,
            GrantTypeEnum.REGIONAL_DEVELOPMENT_GRANT)
        .orElseThrow(() -> new GrantNotFoundException(
            "Regional Development Grant not found with benefit decision number =  " + benefitDecisionNumber));

  }

  public void rollBackImportedGrant(FtiGrant importedGrant, RegionalDevelopmentGrant oldGrant) {
    if (oldGrant != null) {
      regionalDevelopmentGrantRepository.save(oldGrant);
    } else {
      regionalDevelopmentGrantRepository.deleteById(importedGrant.getId());
    }
  }
}
