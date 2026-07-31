package com.africinvest.erp.controller.ExportExcelCsv.Instruments;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.exportCSVExcel.InstrumentsExportDto.InstrumentsExportDto;
import com.africinvest.erp.service.exportExcelCSV.instruments.IInstrumentsExportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/instruments/export")
public class InstrumentsExportController {

  private final IInstrumentsExportService instrumentsExportService;

  @PostMapping
  public @ResponseBody ResponseEntity<DocumentDto> exportInstruments(
      @RequestParam(name = "sortField", required = false, defaultValue = "id") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "DESC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "companyId", required = false) Long companyId,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestBody InstrumentsExportDto instrumentsExportDto) {
    SpecificationConfig specificationConfig =
        new SpecificationConfig(sortField, order, groupByField, searchTerm);

    DocumentDto document =
        instrumentsExportService.exportInstruments(companyId,instrumentsExportDto, specificationConfig);
    return new ResponseEntity<>(document, HttpStatus.OK);
  }
}
