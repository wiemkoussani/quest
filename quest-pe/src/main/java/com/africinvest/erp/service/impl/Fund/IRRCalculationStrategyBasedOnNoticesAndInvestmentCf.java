package com.africinvest.erp.service.impl.Fund;

import com.africinvest.erp.domain.fund.PartialCashflow;
import com.africinvest.erp.domain.fund.ValuationHistory;
import com.africinvest.utils.CalculationUtils;
import com.africinvest.utils.comparators.PartialCashflowComparator;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class IRRCalculationStrategyBasedOnNoticesAndInvestmentCf extends
    GrossAndNetIrrCalculationStrategy {

  private List<PartialCashflow> investorCashflows;
  private ValuationHistory lastFundValuation;
  private List<PartialCashflow> cashflowsAndLastValo;

  public IRRCalculationStrategyBasedOnNoticesAndInvestmentCf(
      List<PartialCashflow> investorCashflows,
      ValuationHistory lastFundValuation,
      List<PartialCashflow> cashflowsAndLastValo) {
    this.investorCashflows = investorCashflows;
    this.lastFundValuation = lastFundValuation;
    this.cashflowsAndLastValo = cashflowsAndLastValo;
  }

  @Override
  public Map<String, Double> calculateGrossAndNetIrr() {
    Comparator<PartialCashflow> partialCashflowComparator = new PartialCashflowComparator();
    Collections.sort(cashflowsAndLastValo, partialCashflowComparator);
    Double grossIrr = CalculationUtils.calculateIRR(cashflowsAndLastValo);

    if (lastFundValuation != null) {
      investorCashflows.add(new PartialCashflow(lastFundValuation.getCalculationDate(),
          lastFundValuation.getResidualValue()));
    }
    Collections.sort(investorCashflows, partialCashflowComparator);
    Double netIrr = CalculationUtils.calculateIRR(investorCashflows);
    Map<String, Double> irrMap = new HashMap<>();
    irrMap.put("grossIrr", grossIrr);
    irrMap.put("netIrr", netIrr);
    return irrMap;
  }
}
