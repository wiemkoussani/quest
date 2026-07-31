package com.africinvest.erp.controller.commons;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.exportCSVExcel.receivable.ReceivableExportDto;
import com.africinvest.erp.service.Commons.IReceivableExportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("erp/receivables")
public class ReceivableExportController {
  private final IReceivableExportService receivableExportService;

  @PostMapping("export")
  public ResponseEntity<DocumentDto> getReceivablePage(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "invoiceDate")
          String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "DESC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestParam(name = "receivableType", required = false, defaultValue = "all")
          String receivableType,
      @RequestBody ReceivableExportDto receivableExportDto) {

    SpecificationConfig specificationConfig =
        new SpecificationConfig(sortField, order, groupByField, searchTerm);
    return new ResponseEntity<>(
        receivableExportService.exportReceivable(
            specificationConfig, receivableExportDto, receivableType),
        HttpStatus.OK);
  }
}
