package com.africinvest.erp.service.Financial;

import com.africinvest.erp.dto.financial.FinancialClassicDto;

public interface IFinancialClassicService {

  public FinancialClassicDto getFinancialClassicById(Long id);

  public FinancialClassicDto getComparatorFinancialClassic(Long companyId, Integer year,
      String report);

}
