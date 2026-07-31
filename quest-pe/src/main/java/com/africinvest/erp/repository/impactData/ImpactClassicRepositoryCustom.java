package com.africinvest.erp.repository.impactData;

import com.africinvest.erp.domain.impactData.ImpactClassic;
import java.util.List;

public interface ImpactClassicRepositoryCustom {

  public List<ImpactClassic> findImpactDataClassicCustom(List<Long> sectors, List<Long> countries,
      List<Long> companies, List<Long> funds, List<Integer> years);
}
