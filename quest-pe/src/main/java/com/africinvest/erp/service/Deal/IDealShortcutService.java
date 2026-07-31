package com.africinvest.erp.service.Deal;

import com.africinvest.erp.dto.deal.DealShortcutDto;
import com.africinvest.erp.exception.custom.DealNotFoundException;

public interface IDealShortcutService {

  public DealShortcutDto getDealShortcut(Long dealId, Integer revisionNumber)
      throws DealNotFoundException;

  public DealShortcutDto saveDealShortCut(DealShortcutDto dealShortcutDto)
      throws DealNotFoundException;
}
