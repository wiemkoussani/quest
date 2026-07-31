package com.africinvest.erp.controller.shareholding;

import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.service.exportExcelCSV.IShareholdingExportService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/shareholding/v2/export")
public class ShareholdingExportController {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final IShareholdingExportService shareholdingExportService;

  @GetMapping(value = "/cap-tables/{dealId}")
  public ResponseEntity<DocumentDto> exportCapTable(@PathVariable Long dealId,
      @RequestParam("entityType") String entityType, @RequestParam("name") String name,
      @RequestParam(name = "isLastEventOnly", required = false, defaultValue = "false") boolean isLastEventOnly,
      @RequestParam(name = "fundName", required = true) String fundName,
      @RequestParam(name = "companyName", required = true) String companyName) {
    DocumentDto documentDto = null;
    try {
      documentDto = shareholdingExportService.getCapTableDocument(dealId,
          AfricinvestEntityEnumType.valueOf(entityType), isLastEventOnly, fundName, companyName,
          name);
    } catch (DealNotFoundException | CompanyNotFoundException e) {
      logger.error("An error occurred", e);
    }
    return new ResponseEntity<>(documentDto, HttpStatus.OK);
  }


}
