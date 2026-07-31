package com.africinvest.erp.controller.portfolio;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.FeesFilterDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.exportCSVExcel.fees.FeesExportDto;
import com.africinvest.erp.exception.DocumentNotFoundException;
import com.africinvest.erp.service.exportExcelCSV.fees.IFeesExportService;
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
@RequestMapping("/erp/portfolios/fees/export")
public class PortFolioFeesExportController {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final IFeesExportService feesExportService;

  @PostMapping(value = "/filter")
  @ResponseStatus(value = HttpStatus.OK)
  public @ResponseBody ResponseEntity<DocumentDto> exportFiltredFees(HttpServletRequest request,
      HttpServletResponse response, @RequestBody FeesFilterDto filter) {
    try {
      DocumentDto document = feesExportService.exportFiltredFees(request, response, filter);
      return new ResponseEntity<>(document, HttpStatus.OK);
    } catch (DocumentNotFoundException e) {
      logger.error("An error occurred", e);
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @PostMapping("/all")
  @ResponseStatus(value = HttpStatus.OK)
  public @ResponseBody ResponseEntity<DocumentDto> exportAllFees(HttpServletRequest request,
      HttpServletResponse response) {
    try {
      DocumentDto document = feesExportService.exportAllFees(request, response);
      return new ResponseEntity<>(document, HttpStatus.OK);
    } catch (DocumentNotFoundException e) {
      logger.error("An error occurred", e);
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @PostMapping()
  @ResponseStatus(value = HttpStatus.OK)
  public @ResponseBody ResponseEntity<DocumentDto> exportFees(
      HttpServletRequest request,
      HttpServletResponse response,
      @RequestParam(name = "sortField", required = false, defaultValue = "id") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "ASC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestBody FeesExportDto feesExportDto) {
    SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
        groupByField, searchTerm);
    DocumentDto document =
        feesExportService.exportEnhancedFees(request, response, feesExportDto, specificationConfig);
    return new ResponseEntity<>(document, HttpStatus.OK);
  }

  @PostMapping(value = "/register/{feesId}")
  @ResponseStatus(value = HttpStatus.OK)
  public @ResponseBody ResponseEntity<DocumentDto> exportRegisterFees(@PathVariable Long feesId) {
    try {
      DocumentDto document = feesExportService.exportRegisterFees(feesId);
      return new ResponseEntity<>(document, HttpStatus.OK);
    } catch (DocumentNotFoundException e) {
      logger.error("An error occurred", e);
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @PostMapping(value = "/register/all")
  @ResponseStatus(value = HttpStatus.OK)
  public @ResponseBody ResponseEntity<DocumentDto> exportAllRegisterFees() {
    try {
      DocumentDto document = feesExportService.exportAllRegisterFees();
      return new ResponseEntity<>(document, HttpStatus.OK);
    } catch (DocumentNotFoundException e) {
      logger.error("An error occurred", e);
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @PostMapping(value = "/register/filtered")
  @ResponseStatus(value = HttpStatus.OK)
  public @ResponseBody ResponseEntity<DocumentDto> exportFilteredRegisterFees(
      HttpServletRequest request,
      HttpServletResponse response, @RequestBody FeesFilterDto filter) {
    try {
      DocumentDto document = feesExportService.exportFiltredRegisterFees(request, response, filter);
      return new ResponseEntity<>(document, HttpStatus.OK);
    } catch (DocumentNotFoundException e) {
      logger.error("An error occurred", e);
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }
}
