package com.africinvest.erp.service.Deal;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.dto.deal.DealSourceDto;
import java.util.Set;

public interface IDealSourceService {

  Set<DealSourceDto> getDealSourcesByDealId(Long dealId);

  DealSourceDto saveDealSourceAndUpdateDeal(Long dealId, DealSourceDto dealSourceDto);

  void saveDealSources(Deal deal, Set<DealSourceDto> dealSourceDtos);

  void deleteDealSource(Long dealSourceId, Long dealId);
}
