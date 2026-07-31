package com.africinvest.erp.controller.fund;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.fundRaising.FundShareholdingDto;
import com.africinvest.erp.dto.fundRaising.FundShareholdingInvestorVehicleDto;
import com.africinvest.erp.exception.DocumentNotFoundException;
import com.africinvest.erp.service.Fund.IFundShareholdingService;
import com.africinvest.erp.service.exportExcelCSV.IInvestorPortalExportService;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/fund-shareholding")
public class FundShareholdingController {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());

  private final IFundShareholdingService fundShareholdingService;

  private final IInvestorPortalExportService investorPortalExportService;

  @PostMapping()
  public ResponseEntity<FundShareholdingDto> saveFundShareholding(
      @RequestBody FundShareholdingInvestorVehicleDto fundDto) {
    ResponseEntity<FundShareholdingDto> responseEntity = new ResponseEntity<>(
        HttpStatus.BAD_REQUEST);
    if (fundDto != null) {
      responseEntity = new ResponseEntity<>(
          fundShareholdingService.saveFundShareholdingAndUpdateTotalCommitment(fundDto),
          HttpStatus.CREATED);
    }
    return responseEntity;
  }

  @GetMapping()
  public ResponseEntity<ResultListWrapper<FundShareholdingInvestorVehicleDto>> getFundShareholdingsPage(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage) {
    return new ResponseEntity<>(
        fundShareholdingService.getFundShareholdingPage(page, itemPerPage), HttpStatus.OK);
  }

  @GetMapping(value = "/{fundShareholdingId}")
  public ResponseEntity<FundShareholdingDto> getFundShareholding(
      @PathVariable Long fundShareholdingId) {
    return new ResponseEntity<>(
        fundShareholdingService.getFundShareholdingById(fundShareholdingId), HttpStatus.OK);
  }


  @GetMapping(value = "/funds/{fundId}/investors")
  public ResponseEntity<ResultListWrapper<FundShareholdingInvestorVehicleDto>> getFundShareholdingByFundIdAndInvestorName(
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
        fundShareholdingService.getFundShareholdingByFundIdAndInvestorName(fundId, investorName, null, date), HttpStatus.OK);

  }
    @GetMapping(value = "/fund/{fundId}/investor/{investorId}")
    public ResponseEntity<List<FundShareholdingInvestorVehicleDto>> getFundShareholdingByFundIdAndInvestorId(
            @PathVariable Long fundId,
            @PathVariable Long investorId
    ) {

        return new ResponseEntity<>(
                fundShareholdingService.getFundShareholdingByFundIdAndInvestorId(fundId, investorId), HttpStatus.OK);

    }


  @GetMapping(value = "/funds/{fundId}/investors/revision/{revisionId}")
  public ResponseEntity<ResultListWrapper<FundShareholdingInvestorVehicleDto>> getFundShareholdingByFundIdAndInvestorNameAtSpecificRevision(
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
        fundShareholdingService.getFundShareholdingByFundIdAndInvestorName(fundId, investorName, revisionId, date), HttpStatus.OK);

  }


  @DeleteMapping(value = "/{fundShareholdingId}")
  public void deleteFundShareholding(@PathVariable Long fundShareholdingId) {
    fundShareholdingService.deleteFundShareholding(fundShareholdingId);
  }


  /**** Investor portal ****/

  @GetMapping(value = "/inv-portal/funds/{fundId}")
  public ResponseEntity<ResultListWrapper<FundShareholdingInvestorVehicleDto>> getPortalFundShareholdingByFundId(
      @PathVariable Long fundId,
      @RequestParam(name = "date", required = false) Long calculationDate,
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage) {

    Date date;
    if (calculationDate == null) {
      date = new Date();
    } else {
      date = new Date(calculationDate);
    }
    return new ResponseEntity<>(
        fundShareholdingService.getFundShareholdingByFundIdAndInvestorName(fundId, null, null, date),
        HttpStatus.OK);

  }


  @PostMapping(value = "/inv-portal/funds/export/{fundId}")
  @ResponseStatus(value = HttpStatus.OK)
  public @ResponseBody ResponseEntity<DocumentDto> exportShareholdingsByFund(
      @PathVariable Long fundId,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm) {
    try {
      DocumentDto document = investorPortalExportService.exportShareholdingsByFund(fundId,
          searchTerm);
      return new ResponseEntity<>(document, HttpStatus.OK);
    } catch (DocumentNotFoundException e) {
      logger.error("An error occurred", e);
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

}
