package com.africinvest.erp.service.Company;

import jakarta.transaction.Transactional;

public interface ICompanyInvestorService {

  @Transactional
  void removeCompanyInvestor(Long investorId);
}
