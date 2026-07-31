package com.africinvest.erp.repository.impactData;

import com.africinvest.erp.domain.impactData.ImpactData;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.impactData.ImpactFilter;
import java.util.List;
import org.springframework.data.domain.Pageable;

public interface ImpactRepositoryCustom {

  public ResultListWrapper<ImpactData> findImpactCustom(ImpactFilter impactParameters,
      List<Long> locations,
      List<Long> funds, List<Long> companies, Pageable pageable, boolean isPageable);
}
