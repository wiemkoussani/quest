package com.africinvest.erp.repository.financial;

import com.africinvest.erp.domain.financial.FinancialBanking;
import java.util.List;

public interface FinancialBankingRepositoryCustom {

  public List<FinancialBanking> findFinancialBankingCustom(List<Long> sectors, List<Long> countries,
      List<Long> companies, List<Long> funds, List<Integer> years, List<String> quarter);

}
