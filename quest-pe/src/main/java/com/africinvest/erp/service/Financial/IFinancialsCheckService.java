package com.africinvest.erp.service.Financial;

public interface IFinancialsCheckService {
  public boolean checkFinancialExistence(Long dealId, Long financialSectorId, Integer year);

  boolean checkFinancialExistenceByCompany(Long companyId, Long financialSectorId, Integer year);

}
