package com.africinvest.erp.controller.companyAndDealOpportunity;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.deal.DealDetailsDto;
import com.africinvest.erp.dto.deal.DealNameCheckDto;
import com.africinvest.erp.dto.dealAndCompanyOpportunity.DealOpportunityDto;
import com.africinvest.erp.dto.task.StatusHistoryDto;
import com.africinvest.erp.service.dealAndCompanyOpportunity.IDealOpportunityService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/deals-opportunities")
public class DealOpportunityController {


  private final IDealOpportunityService dealOpportunityService;

  @GetMapping
  public ResponseEntity<ResultListWrapper<DealDetailsDto>> getDealOpportunityBySicarCompany(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage) {
    return new ResponseEntity<>(dealOpportunityService.getDealOpportunityBySicarCompany(page, itemPerPage), HttpStatus.OK);
  }

  @GetMapping(value = "/rejected-deal/company/{id}")
  public ResponseEntity<DealDetailsDto> getRejectedDealOpportunityByRejectedCompany(@PathVariable("id") Long id) {
    return new ResponseEntity<>(dealOpportunityService.getRejectedDealOpportunityByRejectedCompany(id), HttpStatus.OK);
  }

  @GetMapping(value = "/history/{dealId}")
  public ResponseEntity<List<StatusHistoryDto>> getDealOpportunityStatusHistory(@PathVariable("dealId") Long dealId) {
    return new ResponseEntity<>(dealOpportunityService.getDealOpportunityStatusHistory(dealId), HttpStatus.OK);
  }

  @PostMapping(value = "/check/name-existence")
  public ResponseEntity<Map<String, Boolean>> checkDealOpportunityNameExistence(
      @RequestBody(required = true) DealNameCheckDto dealNameCheckDto) {
    Map<String, Boolean> map = new HashMap<>();
    map.put("result", dealOpportunityService.checkDealOpportunityExistence(dealNameCheckDto));
    return new ResponseEntity<>(map, HttpStatus.OK);
  }

}
