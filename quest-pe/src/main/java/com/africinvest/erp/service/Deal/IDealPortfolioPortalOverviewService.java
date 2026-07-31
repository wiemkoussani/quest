package com.africinvest.erp.service.Deal;

import com.africinvest.erp.dto.deal.OverviewDealDto;
import com.africinvest.erp.dto.reporting.BoardPortalDto;

public interface IDealPortfolioPortalOverviewService {
  public OverviewDealDto getOverview(Long dealId);

  BoardPortalDto getBoardOfDirectors(Long dealId);

}
