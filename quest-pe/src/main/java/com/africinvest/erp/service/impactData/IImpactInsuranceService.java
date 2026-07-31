package com.africinvest.erp.service.impactData;

import com.africinvest.erp.dto.impactData.ImpactInsuranceDto;

public interface IImpactInsuranceService {

  public ImpactInsuranceDto getImpactInsuranceById(Long id);

  public ImpactInsuranceDto getComparatorImpactInsurance(Long companyId, Integer year);

}
