package com.africinvest.erp.controller.portfolio;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.receivable.ReceivableDto;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.service.Commons.IReceivableService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/portfolios/receivables")
public class PortfolioReceivableController {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final IReceivableService receivableService;

  @GetMapping()
  public ResponseEntity<ResultListWrapper<ReceivableDto>> getReceivables(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortParam", required = false, defaultValue = "invoiceDate") String sortParam,
      @RequestParam(name = "displayReceivablesParam", required = false, defaultValue = "All") String displayReceivablesParam) {
    return new ResponseEntity<>(
        receivableService.getReceivables(page, itemPerPage, sortParam, displayReceivablesParam),
        HttpStatus.OK);
  }

  @PostMapping()
  @PreAuthorize(value = "hasPermission(#user,'addReceivable')")
  public ResponseEntity<ReceivableDto> savePortfolioReceivableAndNotifyDealTeam(@RequestBody ReceivableDto receivable) {
    ResponseEntity<ReceivableDto> responseEntity = new ResponseEntity<>(
        HttpStatus.BAD_REQUEST);
    try {
      responseEntity = new ResponseEntity<>(
          receivableService.savePortfolioReceivableAndNotifyDealTeam(receivable),
          HttpStatus.CREATED);
    } catch (DealNotFoundException e) {
      logger.error("An error occurred", e);
    }
    return responseEntity;
  }

  @DeleteMapping(value = "/{receivableId}")
  public void deleteReceivable(@PathVariable Long receivableId) {
    receivableService.deleteReceivable(receivableId, null);
  }

}
