package com.africinvest.erp.controller.deal;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.receivable.ReceivableDto;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.service.Commons.IReceivableService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/deals")
public class DealReceivablesController {

  private final IReceivableService receivableService;


  /*** Receivable ***/
  @PostMapping(value = "/receivables/{dealId}")
  public ResponseEntity<ReceivableDto> saveReceivable(@PathVariable Long dealId,
                                                      @RequestBody ReceivableDto receivable) {
    try {
      return new ResponseEntity<>(
          receivableService.saveReceivableAndNotifyDealTeam(dealId, receivable),
          HttpStatus.CREATED);
    } catch (DealNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

  }

  @GetMapping(value = "/receivables/{dealId}")
  public ResponseEntity<ResultListWrapper<ReceivableDto>> getDealCompanyReceivable(
      @PathVariable Long dealId,
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "displayReceivablesParam", required = false, defaultValue = "All") String displayReceivablesParam) {
    try {
      return new ResponseEntity<>(
          receivableService.getDealReceivables(dealId, page, itemPerPage, displayReceivablesParam),
          HttpStatus.OK);
    } catch (DealNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);

    }
  }
}
