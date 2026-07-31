package com.africinvest.erp.controller.fund;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.fund.CapitalCallAndDistDto;
import com.africinvest.erp.dto.fund.CapitalCallAndDistFilter;
import com.africinvest.erp.service.Fund.ICapitalCallAndDistService;
import com.africinvest.erp.service.Fund.ICapitalCallInsightService;
import com.fasterxml.jackson.core.JsonProcessingException;
import java.security.Principal;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/capital-calls-and-dists")
public class CapitalCallAndDistController {


  private final ICapitalCallAndDistService capitalCallService;
  private final ICapitalCallInsightService capitalCallInsightService;

  @GetMapping()
  public ResponseEntity<ResultListWrapper<CapitalCallAndDistDto>> getCapitalCallAndDistPage(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page) {
    return new ResponseEntity<>(
        capitalCallService.getCapitalCallAndDistPage(page), HttpStatus.OK);
  }

  @PostMapping(value = "/page")
  public ResponseEntity<ResultListWrapper<CapitalCallAndDistDto>> getCapitalCallPage(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "date") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "DESC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestBody CapitalCallAndDistFilter filter) {

    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
    SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
        groupByField, searchTerm);
    return new ResponseEntity<>(
        capitalCallService.getCapitalCallPage(filter, pageRequest, specificationConfig, null),
        HttpStatus.OK);
  }

  @PostMapping(value = "/page/revision")
  public ResponseEntity<ResultListWrapper<CapitalCallAndDistDto>> getCapitalCallPageAtSpecificRevision(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "revisionId", required = false) Integer revisionId,
      @RequestBody CapitalCallAndDistFilter filter) {

    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
    SpecificationConfig specificationConfig = new SpecificationConfig();
    return new ResponseEntity<>(
        capitalCallService.getCapitalCallPage(filter, pageRequest, specificationConfig, revisionId),
        HttpStatus.OK);
  }

  @GetMapping(value = "/{capitalId}")
  public ResponseEntity<CapitalCallAndDistDto> getCapitalCallAndDist(@PathVariable Long capitalId) {

    return new ResponseEntity<>(
        capitalCallService.getCapitalCallAndDistById(capitalId), HttpStatus.OK);
  }

  @PostMapping()
  public ResponseEntity<CapitalCallAndDistDto> saveCapitalCallAndDist(
      @RequestBody CapitalCallAndDistDto capitalCallDto) {
    ResponseEntity<CapitalCallAndDistDto> responseEntity = new ResponseEntity<>(
        HttpStatus.BAD_REQUEST);
    if (capitalCallDto != null) {
      responseEntity = new ResponseEntity<>(
          capitalCallService.saveCapitalCallAndDist(capitalCallDto), HttpStatus.CREATED);
    }
    return responseEntity;
  }


  @DeleteMapping(value = "/{capitalCallAndDistId}")
  public void deleteCapitalCallAndDist(@PathVariable Long capitalCallAndDistId) {
    capitalCallService.deleteCapitalCallAndDist(capitalCallAndDistId);
  }

  @PostMapping(value = "/filter")
  public ResponseEntity<ResultListWrapper<CapitalCallAndDistDto>> getFilteredCapitalCallAndDists(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemsPerPage", required = false, defaultValue = "20") int itemsPerPage,
      @RequestBody CapitalCallAndDistFilter filter) {
    return new ResponseEntity<>(
        capitalCallService.getFiltredCapitalCallAndDist(filter, page, itemsPerPage), HttpStatus.OK);
  }
  @PostMapping("/convert/amount")
  public ResponseEntity<CapitalCallAndDistDto> convertAmountToFundCcyAmount(
          @RequestBody CapitalCallAndDistDto capitalCallDto) {
    ResponseEntity<CapitalCallAndDistDto> responseEntity = new ResponseEntity<>(
            HttpStatus.BAD_REQUEST);
    if (capitalCallDto != null) {
      responseEntity = new ResponseEntity<>(
              capitalCallService.convertAmountToFundCcyAmount(capitalCallDto), HttpStatus.CREATED);
    }
    return responseEntity;
  }

  @PostMapping("/convert-Fccy/amount")
  public ResponseEntity<CapitalCallAndDistDto> convertFundCcyAmountToAmount(
          @RequestBody CapitalCallAndDistDto capitalCallDto) {
    ResponseEntity<CapitalCallAndDistDto> responseEntity = new ResponseEntity<>(
            HttpStatus.BAD_REQUEST);
    if (capitalCallDto != null) {
      responseEntity = new ResponseEntity<>(
              capitalCallService.convertFundCcyAmountToAmount(capitalCallDto), HttpStatus.CREATED);
    }
    return responseEntity;
  }

  @GetMapping(value = "/gpt-insight/{fundId}")
  public ResponseEntity<String> getCapitalCallGptInsight(@PathVariable Long fundId, Principal principal)
      throws JsonProcessingException {
    return new ResponseEntity<>(capitalCallInsightService.analyseCapitalCallAndDistributionsUsingGpt(fundId, principal), HttpStatus.OK);
  }
}
