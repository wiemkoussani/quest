package com.africinvest.erp.controller.fund;

import com.africinvest.erp.dto.fundRaising.FundShareholdingChartDTO;
import com.africinvest.erp.service.Fund.IFundShareholdingChartService;
import java.util.Date;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/fund-shareholding")
public class FundShareholdingChartController {

  private final IFundShareholdingChartService fundShareholdingChartService;

  @Deprecated
  @GetMapping(value = "/chart/{fundId}")
  public ResponseEntity<List<FundShareholdingChartDTO>> getFundShareholdingChartByFundId(
      @PathVariable Long fundId,
      @RequestParam(name = "date", required = false) Long calculationDate) {

    Date date;
    if (calculationDate == null) {
      date = new Date();
    } else {
      date = new Date(calculationDate);
    }
    return new ResponseEntity<>(
        fundShareholdingChartService.getFundShareholdingChartByFundId(fundId, null, date),
        HttpStatus.OK);
  }


  @GetMapping(value = "/chart/{fundId}/investors")
  public ResponseEntity<List<FundShareholdingChartDTO>> getFundShareholdingChartByFundIdAndInvestorName(
      @PathVariable Long fundId,
      @RequestParam(name = "date", required = false) Long calculationDate,
      @RequestParam(name = "investorName", required = false) String investorName) {

    Date date;
    if (calculationDate == null) {
      date = new Date();
    } else {
      date = new Date(calculationDate);
    }
    return new ResponseEntity<>(
        fundShareholdingChartService.getFundShareholdingChartByFundIdAndInvestorName(fundId, investorName, null, date),
        HttpStatus.OK);
  }

  @GetMapping(value = "/chart/{fundId}/investors/revision/{revisionId}")
  public ResponseEntity<List<FundShareholdingChartDTO>> getFundShareholdingChartByFundIdAndInvestorNameAtSpecificRevision(
      @PathVariable Long fundId, @PathVariable Integer revisionId,
      @RequestParam(name = "date", required = false) Long calculationDate,
      @RequestParam(name = "investorName", required = false) String investorName) {

    Date date;
    if (calculationDate == null) {
      date = new Date();
    } else {
      date = new Date(calculationDate);
    }
    return new ResponseEntity<>(
        fundShareholdingChartService.getFundShareholdingChartByFundIdAndInvestorName(fundId, investorName, revisionId, date),
        HttpStatus.OK);
  }

  @Deprecated
  @GetMapping(value = "/chart/{fundId}/revision/{revisionId}")
  public ResponseEntity<List<FundShareholdingChartDTO>> getFundShareholdingChartByFundIdAtSpecificRevision(
      @PathVariable Long fundId, @PathVariable Integer revisionId,
      @RequestParam(name = "date", required = false) Long calculationDate) {

    Date date;
    if (calculationDate == null) {
      date = new Date();
    } else {
      date = new Date(calculationDate);
    }
    return new ResponseEntity<>(
        fundShareholdingChartService.getFundShareholdingChartByFundId(fundId, revisionId, date),
        HttpStatus.OK);
  }

  @GetMapping(value = "/inv-portal/chart/{fundId}")
  public ResponseEntity<List<FundShareholdingChartDTO>> getPortalFundShareholdingChartByFundId(
      @PathVariable Long fundId,
      @RequestParam(name = "date", required = false) Long calculationDate) {

    Date date;
    if (calculationDate == null) {
      date = new Date();
    } else {
      date = new Date(calculationDate);
    }
    return new ResponseEntity<>(
        fundShareholdingChartService.getFundShareholdingChartByFundId(fundId, null, date),
        HttpStatus.OK);

  }
}
