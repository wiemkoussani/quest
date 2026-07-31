package com.africinvest.utils;

import com.africinvest.erp.config.IRRCalculationConstants;
import com.africinvest.erp.domain.fund.PartialCashflow;
import com.africinvest.utils.comparators.PartialCashflowComparator;
import com.africinvest.utils.constants.TimeConstants;
import com.africinvest.utils.formatters.NumericFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class CalculationUtils {

  public static final double IRR_CALCULATION_FACTOR = 100d;
  public static final int ROUNDING_PRECISION = 2;
  public static final int DEFAULT_MAX_ITERATIONS = 1000;
  public static final int DIVISOR = 2;

  private static double calculateNPV(List<PartialCashflow> cashflows, final double x) {
    double sum = 0;
    for (int i = 0; i < cashflows.size(); i++) {
      PartialCashflow currentCashflow = cashflows.get(i);
      PartialCashflow initialCashflow = cashflows.get(0);
      long diffDates = (currentCashflow.getDate().getTime() - initialCashflow.getDate().getTime())
          / TimeConstants.DAY;
      double pow = (double) diffDates / TimeConstants.DAYS_IN_YEAR;
      double sumItem = cashflows.get(i).getAmount() / (Math.pow((1 + x), pow));
      sum += sumItem;
    }
    return sum;
  }

  //
  // public static double calculateIRR(List<PartialCashflow> cashflows,
  // final double left, final double right, final double tolerance) {
  // double x = 0;
  // double dx = 0;
  // if (cashflows.isEmpty())
  // return 0;
  // else if (Math.abs(right - left) < tolerance)
  // return (left + right) / 2;
  // else {
  // x = (left + right) / 2;
  // dx = right - left;
  // // System.out.println("error: " + dx);
  // if (calculateNPV(cashflows, left) * calculateNPV(cashflows, x) > 0)
  // // on same side
  // return calculateIRR(cashflows, x, right, tolerance);
  // else
  // // opposite side
  // return calculateIRR(cashflows, left, x, tolerance);
  // }
  //
  // }
  public static Double calculateIRR(List<PartialCashflow> cashflows) {
    Comparator<PartialCashflow> partialCashflowComparator = new PartialCashflowComparator();
    List<PartialCashflow> uniqueDatesCashflowList = cashflows.stream().collect(
            Collectors.groupingBy(PartialCashflow::getDate,
                Collectors.summingDouble(PartialCashflow::getAmount)))
        .entrySet().stream().map(e -> new PartialCashflow(e.getKey(), e.getValue()))
        .sorted(partialCashflowComparator).collect(Collectors.toList());
    Double irrResult = calculateIRR(uniqueDatesCashflowList,
        IRRCalculationConstants.MIN_IRR_POSSIBLE_VALUE,
        IRRCalculationConstants.MAX_IRR_POSSIBLE_VALUE,
        IRRCalculationConstants.TOLERANCE_IRR_CALCULATION);
    Double irrValue =
        irrResult == null ? null : NumericFormatter.roundAsDouble(irrResult * IRR_CALCULATION_FACTOR, ROUNDING_PRECISION);
    return irrValue;
  }

  public static Double calculateIRR(List<PartialCashflow> cashflows, final double left,
      final double right,
      final double tolerance) {
    double m, a = left, b = right;
    boolean posCfExistence = false, negCfExistence = false;
    int iter = 0;
    double amount;

    for (int i = 0; i < cashflows.size(); i++) {
      PartialCashflow currentCashflow = cashflows.get(i);
      amount = currentCashflow.getAmount();
      if (!posCfExistence) {
        posCfExistence = amount > 0;
      }
      if (!negCfExistence) {
        negCfExistence = amount < 0;
      }
      if (posCfExistence && negCfExistence) {
        break;
      }
    }

    if (!posCfExistence || !negCfExistence) {
      return null;
    }

    while (Math.abs(b - a) > tolerance) {
      iter++;
      if (iter == DEFAULT_MAX_ITERATIONS) {
        break;
      }
      m = (a + b) / DIVISOR;
      if (calculateNPV(cashflows, m) * calculateNPV(cashflows, b) > 0) {
        b = m;
      } else {
        a = m;
      }

    }
    if (iter == DEFAULT_MAX_ITERATIONS || cashflows.isEmpty()) {
      return null;
    }
    return b;
  }

}
