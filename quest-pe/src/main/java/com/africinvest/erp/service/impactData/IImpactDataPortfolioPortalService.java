package com.africinvest.erp.service.impactData;

import com.africinvest.erp.dto.impactData.ImpactPortalDto;

import java.util.List;

public interface IImpactDataPortfolioPortalService {

  List<ImpactPortalDto> getImpacts(Long dealId);

}
