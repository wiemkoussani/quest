package com.africinvest.erp.controller.fund;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.fund.CapitalCallAndDistDto;
import com.africinvest.erp.service.Fund.ICapitalCallAndDistInvestorPortalService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/capital-calls-and-dists/inv-portal")
public class CapitalCallAndDistInvestorPortalController {

  private final ICapitalCallAndDistInvestorPortalService capitalCallAndDistInvestorPortalService;


  /**** Investor portal ****/

  @GetMapping(value = "/fundId/{fundId}")
  public ResponseEntity<ResultListWrapper<CapitalCallAndDistDto>> getPortalCapitalCallAndDistByFundId(
      @PathVariable Long fundId,
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage) {
    return new ResponseEntity<>(
        capitalCallAndDistInvestorPortalService.getCapitalCallAndDistByFundId(fundId, page, itemPerPage), HttpStatus.OK);
  }

  @GetMapping(value = "/chart-data/funds/{fundId}")
  public ResponseEntity<ResultListWrapper<CapitalCallAndDistDto>> getAllPortalCapitalCallAndDistByFundId(
      @PathVariable Long fundId) {
    return new ResponseEntity<>(
        capitalCallAndDistInvestorPortalService.getAllCapitalCallAndDistByFundId(fundId), HttpStatus.OK);
  }
}
