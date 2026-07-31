package com.africinvest.erp.controller.ExportExcelCsv.capitalCall;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.exportCSVExcel.capitalCall.CapitalCallExportDto;
import com.africinvest.erp.dto.fund.CapitalCallAndDistFilter;
import com.africinvest.erp.exception.DocumentNotFoundException;
import com.africinvest.erp.service.exportExcelCSV.capitalCall.ICapitalCallAndDistExportService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/capital-calls-and-dists/export")
public class CapitalCallAndDistExportController {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final ICapitalCallAndDistExportService capitalCallAndDistExportService;

  @PostMapping(value = "/all")
  @ResponseStatus(value = HttpStatus.OK)
  public @ResponseBody ResponseEntity<DocumentDto> exportAllCapitalCallAndDists(
      HttpServletRequest request,
      HttpServletResponse response) {
    try {
      DocumentDto document = capitalCallAndDistExportService.exportAllCapitalCallAndDists(request,
          response);
      return new ResponseEntity<>(document, HttpStatus.OK);
    } catch (DocumentNotFoundException e) {
      logger.error("An error occurred", e);
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @PostMapping()
  @ResponseStatus(value = HttpStatus.OK)
  public @ResponseBody ResponseEntity<DocumentDto> exportCapitalCallAndDists(
      HttpServletRequest request,
      HttpServletResponse response,
      @RequestParam(name = "sortField", required = false, defaultValue = "id") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "ASC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestBody CapitalCallExportDto capitalCallExportDto) {
    SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
        groupByField, searchTerm);
    DocumentDto document = capitalCallAndDistExportService.exportEnhancedCapitalCallAndDists(request,
        response, capitalCallExportDto,
        specificationConfig);
    return new ResponseEntity<>(document, HttpStatus.OK);
  }

  @PostMapping(value = "/filter")
  @ResponseStatus(value = HttpStatus.OK)
  public @ResponseBody ResponseEntity<DocumentDto> exportFiltredCapitalCallAndDists(
      HttpServletRequest request,
      HttpServletResponse response, @RequestBody CapitalCallAndDistFilter filter,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm) {
    try {
      DocumentDto document = capitalCallAndDistExportService.exportFiltredCapitalCallAndDists(
          request, response,
          filter, searchTerm);
      return new ResponseEntity<>(document, HttpStatus.OK);
    } catch (DocumentNotFoundException e) {
      logger.error("An error occurred", e);
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }
}
