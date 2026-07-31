package com.africinvest.erp.service.Financial;

import com.africinvest.erp.dto.financial.FinancialInsuranceDto;

public interface IFinancialInsuranceService {

  public FinancialInsuranceDto getFinancialInsuranceById(Long id);

  public FinancialInsuranceDto getComparatorFinancialInsurance(Long companyId, Integer year,
      String report);

}
