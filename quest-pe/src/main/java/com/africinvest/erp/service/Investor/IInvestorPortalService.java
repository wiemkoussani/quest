package com.africinvest.erp.service.Investor;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.deal.DealNameDto;
import com.africinvest.erp.dto.deal.DealPortfolioWithPerformanceSimulationDto;
import com.africinvest.erp.dto.fund.FundGridDto;
import com.africinvest.erp.dto.fund.FundNameDto;
import com.africinvest.erp.dto.investor.InvestorMetrics;
import com.africinvest.erp.dto.investor.InvestorPortalCompanyDto;
import com.africinvest.erp.dto.reporting.ReportingDistributionDto;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.exception.IllegalStatementException;

import jakarta.transaction.Transactional;
import java.util.Date;
import java.util.List;

public interface IInvestorPortalService {

  public ResultListWrapper<DealPortfolioWithPerformanceSimulationDto> getPortfolioByInvestor(
      int pageNumber,
      Date calculationDate, int lfcy, int itemPerPage, Long... investorId) throws IllegalStatementException;

  public InvestorPortalCompanyDto getDealCompany(Long dealId)
      throws CompanyNotFoundException, DealNotFoundException;

  @Transactional
  List<ReportingDistributionDto> getCountryRegionPercentageByFundId(Long fundId,
                                                                    Date calculationDate, Long... investorId);

  public List<ReportingDistributionDto> getSectorPercentageByFundId(Long id, Date calculationDate);

  @Transactional
  List<ReportingDistributionDto> getCountryPercentage(Long... investorId);

  public List<ReportingDistributionDto> getCountryPercentageByFundId(Long fundId,
                                                                     Date calculationDate);

  public List<ReportingDistributionDto> getOverallSectorPercentage(Long... investorId);

  public List<ReportingDistributionDto> getOverallCountryPercentage(Long... investorId);

  public InvestorMetrics getCompaniesMetrics(int page, int itemPerPage);

  public InvestorMetrics getInvestorMetrics(Long... investorId) throws IllegalStatementException;

  public ResultListWrapper<FundNameDto> getFundsByInvestor();

  public ResultListWrapper<DealNameDto> getDealsByInvestor();

  public ResultListWrapper<DealPortfolioWithPerformanceSimulationDto> getPortfolioByInvestorByFundId(
      Long fundId,
      Date date, int fcy, String searchTerm, Long... investorId) throws IllegalStatementException;

  public ResultListWrapper<DealPortfolioWithPerformanceSimulationDto> getAllPortfolioByInvestor(
      Date date, int fcy)
      throws IllegalStatementException;

  Date getCutOffDate(Long... investorId);

  public ResultListWrapper<FundGridDto> getFundsListByInvestor(Date calculationDate);

  public FundGridDto getFundPerformance(Long fundId);

}
