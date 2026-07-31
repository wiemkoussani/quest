package com.africinvest.erp.service.impactData;

import com.africinvest.erp.dto.impactData.ImpactBankingDto;

public interface IImpactBankingService {

  public ImpactBankingDto getImpactBankingById(Long id);

  public ImpactBankingDto getComparatorImpactBanking(Long companyId, Integer year);

}
