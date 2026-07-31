package com.africinvest.erp.service.impactData;

import com.africinvest.erp.dto.impactData.ImpactClassicDto;

public interface IImpactClassicService {

  public ImpactClassicDto getImpactClassicById(Long id);

  public ImpactClassicDto getComparatorImpactClassic(Long companyId, Integer year);

}
