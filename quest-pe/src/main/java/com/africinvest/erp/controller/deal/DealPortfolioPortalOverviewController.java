package com.africinvest.erp.controller.deal;

import com.africinvest.erp.dto.deal.OverviewDealDto;
import com.africinvest.erp.dto.reporting.BoardPortalDto;
import com.africinvest.erp.service.Deal.IDealPortfolioPortalOverviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/portal-deals/inv-portal/overview")
public class DealPortfolioPortalOverviewController {
  
  private final IDealPortfolioPortalOverviewService dealPortfolioPortalOverviewService;


  @GetMapping(value = "/{dealId}")
  public ResponseEntity<OverviewDealDto> getPortalDealOverview(@PathVariable Long dealId) {
    return new ResponseEntity<>(
        dealPortfolioPortalOverviewService.getOverview(dealId), HttpStatus.OK);
  }

  @GetMapping(value = "/board/{dealId}")
  public ResponseEntity<BoardPortalDto> getPortalBoardsOverview(@PathVariable Long dealId) {
    return new ResponseEntity<>(
        dealPortfolioPortalOverviewService.getBoardOfDirectors(dealId), HttpStatus.OK);
  }

}
