package com.africinvest.erp.service.ESG;

import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.dto.commons.EnhancementDto;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.esg.*;
import com.africinvest.erp.enumerations.ActionPlanCategoryEnum;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.exception.FundRaisingNotFoundException;

public interface IESGService {


  @org.springframework.transaction.annotation.Transactional
  EnhancementDto getEnhancement(Long enhancementId, Integer revisionNumber)
      throws FundRaisingNotFoundException;

  @org.springframework.transaction.annotation.Transactional
  VisitDto getVisit(Long visitId, Integer revisionNumber) throws FundRaisingNotFoundException;

  @org.springframework.transaction.annotation.Transactional
  CertificationDto getCertification(Long certificationId, Integer revisionNumber)
      throws FundRaisingNotFoundException;

  @org.springframework.transaction.annotation.Transactional
  RiskRatingDto getRiskRating(Long riskRatingId, Integer revisionNumber)
      throws FundRaisingNotFoundException;

  public ESGActionPlanDto saveESGActionPlan(Long dealId, ESGActionPlanDto actionPlan)
      throws DealNotFoundException, CompanyNotFoundException;

  public ESGActionPlanDto savePortfolioESGActionPlan(ESGActionPlanDto actionPlan)
      throws CompanyNotFoundException;

  public ResultListWrapper<ESGActionPlanDto> getESGActionPlanList(Long dealId, int page,
      int itemsPerPage)
      throws DealNotFoundException, CompanyNotFoundException;

  public FicheESGDto saveFiche(Long dealId, FicheESGDto ficheESGDto)
      throws DealNotFoundException, CompanyNotFoundException;

  public FicheESGDto getFiche(Long dealId, Integer revisionId)
      throws DealNotFoundException, CompanyNotFoundException;

  FicheESGDto getFicheByCompany(Long companyId) throws CompanyNotFoundException;

  FicheESGDto saveFicheByCompany(Long companyId, FicheESGDto ficheEsgDto)
      throws CompanyNotFoundException;

  ResultListWrapper<ESGActionPlanDto> getESGActionPlanListByCompany(Long companyId, int page,
      int itemsPerPage)
      throws CompanyNotFoundException;

  ESGActionPlanDto saveCompanyESGActionPlan(Long companyId, ESGActionPlanDto actionPlan)
      throws CompanyNotFoundException;

  public void saveDealAffiliatesContactDynamicLinks(AfricinvestEntitySummary summary,
      Company company, AfricinvestEntitySummary companyEntity, ActionPlanCategoryEnum actionPlanCategoryEnum);
}
