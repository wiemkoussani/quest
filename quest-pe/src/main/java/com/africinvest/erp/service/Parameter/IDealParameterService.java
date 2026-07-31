package com.africinvest.erp.service.Parameter;

import com.africinvest.erp.dto.commons.ChangingStatusFieldsParameterDto;
import com.africinvest.erp.dto.commons.EnhancementParametersDto;
import com.africinvest.erp.dto.company.AffiliateParametersDto;
import com.africinvest.erp.dto.company.CoInvestorParametersDto;
import com.africinvest.erp.dto.company.CompanyAndDealParameters;
import com.africinvest.erp.dto.crm.InvestmentTypeDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.deal.DealFilterParametersDto;
import com.africinvest.erp.dto.deal.DealOverviewParametersDto;
import com.africinvest.erp.dto.deal.DealParameters;
import com.africinvest.erp.dto.deal.DealSnapshotFilterParametersDto;
import com.africinvest.erp.dto.deal.DealTeamParametersDto;
import com.africinvest.erp.dto.deal.IncidentParametersDto;
import com.africinvest.erp.dto.deal.SummarizedDealParameters;
import com.africinvest.erp.dto.esg.CertificationParametersDto;
import com.africinvest.erp.dto.esg.RiskRatingParametersDto;
import com.africinvest.erp.dto.financial.FinancialPortfilioParameters;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import java.util.List;

public interface IDealParameterService {

  public CompanyAndDealParameters getCompanyAndDealParameters();

  public DealParameters getDealParameters();

  List<InvestmentTypeDto> getInvestmentTypesParameter();

  public DealOverviewParametersDto getDealOverviewParameters();

  public DealTeamParametersDto getDealTeamParameters();

  public DealTeamParametersDto getLastDealTeamParametersByWorkflow(Long workflowId);

  public SummarizedDealParameters getSummarizedDealParameters(Long companyId);

  public FinancialPortfilioParameters getPortfolioParameters();

  public DealFilterParametersDto getDealFilterParameters(boolean isPortfolio);

  public ChangingStatusFieldsParameterDto getFieldValidationToChangeDealStatusParameters();

  public DealSnapshotFilterParametersDto getDealSnapshotFilterParameters();


  DealOverviewParametersDto getDealInfoParameters();

  @jakarta.transaction.Transactional
  CertificationParametersDto getCertificationParameters(Long dealId)
      throws DealNotFoundException, CompanyNotFoundException;

  @jakarta.transaction.Transactional
  CoInvestorParametersDto getCoInvestorParameters();

  @jakarta.transaction.Transactional
  EnhancementParametersDto getEnhancementParameters();

  @jakarta.transaction.Transactional
  RiskRatingParametersDto getRiskRatingParameters();

  @jakarta.transaction.Transactional
  IncidentParametersDto getIncidentParameters();

  @jakarta.transaction.Transactional
  AffiliateParametersDto getAffiliateParameters();


  List<ParameterDto> getDealSourceParameters();
}
