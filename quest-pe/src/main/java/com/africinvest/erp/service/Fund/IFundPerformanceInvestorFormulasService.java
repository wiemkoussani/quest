package com.africinvest.erp.service.Fund;

import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.dto.fund.FundSummaryFpsIndicators;
import com.africinvest.erp.dto.fund.FundSummaryInvestorIndicators;
import com.africinvest.erp.dto.fund.FundSummaryPortfolioIndicators;
import java.util.Date;
import java.util.Map;

public interface IFundPerformanceInvestorFormulasService {


  public FundSummaryInvestorIndicators calculateFundSummaryInvestorIndicators(
      FundSummaryFpsIndicators fundSummaryFpsIndicators,
      FundSummaryPortfolioIndicators fundSummaryPortfolioIndicators,
      Map<String, Object> mainIndicatorsAndInvestorCashflowsAndResidualInvestorCashflows,
      Date calculationDate,
      Fund fund);

  public void initialize(FundSummaryInvestorIndicators fundSummaryInv);

}
