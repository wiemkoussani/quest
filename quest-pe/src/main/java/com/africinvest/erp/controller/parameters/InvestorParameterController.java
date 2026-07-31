package com.africinvest.erp.controller.parameters;

import com.africinvest.erp.dto.fundRaising.FundRaisingParametersDto;
import com.africinvest.erp.dto.investor.*;
import com.africinvest.erp.service.Investor.IInvestorParametersService;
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
@RequestMapping("/erp/parameters/investors")
public class InvestorParameterController {

  private final IInvestorParametersService investorParametersService;


  @GetMapping()
  public ResponseEntity<InvestorParametersDto> getParameters(
      @RequestParam(name = "investorId", required = false, defaultValue = "0") Long investorId) {
    return new ResponseEntity<>(
        investorParametersService.getInvestorParameters(investorId), HttpStatus.OK);
  }

  @GetMapping("/vehicles")
  public ResponseEntity<List<InvestorVehicleDto>> getVehiclesParameters(
      @RequestParam(name = "investorId", required = false, defaultValue = "0") Long investorId) {
    return new ResponseEntity<>(
        investorParametersService.getvehicles(investorId), HttpStatus.OK);
  }

  @GetMapping(value = "/search")
  public ResponseEntity<InvestorSearchParameterDto> getSearchParam() {
    return new ResponseEntity<>(
        investorParametersService.getInvestorSearchParameterDto(), HttpStatus.OK);
  }

  @GetMapping(value = "/profile")
  public ResponseEntity<InvestorProfileParametersDto> getInvestorProfileParameters() {
    return new ResponseEntity<>(
        investorParametersService.getInvestorProfileParameters(), HttpStatus.OK);
  }

  @GetMapping(value = "/vehicle")
  public ResponseEntity<VehicleParametersDto> getVehicleParameters() throws InterruptedException {
    return new ResponseEntity<>(
        investorParametersService.getVehicleParameters(), HttpStatus.OK);
  }


  @GetMapping(value = "/fund-raising")
  public ResponseEntity<FundRaisingParametersDto> getFundRaisingParameters(
      @RequestParam(name = "investorId", required = false) Long investorId) {
    return new ResponseEntity<>(
        investorParametersService.getFundRaisingParameters(investorId), HttpStatus.OK);
  }

  @GetMapping(value = "/relation")
  public ResponseEntity<InvestorRelationParametesDto> getInvestorRelationParametes() {
    return new ResponseEntity<>(
        investorParametersService.getRelationParameters(), HttpStatus.OK);
  }

  @GetMapping(value = "/bank-account")
  public ResponseEntity<BankAccountParametersDto> getBankAccountParameters(
      @RequestParam(name = "investorId", required = false) Long investorId) {
    return new ResponseEntity<>(
        investorParametersService.getBankAccountParameters(investorId), HttpStatus.OK);
  }

  @GetMapping(value = "/vehicles/bank-account")
  public ResponseEntity<BankAccountParametersDto> getVehiclesBankAccountParameters(
      @RequestParam(name = "investorVehicleId", required = false) Long investorVehicleId) {
    return new ResponseEntity<>(
        investorParametersService.getVehicleBankAccountParameters(investorVehicleId), HttpStatus.OK);
  }

  @GetMapping(value = "/contact")
  public ResponseEntity<InvestorContactParametersDto> getContactParameters() {
    return new ResponseEntity<>(
        investorParametersService.getContactParameters(), HttpStatus.OK);
  }

}
