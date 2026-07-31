package com.africinvest.erp.controller.deal;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.deal.DealNameDto;
import com.africinvest.erp.dto.deal.DealPortfolioWithPerformanceSimulationDto;
import com.africinvest.erp.exception.IllegalStatementException;
import com.africinvest.erp.service.Investor.IInvestorPortalService;
import java.util.Date;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/portal-deals/inv-portal/investor")
public class DealPortalInvestorController {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final IInvestorPortalService investorPortalService;

  @GetMapping(value = "/portfolios/funds")
  public ResponseEntity<ResultListWrapper<DealPortfolioWithPerformanceSimulationDto>> getPortalPortfolioByInvestorByFundId(
      @RequestParam(name = "fundId", required = false, defaultValue = "1") Long fundId,
      @RequestParam(name = "date", required = false) Long calculationDate,
      @RequestParam(name = "fcy", required = false, defaultValue = "1") int fcy,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm) {
    searchTerm = "%" + searchTerm + "%";
    Date date;
    if (calculationDate == null) {
      date = new Date();
    } else {
      date = new Date(calculationDate);
    }
    ResponseEntity<ResultListWrapper<DealPortfolioWithPerformanceSimulationDto>> responseEntity;
    try {
      responseEntity = new ResponseEntity<>(
          investorPortalService.getPortfolioByInvestorByFundId(fundId, date, fcy, searchTerm),
          HttpStatus.OK);
    } catch (IllegalStatementException e) {
      responseEntity = new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
    }
    return responseEntity;
  }

  @GetMapping(value = "/portfolios/all")
  public ResponseEntity<ResultListWrapper<DealPortfolioWithPerformanceSimulationDto>> getAllPortalPortfolioByInvestor(

      @RequestParam(name = "date", required = false) Long calculationDate,
      @RequestParam(name = "fcy", required = false, defaultValue = "1") int fcy) {
    Date date;
    if (calculationDate == null) {
      date = new Date();
    } else {
      date = new Date(calculationDate);
    }
    ResponseEntity<ResultListWrapper<DealPortfolioWithPerformanceSimulationDto>> responseEntity;
    try {
      responseEntity = new ResponseEntity<>(
          investorPortalService.getAllPortfolioByInvestor(date, fcy), HttpStatus.OK);
    } catch (IllegalStatementException e) {
      logger.error("An error occurred", e);
      responseEntity = new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
    }
    return responseEntity;
  }

  @GetMapping(value = "/deals")
  public ResponseEntity<ResultListWrapper<DealNameDto>> getPortalDealsByInvestor() {
    ResponseEntity<ResultListWrapper<DealNameDto>> responseEntity;
    responseEntity = new ResponseEntity<>(
        investorPortalService.getDealsByInvestor(),
        HttpStatus.OK);
    return responseEntity;
  }

  @GetMapping(value = "/portfolios")
  public ResponseEntity<ResultListWrapper<DealPortfolioWithPerformanceSimulationDto>> getPortalPortfolioByInvestor(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "date", required = false) Long calculationDate,
      @RequestParam(name = "fcy", required = false, defaultValue = "1") int fcy,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage) {
    Date date;
    if (calculationDate == null) {
      date = new Date();
    } else {
      date = new Date(calculationDate);
    }
    ResponseEntity<ResultListWrapper<DealPortfolioWithPerformanceSimulationDto>> responseEntity;
    try {
      responseEntity = new ResponseEntity<>(
          investorPortalService.getPortfolioByInvestor(page, date, fcy, itemPerPage),
          HttpStatus.OK);
    } catch (IllegalStatementException e) {
      logger.error("An error occurred", e);
      responseEntity = new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
    }
    return responseEntity;
  }
}
