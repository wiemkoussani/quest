package com.africinvest.erp.controller.company;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.receivable.ReceivableDto;
import com.africinvest.erp.service.Commons.IReceivableService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/companies")
public class CompanyReceivablesController {

  private final IReceivableService receivableService;



  /*** Receivable ***/
  @GetMapping(value = "/receivables/{companyId}")
  public ResponseEntity<ResultListWrapper<ReceivableDto>> getDealCompanyReceivable(
      @PathVariable Long companyId,
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "displayReceivablesParam", required = false, defaultValue = "All") String displayReceivablesParam) {
    return new ResponseEntity<>(
        receivableService.getCompanyReceivables(companyId, page, itemPerPage,
            displayReceivablesParam), HttpStatus.OK);

  }
}
