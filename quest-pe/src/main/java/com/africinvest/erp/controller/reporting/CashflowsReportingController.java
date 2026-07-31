package com.africinvest.erp.controller.reporting;

import com.africinvest.erp.dto.cashflow.CashflowDistributionStatsDto;
import com.africinvest.erp.dto.reporting.CashflowReportingFilterDto;
import com.africinvest.erp.dto.reporting.ReportingDistributionPerStatusDto;
import com.africinvest.erp.service.Investor.IInvestorService;
import com.africinvest.erp.service.Reporting.ICashflowReportingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/cashflows-reporting")
public class CashflowsReportingController {

  private final IInvestorService investorService;
  private final ICashflowReportingService cashflowReportingService;


  @PostMapping(value = "/investment-cashflows-distribution/transaction-nature")
  public ResponseEntity<List<CashflowDistributionStatsDto>> getFundCashflowsByTransactionNature(
      @RequestBody CashflowReportingFilterDto filter) {
    return new ResponseEntity<>(
        cashflowReportingService.getfilteredFundCashflowsDistributionByTransactionNature(filter),
        HttpStatus.OK);
  }

  @PostMapping(value = "/investor-cashflows-distribution/cashflow-type")
  public ResponseEntity<List<CashflowDistributionStatsDto>> getCapitalCallDistByCashflowType(
      @RequestBody CashflowReportingFilterDto filter) {
    return new ResponseEntity<>(
        cashflowReportingService.getfilteredCapitalCallAndDistDistributionByCashflowType(filter),
        HttpStatus.OK);
  }

  @PostMapping(value = "/investor-per-status")
  public ResponseEntity<List<ReportingDistributionPerStatusDto>> getInvestorPerStatus() {
    return new ResponseEntity<>(
        investorService.getInvestorPerStatus(), HttpStatus.OK);
  }
}
