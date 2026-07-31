package com.africinvest.erp.service.impl.grantmanagement;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.grantManagement.*;
import com.africinvest.erp.dto.grantmanagement.GrantRelatedEntities;
import com.africinvest.erp.dto.importExcel.ImportTypeEnum;
import com.africinvest.erp.enumerations.grantmanagement.GrantStatusEnum;
import com.africinvest.erp.enumerations.grantmanagement.GrantTypeEnum;
import com.africinvest.erp.exception.AfricinvestEntitySummaryNotFoundException;
import com.africinvest.erp.exception.GrantManagement.DuplicatedParameterException;
import com.africinvest.erp.exception.GrantManagement.ParameterNotFoundException;
import com.africinvest.erp.service.document.IDocumentService;
import com.africinvest.erp.service.grantmanagement.IFtiGrantService;
import com.africinvest.erp.service.grantmanagement.IImportExceptionHistoryService;
import com.africinvest.erp.service.impl.grantmanagement.imports.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
public class GrantRelatedEntitiesExtractor {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final CompanyImport companyImport;
  private final PromoterImport promoterImport;
  private final ProjectImport projectImport;
  private final GrantImportUtils grantImportUtils;
  private final RegionalDevelopmentGrantImport regionalDevelopmentGrantImport;
  private final EconomicPerformanceImport economicPerformanceImport;
  private final EconomicSectorsImport economicSectorsImport;
  private final PrioritySectorsImport prioritySectorsImport;
  private final NationalInterestProjectImport nationalInterestProjectImport;
  private final SustainableDevelopmentImport sustainableDevelopmentImport;
  private final FolderService folderService;
  private final IDocumentService documentService;
  private final IFtiGrantService ftiGrantService;
  private final IImportExceptionHistoryService importExceptionHistoryService;

  @Transactional
  public GrantRelatedEntities extractEntities(String filePath, GrantStatusEnum status) {
    RegionalDevelopmentGrant existingRegionalDevelopmentGrant = null;
    EconomicPerformance existingEconomicPerformance = null;
    EconomicSectors existingEconomicSectorsGrant = null;
    PrioritySectors existingPrioritySectors = null;
    NationalInterestProject existingNationalInterestProject = null;
    SustainableDevelopment existingSustainableDevelopment = null;
    Company existingCompany = companyImport.getExistingCompanyIfExist(filePath).orElse(null);
    Contact existingContact = promoterImport.getExistingPromoterIfExist(filePath).orElse(null);
    Project existingProject = projectImport.getExistingProjectIfExist(filePath).orElse(null);
    FtiGrant existingGrant = ftiGrantService.getExistingGrantIfExist(filePath, status).orElse(null);
    if (existingGrant != null) {
      switch (existingGrant.getBenefitName()) {
        case REGIONAL_DEVELOPMENT_GRANT ->
            existingRegionalDevelopmentGrant = regionalDevelopmentGrantImport.getExistingRegionalDevelopmentGrant(
                existingGrant.getBenefitGrantDecisionNumber());
        case ECONOMIC_PERFORMANCE -> existingEconomicPerformance = economicPerformanceImport.getExistingEconomicPerformance(
            existingGrant.getBenefitGrantDecisionNumber());
        case PRIORITY_SECTORS ->
            existingPrioritySectors = prioritySectorsImport.getExistingPrioritySectors(existingGrant.getBenefitGrantDecisionNumber());
        case ECONOMIC_SECTORS ->
            existingEconomicSectorsGrant = economicSectorsImport.getExistingEconomicSectors(existingGrant.getBenefitGrantDecisionNumber());
        case NATIONAL_INTEREST_PROJECT ->
            existingNationalInterestProject = nationalInterestProjectImport.getExistingNationalInterestProject(
                existingGrant.getBenefitGrantDecisionNumber());
        case SUSTAINABLE_DEVELOPMENT -> existingSustainableDevelopment = sustainableDevelopmentImport.getExistingSustainableDevelopment(
            existingGrant.getBenefitGrantDecisionNumber());
        default -> System.out.println("Unexpected Grant Benefit name !");
      }
    }
    return new GrantRelatedEntities(existingCompany, existingProject, existingContact, existingGrant, existingRegionalDevelopmentGrant,
        existingEconomicPerformance, existingEconomicSectorsGrant, existingPrioritySectors, existingSustainableDevelopment,
        existingNationalInterestProject);
  }

  @Transactional
  public Map<FtiGrant, GrantTypeEnum> importEntities(String filePath, List<Document> uploadedDocuments, GrantStatusEnum status,
      FolderAccessAttempt folderAccessAttempt, GrantRelatedEntities oldEntities) {
    GrantRelatedEntities importedGrantRelatedEntities;
    Map<FtiGrant, GrantTypeEnum> grantMap = new HashMap<>();
    InvestmentPlan generatedInvestmentPlan = null;
    FinancialPlan generatedFinancialPlan = null;
    Company importedCompany = null;
    Contact importedPromoter = null;
    Project importedProject = null;
    int worksheetIndex;
    int BENEFIT_NAME_ROW_INDEX = 22;
    try {
      // Get grant worksheet index
      try {
        worksheetIndex = grantImportUtils.getGrantWorksheetIndexByGrantType(filePath, status);
      } catch (ParameterNotFoundException p) {
        importExceptionHistoryService.createParameterNotFoundException(status, BENEFIT_NAME_ROW_INDEX, ImportTypeEnum.PRIORITY_SECTORS,
            filePath);
        throw new ParameterNotFoundException("parameter benefit name not found");
      } catch (DuplicatedParameterException dp) {
        importExceptionHistoryService.createDuplicatedParameterException(status, BENEFIT_NAME_ROW_INDEX, ImportTypeEnum.PRIORITY_SECTORS,
            filePath);
        throw new DuplicatedParameterException("parameter benefit name duplicated");
      }
      // Get grant entities
      importedCompany = companyImport.importCompany(filePath, status);
      importedPromoter = promoterImport.importPromoter(filePath, status);
      importedProject = projectImport.importProject(filePath, status);
      generatedInvestmentPlan = grantImportUtils.generateInvestmentPlan(filePath, status);
      generatedFinancialPlan = grantImportUtils.generateFinancialPlan(filePath, status);
      grantMap = importGrantDetailsFromWorksheetIndex(worksheetIndex, filePath, status, importedProject);
      importedGrantRelatedEntities = new GrantRelatedEntities(importedCompany, importedProject, importedPromoter, generatedInvestmentPlan,
          generatedFinancialPlan, uploadedDocuments);
      if (grantMap != null && !grantMap.isEmpty()) {
        FtiGrant savedFtiGrant = this.saveImportedEntities(importedGrantRelatedEntities, grantMap, status, folderAccessAttempt, oldEntities,
            filePath);
        grantMap = this.updateGrantMap(grantMap, savedFtiGrant);
      }
      return grantMap;
    } catch (Exception e) {
      logger.error("An error occurred", e);
      folderService.moveFolderFromUnTreatedFoldersToTreatedFolders(status, folderAccessAttempt, false);
    }
    return null;
  }

  @Transactional
  public FtiGrant saveImportedEntities(GrantRelatedEntities grantRelatedEntities, Map<FtiGrant, GrantTypeEnum> grantMap,
      GrantStatusEnum status, FolderAccessAttempt folderAccessAttempt, GrantRelatedEntities oldEntities, String filePath)
      throws AfricinvestEntitySummaryNotFoundException {
    Company savedCompany = null;
    Contact savedPromoter = null;
    Project savedProject = null;
    InvestmentPlan savedInvestmentPlan = null;
    FinancialPlan savedFinancialPlan = null;
    FtiGrant savedFtiGrant = null;
    try {
      savedCompany = companyImport.saveCompany(grantRelatedEntities.getCompany(), status, filePath);
      savedPromoter = promoterImport.savePromoter(grantRelatedEntities.getPromoter(), savedCompany);
      savedProject = projectImport.saveProject(grantRelatedEntities.getProject(), savedCompany, savedPromoter);
      savedInvestmentPlan = grantImportUtils.saveInvestmentPlan(grantRelatedEntities.getInvestmentPlan());
      savedFinancialPlan = grantImportUtils.saveFinancialPlan(grantRelatedEntities.getFinancialPlan());
      List<Document> savedDocuments = documentService.saveDocuments(grantRelatedEntities.getDocuments());
      GrantRelatedEntities savedGrantRelatedEntities = new GrantRelatedEntities(savedCompany, savedProject, savedPromoter,
          savedInvestmentPlan, savedFinancialPlan, savedDocuments);
      savedFtiGrant = this.saveGrant(grantMap, savedGrantRelatedEntities, status);
      return savedFtiGrant;
    } catch (Exception e) {
      logger.error("An error occurred", e);
      folderService.moveFolderFromUnTreatedFoldersToTreatedFolders(status, folderAccessAttempt, false);
      this.rollbackImportedEntities(savedCompany, savedPromoter, savedProject, savedInvestmentPlan, savedFinancialPlan, savedFtiGrant,
          oldEntities);
    }
    return null;
  }

  @Transactional
  public void rollbackImportedEntities(Company importedCompany, Contact importedPromoter, Project importedProject,
      InvestmentPlan savedInvestmentPlan, FinancialPlan savedFinancialPlan, FtiGrant ftiGrant, GrantRelatedEntities oldEntities)
      throws AfricinvestEntitySummaryNotFoundException {
    if (importedCompany != null) {
      companyImport.deleteImportedCompany(importedCompany, oldEntities.getCompany());
    }
    if (importedPromoter != null) {
      promoterImport.deleteImportedPromoter(importedPromoter, oldEntities.getPromoter());
    }
    if (importedProject != null) {
      projectImport.deleteImportedProject(importedProject, oldEntities.getProject());
    }
    if (oldEntities.getFtiGrant() != null) {
      if (savedInvestmentPlan != null) {
        grantImportUtils.deleteInvestmentPlan(savedInvestmentPlan, oldEntities.getFtiGrant().getInvestmentPlan());
      }
      if (savedFinancialPlan != null) {
        grantImportUtils.deleteSavedFinancialPlan(savedFinancialPlan, oldEntities.getFtiGrant().getFinancialPlan());
      }
    }
    if (ftiGrant != null) {
      rollBackGrant(ftiGrant, oldEntities);
    }
  }

  public Map<FtiGrant, GrantTypeEnum> importGrantDetailsFromWorksheetIndex(int workSheetIndex, String filePath, GrantStatusEnum status,
      Project project) throws InterruptedException {
    HashMap<FtiGrant, GrantTypeEnum> map = new HashMap<>();
    switch (workSheetIndex) {
      case 1 -> map.put(regionalDevelopmentGrantImport.importRegionalDevelopmentGrantDetails(filePath, status, project),
          GrantTypeEnum.REGIONAL_DEVELOPMENT_GRANT);
      case 2 -> map.put(economicPerformanceImport.importEconomicPerformanceDetails(filePath, status, project),
          GrantTypeEnum.ECONOMIC_PERFORMANCE);
      case 3 -> map.put(prioritySectorsImport.importPrioritySectorsDetails(filePath, status, project), GrantTypeEnum.PRIORITY_SECTORS);
      case 4 -> map.put(economicSectorsImport.importEconomicSectorsDetails(filePath, status, project), GrantTypeEnum.ECONOMIC_SECTORS);
      case 5 -> map.put(nationalInterestProjectImport.importNationalInterestProjectDetails(filePath, status),
          GrantTypeEnum.NATIONAL_INTEREST_PROJECT);
      case 6 -> map.put(sustainableDevelopmentImport.importSustainableDevelopmentDetails(filePath, status, project),
          GrantTypeEnum.SUSTAINABLE_DEVELOPMENT);
      default -> throw new IllegalStateException("Unexpected value: " + workSheetIndex);
    }
    return map;
  }

  @Transactional
  public void rollBackGrant(FtiGrant importedGrant, GrantRelatedEntities oldEntities) {
    switch (importedGrant.getBenefitName()) {
      case REGIONAL_DEVELOPMENT_GRANT ->
          regionalDevelopmentGrantImport.rollBackImportedGrant(importedGrant, oldEntities.getRegionalDevelopmentGrant());
      case ECONOMIC_SECTORS -> economicSectorsImport.rollBackImportedGrant(importedGrant, oldEntities.getEconomicSectors());
      case ECONOMIC_PERFORMANCE -> economicPerformanceImport.rollBackImportedGrant(importedGrant, oldEntities.getEconomicPerformance());
      case NATIONAL_INTEREST_PROJECT ->
          nationalInterestProjectImport.rollBackImportedGrant(importedGrant, oldEntities.getNationalInterestProject());
      case PRIORITY_SECTORS -> prioritySectorsImport.rollBackImportedGrant(importedGrant, oldEntities.getPrioritySectors());
      case SUSTAINABLE_DEVELOPMENT ->
          sustainableDevelopmentImport.rollBackImportedGrant(importedGrant, oldEntities.getSustainableDevelopment());
    }
  }

  @Transactional
  public FtiGrant saveGrant(Map<FtiGrant, GrantTypeEnum> grantMap, GrantRelatedEntities savedGrantRelatedEntities, GrantStatusEnum status) {
    FtiGrant importedGrant = grantMap.keySet().iterator().next();
    GrantTypeEnum grantType = grantMap.get(importedGrant);
    if (importedGrant != null && grantType != null) {
      grantImportUtils.setGrantSavedFields(importedGrant, savedGrantRelatedEntities, status);
      return switch (grantType) {
        case REGIONAL_DEVELOPMENT_GRANT -> regionalDevelopmentGrantImport.save((RegionalDevelopmentGrant) importedGrant);
        case ECONOMIC_SECTORS -> economicSectorsImport.save((EconomicSectors) importedGrant);
        case ECONOMIC_PERFORMANCE -> economicPerformanceImport.save((EconomicPerformance) importedGrant);
        case NATIONAL_INTEREST_PROJECT -> nationalInterestProjectImport.save((NationalInterestProject) importedGrant);
        case PRIORITY_SECTORS -> prioritySectorsImport.save((PrioritySectors) importedGrant);
        case SUSTAINABLE_DEVELOPMENT -> sustainableDevelopmentImport.save((SustainableDevelopment) importedGrant);
        default -> null;
      };
    }
    return null;
  }

  @Transactional
  public Map<FtiGrant, GrantTypeEnum> updateGrantMap(Map<FtiGrant, GrantTypeEnum> grantMap, FtiGrant savedFtiGrant) {
    if (savedFtiGrant != null) {
      FtiGrant generatedFtiGrant = grantMap.keySet().iterator().next();
      GrantTypeEnum grantType = grantMap.get(generatedFtiGrant);
      grantMap.remove(generatedFtiGrant);
      grantMap.put(savedFtiGrant, grantType);
      return grantMap;
    } else {
      return null;
    }
  }
}
