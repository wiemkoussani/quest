package com.africinvest.erp.service.Parameter;

import com.africinvest.erp.dto.financial.FinancialAndImpactParametersDto;

public interface IFinancialAndImpactParameterService {
  public FinancialAndImpactParametersDto getFinancialAndImpactParameters(Long dealId);

  FinancialAndImpactParametersDto getFinancialAndImpactParametersByCompany(Long companyId);

}
