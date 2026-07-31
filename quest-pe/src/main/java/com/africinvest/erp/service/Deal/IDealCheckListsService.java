package com.africinvest.erp.service.Deal;

import com.africinvest.erp.dto.checklist.CheckListDto;

import java.util.List;

public interface IDealCheckListsService {
/// Deprecated
  public List<CheckListDto> getDealCheckLists(Long dealId);
}
