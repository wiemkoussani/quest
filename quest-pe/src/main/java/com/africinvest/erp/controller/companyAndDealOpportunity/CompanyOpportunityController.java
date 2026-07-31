package com.africinvest.erp.controller.companyAndDealOpportunity;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.company.CompanyDetailsDto;
import com.africinvest.erp.dto.task.StatusHistoryDto;
import com.africinvest.erp.service.dealAndCompanyOpportunity.ICompanyOpportunityService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/companies-opportunities")
public class CompanyOpportunityController {


  private final ICompanyOpportunityService companyOpportunityService;


  @GetMapping
  public ResponseEntity<ResultListWrapper<CompanyDetailsDto>> getCompanyOpportunityBySicarCompany(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage) {
    return new ResponseEntity<>(companyOpportunityService.getCompanyOpportunityBySicarCompany(page, itemPerPage), HttpStatus.OK);
  }

  @GetMapping(value = "/history/{companyId}")
  public ResponseEntity<List<StatusHistoryDto>> getCompanyOpportunityStatusHistory(@PathVariable("companyId") Long companyId) {
    return new ResponseEntity<>(companyOpportunityService.getCompanyOpportunityStatusHistory(companyId), HttpStatus.OK);
  }

  @PostMapping(value = "/check/name-existence")
  public ResponseEntity<Map<String, Boolean>> checkCompanyOpportunityNameExistence(
      @RequestBody String companyName) {
    Map<String, Boolean> map = new HashMap<>();
    map.put("result", companyOpportunityService.checkNameExistence(companyName));
    return new ResponseEntity<>(map, HttpStatus.OK);
  }

  @PostMapping(value = "/check/shortname-existence")
  public ResponseEntity<Map<String, Boolean>> checkCompanyOpportunityShortNameExistence(
      @RequestBody String companyShortName) {
    Map<String, Boolean> map = new HashMap<>();
    map.put("result", companyOpportunityService.checkShortNameExistence(companyShortName));
    return new ResponseEntity<>(map, HttpStatus.OK);
  }

  @PostMapping(value = "/check/company-id-existence")
  public ResponseEntity<Map<String, Boolean>> checkCompanyOpportunityIdExistence(
      @RequestBody String companyId) {
    Map<String, Boolean> map = new HashMap<>();
    map.put("result", companyOpportunityService.checkCompanyOpportunityIdExistence(companyId));
    return new ResponseEntity<>(map, HttpStatus.OK);
  }

  @PostMapping(value = "/check/shortname-or-name-existence")
  public ResponseEntity<Map<String, Boolean>> checkCompanyOpportunityShortNameOrNameExistence(
      @RequestBody Object companyNameShortName) {
    return new ResponseEntity<>(
        companyOpportunityService.checkNameOrShortNameExistence(companyNameShortName), HttpStatus.OK);
  }

  @GetMapping(value = "/search")
  public ResponseEntity<List<CompanyDetailsDto>> getCompaniesOpportunityByWord(
      @RequestParam(name = "word") String word) {

    return new ResponseEntity<>(
        companyOpportunityService.getCompaniesOpportunityByWord(word),
        HttpStatus.OK);
  }

}
