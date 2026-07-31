package com.africinvest.erp.service.Commons;

import java.util.List;
import java.util.Map;

public interface IGlobalSearchResultService {

  public Map<String, List<Object>> getResultOfGlobalSearch(String name, boolean isPartial,
      boolean investorPortalSearch) throws InterruptedException;

  public Map<String, List<Object>> getResultOfInvestorGlobalSearch(String name, boolean isPartial)
      throws InterruptedException;
}
