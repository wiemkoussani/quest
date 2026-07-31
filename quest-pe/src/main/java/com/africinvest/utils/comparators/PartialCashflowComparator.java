package com.africinvest.utils.comparators;

import com.africinvest.erp.domain.fund.PartialCashflow;
import java.util.Comparator;

public class PartialCashflowComparator implements Comparator<PartialCashflow> {

  @Override
  public int compare(PartialCashflow o1, PartialCashflow o2) {
    if (o1.getDate().getTime() == o2.getDate().getTime()) {
      return 0;
    } else if (o1.getDate().getTime() > o2.getDate().getTime()) {
      return 1;
    }

    return -1;
  }
}
