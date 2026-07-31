package com.africinvest.erp.service.Fund;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.deal.DealPortfolioFilterDto;
import com.africinvest.erp.repository.specification.InPortfolioDealSpecification;

public interface IPortfolioSpecificationProvider {
  public InPortfolioDealSpecification getInPortfolioDealSpecification(
      DealPortfolioFilterDto filter,
      String displayedFollowOn,
      String portfolioType,
      SpecificationConfig specificationConfig);
}
