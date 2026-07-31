package com.africinvest.erp.controller.fund;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.fund.FundCashflowGridDto;
import com.africinvest.erp.dto.investor.InvestorMetrics;
import com.africinvest.erp.dto.reporting.ReportingDistributionDto;
import com.africinvest.erp.service.Fund.IFundCashflowService;
import com.africinvest.erp.service.Investor.IInvestorPortalService;
import java.util.Date;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/fund-cashflows/inv-portal")
public class FundCashflowInvestorPortalController {

  private final IInvestorPortalService investorPortalService;

  private final IFundCashflowService fundCashflowService;


  /**** Investor Portal ****/

  @GetMapping(value = "/sector/{fundId}")
  public ResponseEntity<List<ReportingDistributionDto>> getPortalSectorPercentageByFundId(
      @PathVariable Long fundId,
      @RequestParam(required = false) Long calculationDateAsTimeStamp) {
    Date calculationDate =
        calculationDateAsTimeStamp == null ? new Date() : new Date(calculationDateAsTimeStamp);
    return new ResponseEntity<>(
        investorPortalService.getSectorPercentageByFundId(fundId, calculationDate), HttpStatus.OK);

  }

  @GetMapping(value = "/sector")
  public ResponseEntity<List<ReportingDistributionDto>> getPortalOverallSectorPercentage() {

    return new ResponseEntity<>(
        investorPortalService.getOverallSectorPercentage(), HttpStatus.OK);

  }

  @GetMapping(value = "/country-of-operations/{fundId}")
  public ResponseEntity<List<ReportingDistributionDto>> getPortalCountryOfOperationsPercentageByFundId(
      @PathVariable Long fundId,
      @RequestParam(required = false) Long calculationDateAsTimeStamp) {
    Date calculationDate =
        calculationDateAsTimeStamp == null ? new Date() : new Date(calculationDateAsTimeStamp);
    return new ResponseEntity<>(
        investorPortalService.getCountryPercentageByFundId(fundId, calculationDate), HttpStatus.OK);

  }

  @GetMapping(value = "/country-of-operations")
  public ResponseEntity<List<ReportingDistributionDto>> getPortalOverallCountryOfOperationsPercentage(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage) {
    return new ResponseEntity<>(
        investorPortalService.getOverallCountryPercentage(), HttpStatus.OK);
  }

  @GetMapping(value = "/country-region-chart/{fundId}")
  public ResponseEntity<List<ReportingDistributionDto>> getPortalCountryRegionPercentageByFundId(
      @PathVariable Long fundId,
      @RequestParam(required = false) Long calculationDateAsTimeStamp) {
    Date calculationDate =
        calculationDateAsTimeStamp == null ? new Date() : new Date(calculationDateAsTimeStamp);
    return new ResponseEntity<>(
        investorPortalService.getCountryRegionPercentageByFundId(fundId, calculationDate),
        HttpStatus.OK);
  }

  @GetMapping(value = "/country-region-chart")
  public ResponseEntity<List<ReportingDistributionDto>> getPortalOverallCountryRegionPercentage() {
    return new ResponseEntity<>(
        investorPortalService.getCountryPercentage(), HttpStatus.OK);

  }

  @GetMapping(value = "/investors/all")
  public ResponseEntity<ResultListWrapper<FundCashflowGridDto>> getAllPortalFundContactsByInvestor(
      @RequestParam(name = "fundId", required = true) Long fundId) {
    return new ResponseEntity<>(
        fundCashflowService.getAllPortalCashflowByInvestor(fundId), HttpStatus.OK);
  }

  @GetMapping(value = "/investors")
  public ResponseEntity<ResultListWrapper<FundCashflowGridDto>> getCashflowsByInvestor(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "fundId", required = true) Long fundId) {
    return new ResponseEntity<>(
        fundCashflowService.getCashflowsByInvestor(fundId, page, itemPerPage), HttpStatus.OK);
  }

  @GetMapping(value = "/companies/metrics")
  public ResponseEntity<InvestorMetrics> getCompaniesMetrics(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage) {

    return new ResponseEntity<>(
        investorPortalService.getCompaniesMetrics(page, itemPerPage),
        HttpStatus.OK);

  }
}
