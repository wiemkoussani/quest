package com.africinvest.erp.controller.deal;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.company.AlertDto;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.service.Company.IAlertService;
import com.africinvest.erp.service.portfolio.IPortfolioAlertsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/deals")
public class DealAlertsController {

  private final IAlertService alertService;
  private final IPortfolioAlertsService portfolioAlertService;


  @PostMapping(value = "/alerts/{dealId}")
  public ResponseEntity<AlertDto> saveCompanyAlert(@PathVariable Long dealId,
                                                   @RequestBody AlertDto alert) {
    try {
      return new ResponseEntity<>(portfolioAlertService.saveAlertAndNotifyDealTeam(alert),
          HttpStatus.CREATED);
    } catch (DealNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @GetMapping(value = "/alerts/{dealId}")
  public ResponseEntity<ResultListWrapper<AlertDto>> getDealCompanyAlerts(@PathVariable Long dealId,
                                                                          @RequestParam(name = "page", required = false, defaultValue = "1") int page,
                                                                          @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
                                                                          @RequestParam(name = "displayAlertsParam", required = false, defaultValue = "All") String displayAlertsParam) {
    try {
      return new ResponseEntity<>(
          alertService.getDealAlerts(dealId, page, itemPerPage, displayAlertsParam), HttpStatus.OK);
    } catch (DealNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

}
