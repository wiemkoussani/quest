package com.africinvest.erp.controller.commons;

import com.africinvest.erp.service.Commons.IGlobalSearchResultService;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/global-searches")
public class GlobalSearchController {

  private final IGlobalSearchResultService globalSearchService;


  @GetMapping()
  public ResponseEntity<Map<String, List<Object>>> getGlobalSearchResults(
      @RequestParam(name = "word", required = true) String word,
      @RequestParam(name = "isPartial", required = true, defaultValue = "true") boolean isPartial,
      @RequestParam(name = "investorPortalSearch", required = false, defaultValue = "false") boolean investorPortalSearch) {
    ResponseEntity<Map<String, List<Object>>> responseEntity;
    try {
      responseEntity = new ResponseEntity<>(
          globalSearchService.getResultOfGlobalSearch(word, isPartial, investorPortalSearch),
          HttpStatus.OK);
    } catch (InterruptedException e) {
      responseEntity = new ResponseEntity<>(
          HttpStatus.SERVICE_UNAVAILABLE);
    }
    return responseEntity;
  }

  /**** InvestorPortal ****/
  @GetMapping(value = "/investor-portal-search")
  public ResponseEntity<Map<String, List<Object>>> getPortalGlobalSearchResults(
      @RequestParam(name = "word", required = true) String word,
      @RequestParam(name = "isPartial", required = true, defaultValue = "true") boolean isPartial) {
    ResponseEntity<Map<String, List<Object>>> responseEntity;
    try {
      responseEntity = new ResponseEntity<>(
          globalSearchService.getResultOfInvestorGlobalSearch(word, isPartial), HttpStatus.OK);
    } catch (InterruptedException e) {
      responseEntity = new ResponseEntity<>(
          HttpStatus.SERVICE_UNAVAILABLE);
    }
    return responseEntity;
  }

}
