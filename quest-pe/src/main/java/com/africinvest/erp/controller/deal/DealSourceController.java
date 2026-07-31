package com.africinvest.erp.controller.deal;

import com.africinvest.erp.dto.deal.DealSourceDto;
import com.africinvest.erp.service.Deal.IDealSourceService;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/erp/deals")
@RequiredArgsConstructor
public class DealSourceController {

  private final IDealSourceService dealSourceService;

  @PostMapping(value = "/{dealId}/sources")
  public ResponseEntity<DealSourceDto> saveDealSource(
      @PathVariable Long dealId, @RequestBody DealSourceDto dealSourceDto) {
    return new ResponseEntity<>(
        dealSourceService.saveDealSourceAndUpdateDeal(dealId, dealSourceDto), HttpStatus.OK);
  }

  @GetMapping(value = "/{dealId}/sources")
  public ResponseEntity<Set<DealSourceDto>> getDealSourcesByDealId(@PathVariable Long dealId) {
    ResponseEntity<Set<DealSourceDto>> dealSources;
    dealSources =
        new ResponseEntity<>(dealSourceService.getDealSourcesByDealId(dealId), HttpStatus.OK);
    return dealSources;
  }

  @DeleteMapping(value = "/sources/{dealSourceId}/{dealId}")
  public void deleteDealSource(@PathVariable Long dealSourceId, @PathVariable Long dealId) {
    dealSourceService.deleteDealSource(dealSourceId, dealId);
  }
}
