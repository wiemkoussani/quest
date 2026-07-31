package com.africinvest.erp.controller.parameters;

import com.africinvest.erp.dto.deal.DealTeamParametersDto;
import com.africinvest.erp.service.Parameter.IFundTeamParameterService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/parameters")
public class FundTeamParameterController {

  private final IFundTeamParameterService fundTeamParameterService;


  @GetMapping(value = "/fund-team/{fundId}")
  public ResponseEntity<DealTeamParametersDto> getFundTeamParameters(@PathVariable Long fundId) {
    return new ResponseEntity<>(fundTeamParameterService.getFundTeamParameters(fundId), HttpStatus.OK);
  }


}
