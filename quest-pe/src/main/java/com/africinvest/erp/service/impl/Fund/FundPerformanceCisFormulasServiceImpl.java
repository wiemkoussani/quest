package com.africinvest.erp.service.impl.Fund;


import com.africinvest.erp.dto.fund.FundSummaryCisIndicators;
import com.africinvest.erp.dto.fund.FundSummaryInvestorIndicators;
import com.africinvest.erp.service.Fund.IFundPerformanceCisFormulasService;
import org.springframework.stereotype.Service;


@Service
public class FundPerformanceCisFormulasServiceImpl implements IFundPerformanceCisFormulasService {

  private FundSummaryCisIndicators fundSummaryCisIndicators;

  private FundSummaryCisIndicators calculateNetOperatingExpenses() {
    double netOperatingExpenses = fundSummaryCisIndicators.getNetOperatingExpenses() +
        fundSummaryCisIndicators.getTransactionCost()
        - fundSummaryCisIndicators.getTotalOperatingExpenses();
    fundSummaryCisIndicators.setNetOperatingExpenses(netOperatingExpenses);
    return fundSummaryCisIndicators;
  }

  private FundSummaryCisIndicators calculateRealizedPtfGL() {
    double realizedPtfGL = fundSummaryCisIndicators.getRealizedPtfGL() +
        fundSummaryCisIndicators.getRealizedGainsLosses()
        + fundSummaryCisIndicators.getInterestIncome() +
        fundSummaryCisIndicators.getDividendIncome()
        + fundSummaryCisIndicators.getForeignExchangeDifference() +
        fundSummaryCisIndicators.getEqualisationIncome();
    fundSummaryCisIndicators.setRealizedPtfGL(realizedPtfGL);
    return fundSummaryCisIndicators;
  }

  private FundSummaryCisIndicators calculateUnrealizedPtfGL() {
    double unrealizedPtfGL = fundSummaryCisIndicators.getUnrealizedPtfGL()
        + fundSummaryCisIndicators.getOtherNetChangesInFvOfFinancialAssets();
    fundSummaryCisIndicators.setUnrealizedPtfGL(unrealizedPtfGL);
    return fundSummaryCisIndicators;
  }

  private FundSummaryCisIndicators calculateNavPTF(FundSummaryInvestorIndicators fundSumaryInv) {
    double navPTF = fundSumaryInv.getNetCapitalContributed()
        + fundSummaryCisIndicators.getNetOperatingExpenses() +
        fundSummaryCisIndicators.getRealizedPtfGL() + fundSummaryCisIndicators.getUnrealizedPtfGL();
    fundSummaryCisIndicators.setNavPTF(navPTF);
    return fundSummaryCisIndicators;
  }

  @Override
  public FundSummaryCisIndicators calculateFundSummaryCisIndicators(
      FundSummaryInvestorIndicators fundSummaryInvestorIndicators) {
    this.calculateNetOperatingExpenses();
    this.calculateRealizedPtfGL();
    this.calculateUnrealizedPtfGL();
    this.calculateNavPTF(fundSummaryInvestorIndicators);
    return fundSummaryCisIndicators;
  }

  public void initialize(FundSummaryCisIndicators cisIndicatorsDto) {
    this.fundSummaryCisIndicators = cisIndicatorsDto;
  }

}
