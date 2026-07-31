package com.africinvest.erp.service.searchHistory;

import java.util.List;

public interface ISavedHistory {
  public void saveSearchForEntity(Long entityId,String type);
  public List<Object> getAllSearchHistory();
}
