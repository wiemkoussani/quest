package com.africinvest.erp.service.Deal;

import com.africinvest.erp.dto.deal.StakeholderDto;

public interface IDealStakeholderService {
  public void deleteDealStakeholder(Long stakeholderId, Long dealId);

  public StakeholderDto saveDealStakeholder(Long dealId, StakeholderDto stakeholderDto);

}
