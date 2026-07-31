package com.africinvest.erp.controller.reporting;

import com.africinvest.erp.dto.commons.CommitmetReportingDto;
import com.africinvest.erp.dto.fundRaising.*;
import com.africinvest.erp.dto.investor.InvestorFundsOwnership;
import com.africinvest.erp.dto.reporting.ReportingDistributionDto;
import com.africinvest.erp.dto.reporting.ReportingDistributionPerStatusDto;
import com.africinvest.erp.service.Fund.IFundRaisingReportingService;
import com.africinvest.erp.service.Fund.IFundService;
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
@RequestMapping("/erp/fund-raising-reporting")
public class FundRaisingReportingController {

  private final IFundService fundService;
  private final IFundRaisingReportingService fundRaisingReportingService;

  @PostMapping(value = "/per-funds")
  public ResponseEntity<List<FundRaisingPerFundMetricsDto>> getFilteredFundsMetrics(
      @RequestBody FundRaisingReportingFilterDto filter) {
    return new ResponseEntity<>(
        fundRaisingReportingService.getFilteredFundsMetrics(filter), HttpStatus.OK);
  }

  @PostMapping(value = "/per-investors")
  public ResponseEntity<List<FundRaisingPerInvestorMetricsDto>> getFilteredInvestorsMetrics(
      @RequestBody FundRaisingReportingFilterDto filter) {
    return new ResponseEntity<>(
        fundRaisingReportingService.getFilteredInvestorsMetrics(filter), HttpStatus.OK);
  }

  @PostMapping(value = "/per-status")
  public ResponseEntity<List<FundRaisingPerStatusMetricsDto>> getFilteredStatusMetrics(
      @RequestBody FundRaisingReportingFilterDto filter) {
    return new ResponseEntity<>(
        fundRaisingReportingService.getFilteredStatusMetrics(filter), HttpStatus.OK);
  }

  @PostMapping(value = "/filter/fund-raising-per-status-distribution")
  public ResponseEntity<List<ReportingDistributionPerStatusDto>> getFilteredFundRaisingPerStatus(
      @RequestBody FundRaisingReportingFilterDto filter) {
    return new ResponseEntity<>(
        fundRaisingReportingService.getFundRaisingDistributionPerStatus(filter), HttpStatus.OK);
  }

  @PostMapping(value = "/per-investor-status")
  public ResponseEntity<List<FundRaisingPerInvestorStatusMetricsDto>> getFilteredInvestorStatusMetrics(
      @RequestBody FundRaisingReportingFilterDto filter) {
    return new ResponseEntity<>(
        fundRaisingReportingService.getFilteredInvestorStatusMetrics(filter), HttpStatus.OK);
  }

  @PostMapping(value = "/funds-ownership-investor-category")
  public ResponseEntity<List<ReportingDistributionDto>> getFundOwnershipByInvestorCategory(
      @RequestBody FundRaisingReportingFilterDto filter) {
    return new ResponseEntity<>(
        fundRaisingReportingService.getFundOwnershipByInvestorType(filter), HttpStatus.OK);
  }

  @PostMapping(value = "/top-fund-owners")
  public ResponseEntity<List<InvestorFundsOwnership>> getTopFundOwners(
      @RequestBody FundRaisingReportingFilterDto filter) {
    return new ResponseEntity<>(
        fundRaisingReportingService.getTopFundOwners(filter), HttpStatus.OK);
  }

  @PostMapping(value = "/fund-per-status")
  public ResponseEntity<List<ReportingDistributionPerStatusDto>> getFundsPerStatus() {
    return new ResponseEntity<>(
        fundService.getFundsPerStatus(), HttpStatus.OK);
  }

  @PostMapping(value = "/investor-commitment/funds")
  public ResponseEntity<List<CommitmetReportingDto>> getInvestorCommitmentByFund(
      @RequestBody FundRaisingReportingFilterDto filter) {
    return new ResponseEntity<>(
        fundRaisingReportingService.getInvestorCommitmentByFund(filter), HttpStatus.OK);
  }

  @PostMapping(value = "/fund-commitment/investors")
  public ResponseEntity<List<CommitmetReportingDto>> getFundCommitmentByInvestor(
      @RequestBody FundRaisingReportingFilterDto filter) {
    return new ResponseEntity<>(
        fundRaisingReportingService.getFundCommitmentByInvestor(filter), HttpStatus.OK);
  }
}
