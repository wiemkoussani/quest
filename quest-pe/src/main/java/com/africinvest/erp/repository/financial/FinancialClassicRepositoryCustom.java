package com.africinvest.erp.repository.financial;

import com.africinvest.erp.domain.financial.FinancialClassic;
import java.util.List;

public interface FinancialClassicRepositoryCustom {

  public List<FinancialClassic> findFinancialClassicCustom(List<Long> sectors, List<Long> countries,
      List<Long> companies, List<Long> funds, List<Integer> years, List<String> quarter);
}
