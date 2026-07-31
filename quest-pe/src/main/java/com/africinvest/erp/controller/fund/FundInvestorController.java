package com.africinvest.erp.controller.fund;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.fund.FundNameDto;
import com.africinvest.erp.service.Investor.IInvestorPortalService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/funds/investors")
public class FundInvestorController {

  private final IInvestorPortalService investorPortalService;


  @GetMapping()
  public ResponseEntity<ResultListWrapper<FundNameDto>> getFundsByInvestor() {

    return new ResponseEntity<>(
        investorPortalService.getFundsByInvestor(), HttpStatus.OK);
  }


}
