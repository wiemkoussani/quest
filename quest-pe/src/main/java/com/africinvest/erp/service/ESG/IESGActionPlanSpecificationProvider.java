package com.africinvest.erp.service.ESG;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.esg.ESGActionPlanFilterDto;
import com.africinvest.erp.repository.specification.ActionPlanSpecification;

public interface IESGActionPlanSpecificationProvider {
  ActionPlanSpecification getActionPlanSpecification(
      ESGActionPlanFilterDto filter, SpecificationConfig specificationConfig);
}
