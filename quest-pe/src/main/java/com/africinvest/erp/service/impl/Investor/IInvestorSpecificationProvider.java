package com.africinvest.erp.service.impl.Investor;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.investor.InvestorFilterDto;
import com.africinvest.erp.repository.specification.InvestorSpecification;

public interface IInvestorSpecificationProvider {
  InvestorSpecification getInvestorSpecification(
      InvestorFilterDto filter, SpecificationConfig specificationConfig);
}
