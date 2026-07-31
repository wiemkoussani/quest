package com.africinvest.erp.service.impactData;

public interface IImpactDataCheckService {
  public boolean checkImpactDataExistence(Long dealId, Integer year);

  boolean checkCompanyImpactDataExistence(Long companyId, Integer year);

}
