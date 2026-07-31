package com.africinvest.erp.controller.deal;

import com.africinvest.erp.domain.deal.PortfolioPerformanceSimulation;
import com.africinvest.erp.dto.deal.BasicDealDetailsDto;
import com.africinvest.erp.dto.deal.DealDetailsDto;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.exception.IllegalStatementException;
import com.africinvest.erp.service.Deal.IDealPortalService;
import java.util.Date;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/portal-deals/inv-portal/deals")
public class DealPortalController {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final IDealPortalService dealPortalService;

  @GetMapping(value = "/details")
  public ResponseEntity<DealDetailsDto> getPortalDeal(
      @RequestParam(name = "id", required = true) Long id) {
    try {
      return new ResponseEntity<>(dealPortalService.getPortalDealDetails(id),
          HttpStatus.OK);
    } catch (DealNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }


  @GetMapping(value = "/performance/{dealId}")
  public ResponseEntity<PortfolioPerformanceSimulation> getPortalDealPerformanceSimulation(
      @PathVariable Long dealId,
      @RequestParam(name = "date", required = false) Long calculationDate,
      @RequestParam(name = "fcy", required = false, defaultValue = "1") int fcy) {
    Date date;
    if (calculationDate == null) {
      date = new Date();
    } else {
      date = new Date(calculationDate);
    }
    ResponseEntity<PortfolioPerformanceSimulation> responseEntity;
    try {
      responseEntity = new ResponseEntity<>(
          dealPortalService.getDealPerformanceSimulation(dealId, date, fcy),
          HttpStatus.OK);
    } catch (IllegalStatementException e) {
      logger.error("An error occurred", e);
      return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
    }
    return responseEntity;
  }

  @GetMapping(value = "/{dealId}")
  public ResponseEntity<BasicDealDetailsDto> getPortalDealDetails(@PathVariable Long dealId) {
    try {
      ResponseEntity<BasicDealDetailsDto> dealDetails = null;
      dealDetails = new ResponseEntity<>(
          dealPortalService.getPortalMainDealDetails(dealId),
          HttpStatus.OK);
      return dealDetails;
    } catch (DealNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }


}
