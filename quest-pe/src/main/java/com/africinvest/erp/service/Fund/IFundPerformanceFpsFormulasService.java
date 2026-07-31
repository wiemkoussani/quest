package com.africinvest.erp.service.Fund;

import com.africinvest.erp.dto.fund.FundSummaryFpsIndicators;
import com.africinvest.erp.dto.fund.FundSummaryPortfolioIndicators;
import com.africinvest.erp.dto.fund.ValuationParametersDto;


public interface IFundPerformanceFpsFormulasService {


  public FundSummaryFpsIndicators calculateFundSummaryFpsIndicators(
      ValuationParametersDto valuationParametersDto,
      FundSummaryPortfolioIndicators fundSummaryPortfolioIndicators);

  public void initialize(FundSummaryFpsIndicators fundSummaryFps);


}
