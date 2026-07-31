package com.africinvest.erp.controller.crm;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.crm.OtherCompanyDto;
import com.africinvest.erp.exception.OtherCompanyNotFoundException;
import com.africinvest.erp.service.Crm.IOtherCompanyService;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/other-companies")
public class OtherCompanyController {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final IOtherCompanyService otherCompanyService;

  @PostMapping()
  public ResponseEntity<OtherCompanyDto> postOtherCompany(@RequestBody OtherCompanyDto company) {
    ResponseEntity<OtherCompanyDto> otherCompanyDto = null;
    if (company != null) {
      otherCompanyDto = new ResponseEntity<>(
          otherCompanyService.saveOtherCompany(company), HttpStatus.CREATED);

    }

    return otherCompanyDto;
  }


  @GetMapping(value = "/{id:^[0-9]*$}")
  public ResponseEntity<OtherCompanyDto> getOtherCompany(@PathVariable Long id) {
    ResponseEntity<OtherCompanyDto> response = new ResponseEntity<>(
        HttpStatus.NOT_FOUND);
    if (id != null) {
      try {
        OtherCompanyDto otherCompanyDto = otherCompanyService.getOtherCompany(id);
        return new ResponseEntity<>(otherCompanyDto, HttpStatus.OK);
      } catch (Exception e) {
        return response;
      }
    }
    return response;
  }

  @GetMapping()
  public ResponseEntity<ResultListWrapper<OtherCompanyDto>> getOtherCompanyList(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage) {
    return new ResponseEntity<>(
        otherCompanyService.getOtherCompanyList(page, itemPerPage), HttpStatus.OK);
  }

  @GetMapping(value = "/page")
  public ResponseEntity<ResultListWrapper<OtherCompanyDto>> getOtherCompanyPage(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "id") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "ASC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestParam(name = "ruleId", required = false) long ruleId) {

    ResponseEntity<ResultListWrapper<OtherCompanyDto>> result;

    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
    if (ruleId == -1) {
      SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
          groupByField, searchTerm);
      result = new ResponseEntity<>(
          otherCompanyService.getOtherCompanyPage(pageRequest, specificationConfig), HttpStatus.OK);
    } else {
      List<Object> objects = new ArrayList<>(); //ruleService.applyRulePageById(ruleId, pageRequest);
      Long count = Long.parseLong(objects.get(objects.size() - 1).toString());
      objects.remove(objects.size() - 1);
      List<OtherCompanyDto> otherCompanies = objects.stream().map(otherCompany -> {
        OtherCompanyDto rlt = (OtherCompanyDto) otherCompany;
        return rlt;
      }).collect(Collectors.toList());
      result = new ResponseEntity<>(new ResultListWrapper<>(count, otherCompanies), HttpStatus.OK);
    }

    return result;

  }

  @PutMapping(value = "/{id}")
  public void deleteOtherCompany(@PathVariable Long id) {
    try {
      otherCompanyService.deleteOtherCompany(id);
    } catch (OtherCompanyNotFoundException e) {
      // TODO Auto-generated catch block
      logger.error("An error occurred", e);
    }

  }

  @PostMapping(value = "/check/name-exist")
  public ResponseEntity<Map<String, Boolean>> checkOtherCompanyNameExistence(
      @RequestBody(required = true) String name) {
    Map<String, Boolean> map = new HashMap<>();
    map.put("result", otherCompanyService.checkNameExistence(name));
    return new ResponseEntity<>(map, HttpStatus.OK);
  }

}
