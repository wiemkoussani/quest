package com.africinvest.erp.controller.fund;

import com.africinvest.erp.dto.deal.PortfolioHistoryDto;
import com.africinvest.erp.dto.deal.PortfolioHistoryUpdateDto;
import com.africinvest.erp.dto.deal.PortfolioPerformanceSimulationHistoryDto;
import com.africinvest.erp.dto.fund.CompanyValuationParameters;
import com.africinvest.erp.exception.IllegalStatementException;
import com.africinvest.erp.service.portfolio.IPortfolioPerformanceSimulator;
import com.africinvest.erp.service.Fund.IFundPortfolioHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/funds/portfolios/history")
public class FundPortfolioHistoryController {

  private final IPortfolioPerformanceSimulator portfolioSimulator;
  private final IFundPortfolioHistoryService fundPortfolioHistoryService;

  @PostMapping()
  public ResponseEntity<PortfolioHistoryDto> updatePortfolioHistory(
      @RequestBody PortfolioHistoryUpdateDto history) {

    return new ResponseEntity<>(
        fundPortfolioHistoryService.updatePortfolioHistory(history), HttpStatus.OK);

  }

  @GetMapping(value = "/{dealId}")
  public ResponseEntity<PortfolioHistoryDto> getPortfolioHistory(
      @RequestParam(name = "dealId", required = true) Long dealId) {
    return new ResponseEntity<>(
        fundPortfolioHistoryService.getPortfolioHistory(dealId), HttpStatus.OK);
  }

  @DeleteMapping(value = "/simulation/{simulationHistoryId}")
  public void removePerformanceHistory(@PathVariable Long simulationHistoryId) {
    fundPortfolioHistoryService.removePerformanceHistory(simulationHistoryId);
  }

  @GetMapping(value = "/performance")
  public ResponseEntity<List<PortfolioPerformanceSimulationHistoryDto>> getPortfolioPerformanceHistory(
      @RequestParam(name = "dealId", required = true) Long dealId) {
    return new ResponseEntity<>(
        fundPortfolioHistoryService.getPortfolioHitory(dealId), HttpStatus.OK);
  }

  @PostMapping(value = "/check/date-exist")
  public ResponseEntity<Map<String, Boolean>> checkPortfolioHistoryDateExistence(
      @RequestParam(name = "portfolioHistoryId", required = true) Long portfolioHistoryId,
      @RequestBody(required = true) Long calculationDate) {
    Map<String, Boolean> map = new HashMap<>();
    map.put("result",
        fundPortfolioHistoryService.checkPortfolioHistoryDateExistence(new Date(calculationDate),
            portfolioHistoryId));
    return new ResponseEntity<>(map, HttpStatus.OK);
  }

  @GetMapping(value = "/performance/{dealId}")
  public ResponseEntity<PortfolioPerformanceSimulationHistoryDto> evaluatePerformanceHistory(
      @PathVariable Long dealId,
      @RequestParam(name = "date", required = false) Long calculationDate)
      throws IllegalStatementException {
    ResponseEntity<PortfolioPerformanceSimulationHistoryDto> responseEntity;
    PortfolioPerformanceSimulationHistoryDto simulationPerformance = portfolioSimulator.simulatePortfolioPerformanceHistory(
        dealId, new Date(calculationDate));
    responseEntity = new ResponseEntity<>(
        simulationPerformance, HttpStatus.OK);

    return responseEntity;

  }


  @GetMapping(value = "/parameters")
  public ResponseEntity<CompanyValuationParameters> getPortfolioPerformanceHistoryParameters() {
    return new ResponseEntity<>(
        portfolioSimulator.getValutionParameters(), HttpStatus.OK);
  }
}
