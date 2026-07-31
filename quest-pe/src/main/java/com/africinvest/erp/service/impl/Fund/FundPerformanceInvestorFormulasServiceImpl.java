package com.africinvest.erp.service.impl.Fund;

import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.fund.FundShareholding;
import com.africinvest.erp.dto.fund.FundSummaryFpsIndicators;
import com.africinvest.erp.dto.fund.FundSummaryInvestorIndicators;
import com.africinvest.erp.dto.fund.FundSummaryPortfolioIndicators;
import com.africinvest.erp.repository.notice.DrawdownSubTypeRecordRepository;
import com.africinvest.erp.service.Fund.IFundPerformanceInvestorFormulasService;
import com.africinvest.utils.formatters.NumericFormatter;
import java.util.Date;
import java.util.Map;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FundPerformanceInvestorFormulasServiceImpl implements
    IFundPerformanceInvestorFormulasService {

  private final boolean NAV_BASED_ON_CALCULATED_ASSETS_LIABILITIES = true;
  private final DrawdownSubTypeRecordRepository drawdownSubTypeRecordRepository;
  private FundSummaryInvestorIndicators fundSummaryInv;

  private FundSummaryInvestorIndicators calculateNetCapitalContributed() {
    double netCapitalContributed =
        Math.abs(fundSummaryInv.getPaidIn()) - fundSummaryInv.getDistributed();
    fundSummaryInv.setNetCapitalContributed(netCapitalContributed);
    return fundSummaryInv;
  }


  private FundSummaryInvestorIndicators calculateTotalValue() {
    double totalValue = fundSummaryInv.getDistributed() + fundSummaryInv.getResidualValue();
    fundSummaryInv.setTotalValue(NumericFormatter.formatAmount(totalValue));
    return fundSummaryInv;
  }

  private FundSummaryInvestorIndicators calculateDistributed(Date calculationDate, Long fundId) {
    double distributed =
        drawdownSubTypeRecordRepository.SumOfDistributionsByFundIdBeforeDate(fundId,
            calculationDate).orElse(0d) * (-1);
    fundSummaryInv.setDistributed(NumericFormatter.formatAmount(distributed));
    return fundSummaryInv;
  }

  private FundSummaryInvestorIndicators calculateDistributed(
      Map<String, Object> mainIndicatorsAndInvestorCashflowsAndResidualInvestorCashflows) {
    double distributed = (Double) mainIndicatorsAndInvestorCashflowsAndResidualInvestorCashflows
        .get("distributed");
    fundSummaryInv.setDistributed(NumericFormatter.formatAmount(distributed));
    return fundSummaryInv;
  }

  private FundSummaryInvestorIndicators calculatePaidIn(Date calculationDate, Long fundId) {
    double paidIn = drawdownSubTypeRecordRepository.SumOfContributionsByFundIdBeforeDate(fundId,
        calculationDate).orElse(0d);
    fundSummaryInv.setPaidIn(NumericFormatter.formatAmount(paidIn));
    return fundSummaryInv;
  }

  private FundSummaryInvestorIndicators calculatePaidIn(
      Map<String, Object> mainIndicatorsAndInvestorCashflowsAndResidualInvestorCashflows) {

    double paidIn = (Double) mainIndicatorsAndInvestorCashflowsAndResidualInvestorCashflows.get(
        "paidIn");
    fundSummaryInv.setPaidIn(NumericFormatter.formatAmount(paidIn));
    return fundSummaryInv;
  }

  private FundSummaryInvestorIndicators calculateRemainingAvailableForDrawdown() {
    double remainingAvailableForDrawdown =
        Math.abs(fundSummaryInv.getTotalCommitments()) - fundSummaryInv.getPaidIn();
    fundSummaryInv.setRemainingAvailableForDrawdown(remainingAvailableForDrawdown);
    return fundSummaryInv;
  }

  private FundSummaryInvestorIndicators calculateTotalCommitment(Fund fund, Date calculationDate) {
    Set<FundShareholding> shareholders = fund.getShareholders();
    double totalCommitted = 0;
    for (FundShareholding shareholding : shareholders) {
      if (shareholding.getClosingDate().getTime() <= calculationDate.getTime()) {
        totalCommitted += shareholding.getCommitment();
      }
    }
    fundSummaryInv.setTotalCommitments(NumericFormatter.formatAmount(totalCommitted));
    return fundSummaryInv;
  }


  private FundSummaryInvestorIndicators calculateResidualValue(
      FundSummaryFpsIndicators fundSummaryFps,
      FundSummaryPortfolioIndicators fundSummaryPtf) {
    double residualValue;
    if (NAV_BASED_ON_CALCULATED_ASSETS_LIABILITIES) {
      residualValue = fundSummaryFps.getNavAl();

    } else {
      residualValue = fundSummaryFps.getOtherAssets() + fundSummaryFps.getLiabilities()
          + fundSummaryPtf.getFairValue();
    }
    fundSummaryInv.setResidualValue(NumericFormatter.formatAmount(residualValue));
    return fundSummaryInv;
  }

  private FundSummaryInvestorIndicators calculateXpi() {
    float dpi = 0, rvpi = 0, tvpi = 0;
    double paidIn = fundSummaryInv.getPaidIn();
    if (Math.abs(fundSummaryInv.getPaidIn()) > 0) {
      dpi = Math.abs((float) (fundSummaryInv.getDistributed() / paidIn));
      rvpi = Math.abs((float) (fundSummaryInv.getResidualValue() / paidIn));
      tvpi = dpi + rvpi;
    }
    fundSummaryInv.setDpi(NumericFormatter.formatRateFloat(dpi));
    fundSummaryInv.setRvpi(NumericFormatter.formatRateFloat(rvpi));
    fundSummaryInv.setTvpi(NumericFormatter.formatRateFloat(tvpi));
    return fundSummaryInv;
  }


  @Override
  public FundSummaryInvestorIndicators calculateFundSummaryInvestorIndicators(
      FundSummaryFpsIndicators fundSummaryFpsIndicators,
      FundSummaryPortfolioIndicators fundSummaryPortfolioIndicators,
      Map<String, Object> mainIndicatorsAndInvestorCashflowsAndResidualInvestorCashflows,
      Date calculationDate,
      Fund fund) {
    this.calculateTotalCommitment(fund, calculationDate);
    if (mainIndicatorsAndInvestorCashflowsAndResidualInvestorCashflows != null) {
      this.calculatePaidIn(mainIndicatorsAndInvestorCashflowsAndResidualInvestorCashflows);
      this.calculateDistributed(mainIndicatorsAndInvestorCashflowsAndResidualInvestorCashflows);
    } else {
      this.calculatePaidIn(calculationDate, fund.getId());
      this.calculateDistributed(calculationDate, fund.getId());
    }
    this.calculateResidualValue(fundSummaryFpsIndicators, fundSummaryPortfolioIndicators);
    this.calculateTotalValue();
    this.calculateXpi();
    this.calculateRemainingAvailableForDrawdown();
    this.calculateNetCapitalContributed();
    return fundSummaryInv;

  }

  public void initialize(FundSummaryInvestorIndicators fundSummaryInv) {
    this.fundSummaryInv = fundSummaryInv;
  }


}
