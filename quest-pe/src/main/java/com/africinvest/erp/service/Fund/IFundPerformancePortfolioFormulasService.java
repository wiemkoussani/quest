package com.africinvest.erp.service.Fund;

import com.africinvest.erp.dto.fund.FundSummaryPortfolioIndicators;
import com.africinvest.erp.exception.IllegalStatementException;
import java.util.Date;

public interface IFundPerformancePortfolioFormulasService {

  public FundSummaryPortfolioIndicators calculateFundSummaryPortfolioIndicators(Long fundId,
      Date calculationDate) throws IllegalStatementException;

  public void initialize(FundSummaryPortfolioIndicators fundSummaryPtf);


}
