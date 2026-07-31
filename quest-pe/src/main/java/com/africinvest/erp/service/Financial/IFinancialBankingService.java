package com.africinvest.erp.service.Financial;

import com.africinvest.erp.dto.financial.FinancialBankingDto;

public interface IFinancialBankingService {

  public FinancialBankingDto getFinancialBankingById(Long id);

  public FinancialBankingDto getComparatorFinancialBanking(Long companyId, Integer year,
      String report);

}
