package com.africinvest.erp.controller.impactData;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.financial.FinancialAnalysis;
import com.africinvest.erp.dto.impactData.ImpactAnalysisResultDto;
import com.africinvest.erp.dto.impactData.ImpactDataDto;
import com.africinvest.erp.dto.impactData.ImpactFilter;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.service.impactData.IImpactCompanyService;
import com.africinvest.erp.service.impactData.IImpactDataService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/impacts")
public class ImpactDataController {


  private final IImpactDataService impactDataService;
  private final IImpactCompanyService impactCompanyService;


  @GetMapping()
  public ResponseEntity<ResultListWrapper<ImpactDataDto>> getImpactDataPage(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage) {
    return new ResponseEntity<>(
        impactDataService.getImpactDataPage(page, itemPerPage), HttpStatus.OK);
  }

  @GetMapping(value = "/{impactId}")
  public ResponseEntity<ImpactDataDto> getImpactData(@PathVariable Long impactId) {

    return new ResponseEntity<>(
        impactDataService.getImpactDataById(impactId),
        HttpStatus.OK);
  }


  @PostMapping(value = "/filter")
  public ResponseEntity<ResultListWrapper<ImpactDataDto>> getFiltredImpacts(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemsPerPage", required = false, defaultValue = "20") int itemsPerPage,
      @RequestBody ImpactFilter filter) {
    return new ResponseEntity<>(
        impactDataService.getFiltredImpact(filter, page, itemsPerPage), HttpStatus.OK);
  }


  @GetMapping(value = "/deals/{dealId}")
  public ResponseEntity<List<ImpactDataDto>> getDealCompanyImpacts(@PathVariable Long dealId) {

    try {
      return new ResponseEntity<>(
          impactCompanyService.getDealCompanyImpacts(dealId),
          HttpStatus.OK);
    } catch (DealNotFoundException | CompanyNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

  }

  @GetMapping(value = "/companies/{companyId}")
  public ResponseEntity<List<ImpactDataDto>> getCompanyImpacts(@PathVariable Long companyId) {

    try {
      return new ResponseEntity<>(
          impactCompanyService.getCompanyImpacts(companyId),
          HttpStatus.OK);
    } catch (CompanyNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

  }

  @DeleteMapping(value = "/{impactId}")
  public void deleteImpact(@PathVariable Long impactId) {
    impactCompanyService.deleteImpact(impactId);
  }


  @PostMapping(value = "/comparator/filter")
  public ResponseEntity<List<ImpactAnalysisResultDto>> getFilteredImpactOverview(
      @RequestBody FinancialAnalysis analysis) {
    return new ResponseEntity<>(
        impactDataService.getImpactAnalysis(analysis),
        HttpStatus.OK);
  }


}
