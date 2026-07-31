package com.africinvest.erp.controller.parameters;

import com.africinvest.erp.dto.company.CompanyKeyDateParameterDto;
import com.africinvest.erp.dto.company.CompanyParameters;
import com.africinvest.erp.dto.company.CompanySummaryParametersDto;
import com.africinvest.erp.dto.company.MeetingParametersDto;
import com.africinvest.erp.dto.fund.ActionParametersDto;
import com.africinvest.erp.dto.parameter.OtherParameterDto;
import com.africinvest.erp.dto.shareholding.ShareholderParametersDto;
import com.africinvest.erp.enumerations.ParameterSectionEnum;
import com.africinvest.erp.service.Company.ICompanyParameterService;
import com.africinvest.erp.service.Company.ICompanyShareholdingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/parameters")
public class CompanyParameterController {


  private final ICompanyShareholdingService companyShareholdingService;
  private final ICompanyParameterService companyParameterService;


  @GetMapping(value = "/shareholder")
  public ResponseEntity<ShareholderParametersDto> getShareholderParameters() {
    return new ResponseEntity<>(
        companyShareholdingService.getShareholderParameters(),
        HttpStatus.OK);
  }

  @GetMapping(value = "/company")
  public ResponseEntity<CompanyParameters> getCompanyDetailsParameters() {
    return new ResponseEntity<>(
        companyParameterService.getCompanyParameters(), HttpStatus.OK);
  }


  @GetMapping(value = "/company-key-dates")
  public ResponseEntity<List<CompanyKeyDateParameterDto>> getCompanyKeyDateParameters() {
    return new ResponseEntity<>(
        companyParameterService.getCompanyKeyDate(),
        HttpStatus.OK);
  }

  @GetMapping(value = "/company-profile")
  public ResponseEntity<List<OtherParameterDto>> getCompanyProfileParams() {
    return new ResponseEntity<>(
        companyParameterService.getOtherParamBySection(ParameterSectionEnum.COMPANY_PROFILE),
        HttpStatus.OK);
  }


  @GetMapping(value = "/companies/meetings")
  public ResponseEntity<MeetingParametersDto> getMeetingParameters() {
    return new ResponseEntity<>(companyParameterService.getMeetingParameters(),
        HttpStatus.OK);
  }

  @GetMapping(value = "/companies/actions")
  public ResponseEntity<ActionParametersDto> getActionParameters() {
    return new ResponseEntity<>(companyParameterService.getActionParameters(),
        HttpStatus.OK);
  }

  @GetMapping(value = "/companies/summary")
  public ResponseEntity<CompanySummaryParametersDto> getCompanySummaryParameters() {
    return new ResponseEntity<>(
        companyParameterService.getCompanySummaryParameters(), HttpStatus.OK);
  }
}
