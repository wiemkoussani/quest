package com.africinvest.erp.controller.ExportExcelCsv.events;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.exportCSVExcel.events.EventsExportDto;
import com.africinvest.erp.service.exportExcelCSV.events.IEventExportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/events")
public class EventExportController {

  private final IEventExportService eventExportService;

  @RequestMapping(value = "/export")
  public ResponseEntity<DocumentDto> getFundRaisingEventExport(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "id") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "DESC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "displayEventParam", required = false, defaultValue = "all") String displayEventParam,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestBody EventsExportDto eventsExportDto) {


    SpecificationConfig specificationConfig =
        new SpecificationConfig(sortField, order, groupByField, searchTerm);
    return new ResponseEntity<>(
        eventExportService.exportEvents(
            specificationConfig, eventsExportDto, displayEventParam),
        HttpStatus.OK);
  }
}
