package com.africinvest.erp.service.impl.Fund;

import com.africinvest.erp.dto.fund.FundSummaryFpsIndicators;
import com.africinvest.erp.dto.fund.FundSummaryPortfolioIndicators;
import com.africinvest.erp.dto.fund.ValuationParametersDto;
import com.africinvest.erp.service.Fund.IFundPerformanceFpsFormulasService;
import org.springframework.stereotype.Service;


@Service
public class FundPerformanceFpsFormulasServiceImpl implements IFundPerformanceFpsFormulasService {


  private boolean NAV_BASED_ON_CALCULATED_ASSETS_LIABILITIES = true;

  private FundSummaryFpsIndicators fundSummaryFps;


  private FundSummaryFpsIndicators calculateOtherAssets(
      ValuationParametersDto valuationParameters) {
    double otherAssets;
    if (NAV_BASED_ON_CALCULATED_ASSETS_LIABILITIES) {
      otherAssets = fundSummaryFps.getReceivablesAndRepayments()
          + fundSummaryFps.getCapitalisationOfFormationExpenses()
          + fundSummaryFps.getCashAndCashEquivalents();
    } else {
      otherAssets = valuationParameters.getOtherAssets();
    }
    fundSummaryFps.setOtherAssets(otherAssets);
    return fundSummaryFps;
  }

  private FundSummaryFpsIndicators calculateLiabilities(
      ValuationParametersDto valuationParametersDto) {
    double liabilities;
    if (NAV_BASED_ON_CALCULATED_ASSETS_LIABILITIES) {
      liabilities = -fundSummaryFps.getLiabilities();
    } else {
      liabilities = valuationParametersDto.getOtherLiabilities();
    }
    fundSummaryFps.setLiabilities(liabilities);
    return fundSummaryFps;
  }

  private FundSummaryFpsIndicators calculateNavAl(FundSummaryPortfolioIndicators fundSummaryPtf) {
    double navAl = fundSummaryPtf.getFairValue() + fundSummaryFps.getOtherAssets()
        + fundSummaryFps.getLiabilities();
    fundSummaryFps.setNavAl(navAl);
    return fundSummaryFps;
  }


  @Override
  public FundSummaryFpsIndicators calculateFundSummaryFpsIndicators(
      ValuationParametersDto valuationParametersDto,
      FundSummaryPortfolioIndicators fundSummaryPortfolioIndicators) {
    this.calculateOtherAssets(valuationParametersDto);
    this.calculateLiabilities(valuationParametersDto);
    this.calculateNavAl(fundSummaryPortfolioIndicators);
    return fundSummaryFps;

  }

  public void initialize(FundSummaryFpsIndicators fundSummaryFps) {
    this.fundSummaryFps = fundSummaryFps;
  }


}
