package com.africinvest.erp.service.impl.Fund;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.fund.FundCashflowFilterDto;
import com.africinvest.erp.repository.specification.FundCashflowSpecification;

public interface IFundCashflowSpecificationProvider {
  FundCashflowSpecification getCashflowSpecification(
      FundCashflowFilterDto filter, SpecificationConfig specificationConfig);
}
