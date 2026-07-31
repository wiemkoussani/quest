package com.africinvest.erp.controller.portfolio;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.company.AlertDto;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.service.portfolio.IPortfolioAlertsService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/portfolios/alerts")
public class PortfolioAlertsController {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final IPortfolioAlertsService portfolioAlertService;


  @GetMapping()
  public ResponseEntity<ResultListWrapper<AlertDto>> getAlerts(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "displayAlertsParam", required = false, defaultValue = "All") String displayAlertsParam) {
    return new ResponseEntity<>(portfolioAlertService.getAlerts(page, itemPerPage, displayAlertsParam),
        HttpStatus.OK);
  }

  @PostMapping()
  @PreAuthorize(value = "hasPermission(#user,'addAlert')")
  public ResponseEntity<AlertDto> savePortfolioAlertAndNotifyDealTeam(@RequestBody AlertDto alert) {
    ResponseEntity<AlertDto> responseEntity = new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    try {
      responseEntity = new ResponseEntity<>(
          portfolioAlertService.savePortfolioAlertAndNotifyDealTeam(alert),
          HttpStatus.CREATED);
    } catch (DealNotFoundException e) {
      logger.error("An error occurred", e);
    }
    return responseEntity;
  }

  @DeleteMapping(value = "/{alertId}")
  public void deleteAlert(@PathVariable Long alertId) {
    portfolioAlertService.deleteAlert(alertId);
  }

}
