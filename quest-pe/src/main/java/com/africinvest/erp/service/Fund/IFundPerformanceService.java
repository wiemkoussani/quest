package com.africinvest.erp.service.Fund;

import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.deal.DealPortfolioFilterDto;
import com.africinvest.erp.dto.deal.DealPortfolioWithPerformanceSimulationDto;
import com.africinvest.erp.dto.investor.InvestorPortalFundChartPerformanceDto;
import com.africinvest.erp.dto.investor.InvestorPortalFundPerformance;
import com.africinvest.erp.exception.IllegalStatementException;

import java.util.Date;
import java.util.List;
import java.util.Set;

public interface IFundPerformanceService {


  Set<Fund> getFundsByInvestorIdWhereClosingDateBeforeCurrentDate(Long investorId);

  ResultListWrapper<InvestorPortalFundPerformance> getFundsPerformanceByInvestor(int page,
      Date date, int itemPerPage, Long... investorId);

  ResultListWrapper<DealPortfolioWithPerformanceSimulationDto> getFilteredInvestorDealPortfolio(
      int page,
      Date calculationDate, DealPortfolioFilterDto filter, int lfcy, int itemsPerPage)
      throws IllegalStatementException;


  List<InvestorPortalFundChartPerformanceDto> getInvestorPortalFundsChartPerformance(
      Date calculationDate, Long... investorId);


}
