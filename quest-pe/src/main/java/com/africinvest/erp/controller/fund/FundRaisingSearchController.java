package com.africinvest.erp.controller.fund;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.fundRaising.FundRaisingColumnFilter;
import com.africinvest.erp.dto.fundRaising.FundRaisingDto;
import com.africinvest.erp.service.Fund.IFundRaisingSearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/fund-raising-search")
public class FundRaisingSearchController {

  private final IFundRaisingSearchService fundRaisingSearchService;

  @GetMapping(value = "/names")
  public ResponseEntity<List<String>> getFundRaisingNames() {
    return new ResponseEntity<>(
        fundRaisingSearchService.getFundRaisingName(), HttpStatus.OK);
  }

  @GetMapping(value = "/investors")
  public ResponseEntity<List<String>> getFundRaisingInvestors() {
    return new ResponseEntity<>(
        fundRaisingSearchService.getInvestor(),
        HttpStatus.OK);
  }

  @GetMapping(value = "/probability-of-closing")
  public ResponseEntity<List<String>> getProbabilityOfClosing() {
    return new ResponseEntity<>(
        fundRaisingSearchService.getProbabilityOfClosing(), HttpStatus.OK);
  }

  @GetMapping(value = "/status")
  public ResponseEntity<List<String>> getFundRaisingStatus() {
    return new ResponseEntity<>(
        fundRaisingSearchService.getFundRaisingStatus(), HttpStatus.OK);
  }

  @GetMapping()
  public ResponseEntity<ResultListWrapper<FundRaisingDto>> getFundRaisingFiltered(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemsPerPage", required = false, defaultValue = "20") int itemsPerPage) {
    FundRaisingColumnFilter filter = new FundRaisingColumnFilter();
    filter.getNames().add("fund5555");
    filter.setSources("telecom;delice;fund5555");
    return new ResponseEntity<>(
        fundRaisingSearchService.getFilteredFundRaising(filter, page, itemsPerPage), HttpStatus.OK);
  }

}
