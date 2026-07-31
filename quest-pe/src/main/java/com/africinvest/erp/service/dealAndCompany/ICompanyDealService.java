package com.africinvest.erp.service.dealAndCompany;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.dto.company.CompanyDealTeamWrapperDto;
import com.africinvest.erp.dto.company.CompanyDetailsDto;
import com.africinvest.erp.dto.company.CompanyNameDto;
import com.africinvest.erp.dto.deal.*;
import com.africinvest.erp.agentic.model.deal.*;
import com.africinvest.erp.dto.deal.overview.OverviewCompanyProfileDto;
import com.africinvest.erp.dto.task.TaskOpportunityDto;
import com.africinvest.erp.enumerations.AfricinvestEntityCategoryEnum;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.exception.UserNotFoundException;
import java.security.Principal;
import jakarta.transaction.Transactional;

public interface ICompanyDealService {

  public DealCompanyOverviewDto getDealCompanyOverview(Long dealId, Integer revisionId,
      Principal principal)
      throws CompanyNotFoundException, DealNotFoundException, UserNotFoundException;


  @Transactional
  DealGridDto saveRelatedDeal(Long dealId, CompanyDealTeamWrapperDto dealDto)
      throws DealNotFoundException;

  RelatedDealsDto getRelatedDeals(Long dealId)
      throws DealNotFoundException;
  RelatedDealsModelDTO getRelatedDealsModel(Deal deal) ;

  Company save(Company company);

  public CompanyDetailsDto getDealCompany(Long dealId)
      throws CompanyNotFoundException, DealNotFoundException;

  public CompanyDetailsDto saveDealCompany(Long dealId,
      CompanyDetailsDto companyDetails) throws DealNotFoundException;


  Company getCompanyFromDeal(CompanyDealTeamWrapperDto companyAndDeal);

  Company getCompanyFromDeal(TaskOpportunityDto opportunity);

  void updateCompanyAndAESCategory(Company company, AfricinvestEntityCategoryEnum category, boolean onDeleteOperation);

  void updateCompanyCountriesOfOperation(Company company, DealDetailsDto dealExcelImportDetails);

  OverviewCompanyProfileDto getDealCompanyOverviewCompanyProfile(Long dealId, Integer revisionId, Principal principal)
      throws DealNotFoundException, UserNotFoundException, CompanyNotFoundException;

  @Transactional
  CompanyNameDto getDealCompanyNameDto(Long dealId) throws DealNotFoundException, CompanyNotFoundException;

  @Transactional
  Long getDealCompanyId(Long dealId);
}
