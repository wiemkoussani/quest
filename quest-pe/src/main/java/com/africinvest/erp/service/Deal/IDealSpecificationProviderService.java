package com.africinvest.erp.service.Deal;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.deal.DealFilterDto;
import com.africinvest.erp.repository.specification.DealSpecification;

public interface IDealSpecificationProviderService {
  DealSpecification getDealSpecification(
      DealFilterDto filter,
      String dealStatus,
      String displayedFollowOn,
      SpecificationConfig specificationConfig);
}
