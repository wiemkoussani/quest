package com.africinvest.erp.controller.fund;

import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.fund.FundExportFto;
import com.africinvest.erp.service.Fund.IFundExportWithVisibilityService;
import com.africinvest.erp.service.Fund.IFundService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("erp/fund")
public class FundExportController {
  private final IFundService fundService;
  private final IFundExportWithVisibilityService fundExportWithVisibilityService;

  @PostMapping(value = "/export")
  public ResponseEntity<DocumentDto> getFundPage(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "creationDate")
          String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "DESC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestParam(name = "date", required = false) Long calculationDate,
      @RequestParam(name = "ruleId", required = false) long ruleId,
      @RequestBody FundExportFto fundExportFto) {

    DocumentDto documentDto =
        fundExportWithVisibilityService.exportFunds(
            page, itemPerPage, sortField, order, groupByField, searchTerm,
            fundExportFto, calculationDate);
    
    return new ResponseEntity<>(documentDto, HttpStatus.OK);
  }
}
