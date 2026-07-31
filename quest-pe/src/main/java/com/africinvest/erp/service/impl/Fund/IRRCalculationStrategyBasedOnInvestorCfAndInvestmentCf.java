package com.africinvest.erp.service.impl.Fund;

import com.africinvest.erp.domain.fund.PartialCashflow;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.utils.CalculationUtils;
import com.africinvest.utils.comparators.PartialCashflowComparator;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class IRRCalculationStrategyBasedOnInvestorCfAndInvestmentCf extends
    GrossAndNetIrrCalculationStrategy {

  private List<PartialCashflow> investorCashflows;
  private Map<Investor, PartialCashflow> residualInvestorCashflows;
  private List<PartialCashflow> cashflowsAndLastValo;

  public IRRCalculationStrategyBasedOnInvestorCfAndInvestmentCf(
      List<PartialCashflow> investorCashflows,
      Map<Investor, PartialCashflow> residualInvestorCashflows,
      List<PartialCashflow> cashflowsAndLastValo) {
    this.investorCashflows = investorCashflows;
    this.residualInvestorCashflows = residualInvestorCashflows;
    this.cashflowsAndLastValo = cashflowsAndLastValo;
  }

  @Override
  public Map<String, Double> calculateGrossAndNetIrr() {
    Comparator<PartialCashflow> partialCashflowComparator = new PartialCashflowComparator();
    Collections.sort(cashflowsAndLastValo, partialCashflowComparator);
    Double grossIrr = CalculationUtils.calculateIRR(cashflowsAndLastValo);
    investorCashflows.addAll(residualInvestorCashflows.values());
    Collections.sort(investorCashflows, partialCashflowComparator);
    Double netIrr = CalculationUtils.calculateIRR(investorCashflows);
    Map<String, Double> irrMap = new HashMap<>();
    irrMap.put("grossIrr", grossIrr);
    irrMap.put("netIrr", netIrr);
    return irrMap;
  }
}
