package com.africinvest.erp.service.dealAndCompany;

import com.africinvest.erp.dto.CompanyHoldingDetailsDto;
import com.africinvest.erp.dto.deal.HeldHistoryDto;
import com.africinvest.erp.exception.custom.DealNotFoundException;

import jakarta.transaction.Transactional;
import java.util.List;

public interface IDealCompanyHoldingService {

  CompanyHoldingDetailsDto getHoldingDetails(Long companyId, Integer revisionId)
      throws DealNotFoundException;

  void saveHoldingDetails(Long companyId, CompanyHoldingDetailsDto companyHoldingDetailsDto);

  @Transactional
  HeldHistoryDto saveHeldHistory(Long dealId, HeldHistoryDto dto)
      throws DealNotFoundException;

  List<HeldHistoryDto> getHeldHistoriesByDeal(Long dealId);
}
