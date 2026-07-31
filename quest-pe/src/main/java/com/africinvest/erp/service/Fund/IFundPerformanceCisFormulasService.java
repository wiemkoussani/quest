package com.africinvest.erp.service.Fund;

import com.africinvest.erp.dto.fund.FundSummaryCisIndicators;
import com.africinvest.erp.dto.fund.FundSummaryInvestorIndicators;

public interface IFundPerformanceCisFormulasService {

  public FundSummaryCisIndicators calculateFundSummaryCisIndicators(
      FundSummaryInvestorIndicators fundSummaryInvestorIndicators);

  public void initialize(FundSummaryCisIndicators cisIndicatorsDto);

}
