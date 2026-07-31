package com.africinvest.erp.service.Commons;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.FeesFilterDto;
import com.africinvest.erp.repository.specification.FeesSpecification;

public interface IFeesSpecificationProvider {
  FeesSpecification getFeesSpecification(
      FeesFilterDto filter, SpecificationConfig specificationConfig);
}
