package com.africinvest.erp.repository.financial;

import com.africinvest.erp.domain.financial.FinancialInsurance;
import java.util.List;

public interface FinancialInsuranceRepositoryCustom {

  public List<FinancialInsurance> findFinancialInsuranceCustom(List<Long> sectors,
      List<Long> countries,
      List<Long> companies, List<Long> funds, List<Integer> years, List<String> quarter);
}
