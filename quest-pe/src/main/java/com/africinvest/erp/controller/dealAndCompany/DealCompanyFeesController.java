package com.africinvest.erp.controller.dealAndCompany;

import com.africinvest.erp.dto.commons.FeesDto;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.deal.DealNameDto;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.exception.FeesNotFoundException;
import com.africinvest.erp.service.Commons.IFeesService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/erp/deal-companies/fees")
public class DealCompanyFeesController {

  private final IFeesService feesService;


  public DealCompanyFeesController(IFeesService feesService) {
    this.feesService = feesService;
  }

  @GetMapping(value = "/{dealId}")
  public ResponseEntity<ResultListWrapper<FeesDto>> getFeesPage(@PathVariable Long dealId,
      @RequestParam(name = "page", required = false, defaultValue = "1") int pageNumber,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage) {
    try {
      return new ResponseEntity<>(
          feesService.getDealFeesPage(dealId, pageNumber, itemPerPage), HttpStatus.OK);
    } catch (DealNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @PostMapping(value = "/{dealId}")
  public ResponseEntity<FeesDto> saveFees(@PathVariable Long dealId, @RequestBody FeesDto fees) {
    try {
      return new ResponseEntity<>(feesService.saveFees(dealId, fees), HttpStatus.CREATED);
    } catch (DealNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

  }


  @GetMapping(value = "/{feesId}")
  public ResponseEntity<FeesDto> getFeesById(@PathVariable Long feesId) {
    try {
      return new ResponseEntity<>(feesService.getFeeById(feesId), HttpStatus.OK);
    } catch (FeesNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }


  @GetMapping(value = "/specified-fund")
  public ResponseEntity<List<DealNameDto>> getDealsWithSpecifiedFund() {
    return new ResponseEntity<>(feesService.getAllDealsWithSpecifiedFund(), HttpStatus.OK);
  }

}
