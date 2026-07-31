package com.africinvest.erp.service.impl.Fund;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.fundRaising.FundRaisingFilterDto;
import com.africinvest.erp.repository.specification.FundRaisingSpecification;

public interface IFundRaisingSpecificationProvider {

  FundRaisingSpecification getFundRaisingSpecification(
      FundRaisingFilterDto filter, SpecificationConfig specificationConfig);
}
  