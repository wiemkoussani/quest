package com.africinvest.erp.repository.impactData;

import com.africinvest.erp.domain.impactData.ImpactBanking;
import java.util.List;

public interface ImpactBankingRepositoryCustom {

  public List<ImpactBanking> findImpactDataBankingCustom(List<Long> sectors, List<Long> countries,
      List<Long> companies, List<Long> funds, List<Integer> years);
}
