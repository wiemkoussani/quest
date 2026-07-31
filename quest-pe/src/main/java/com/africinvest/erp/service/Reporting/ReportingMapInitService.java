package com.africinvest.erp.service.Reporting;

import com.africinvest.erp.domain.fund.FundCashflow;
import com.africinvest.erp.domain.shareholding.Shareholding;
import com.africinvest.erp.dto.shareholding.ShareholdingDto;

import java.util.Map;
import java.util.Set;

public interface ReportingMapInitService {

  public void initializeDataMaps();

  public Map<ShareholdingDto, Shareholding> getShareholdingMap();

  public Map<Long, Set<FundCashflow>> getFundCashflowsMap();

  public Map<Long, Long> getSharesByCompanyMap();
}
