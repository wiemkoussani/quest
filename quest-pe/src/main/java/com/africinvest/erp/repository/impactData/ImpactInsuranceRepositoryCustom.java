package com.africinvest.erp.repository.impactData;

import com.africinvest.erp.domain.impactData.ImpactInsurance;
import java.util.List;

public interface ImpactInsuranceRepositoryCustom {

  public List<ImpactInsurance> findImpactDataInsuranceCustom(List<Long> sectors,
      List<Long> countries,
      List<Long> companies, List<Long> funds, List<Integer> years);
}
