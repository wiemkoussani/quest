package com.africinvest.erp.controller.ExportExcelCsv.cashflow;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.exportCSVExcel.cashflow.CashflowExportDto;
import com.africinvest.erp.dto.fund.FundCashflowFilterDto;
import com.africinvest.erp.service.exportExcelCSV.cashflow.ICashFlowValuationExportService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/fund-cashflows")
public class FundCashflowExportController {

  private final ICashFlowValuationExportService cashFlowValuationExportService;

  @PostMapping(value = "/export")
  @ResponseStatus(value = HttpStatus.OK)
  @PreAuthorize(value = "hasPermission(#user,'exportFundCashflowToExcel')")
  public @ResponseBody ResponseEntity<DocumentDto> exportCashflows(
      HttpServletRequest request,
      HttpServletResponse response,
      @RequestParam(name = "sortField", required = false, defaultValue = "id") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "DESC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestBody CashflowExportDto cashflowExportDto) {
    SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
        groupByField, searchTerm);
    DocumentDto document =
        cashFlowValuationExportService.exportEnhanced(
            request, response, cashflowExportDto, specificationConfig);
    return new ResponseEntity<>(document, HttpStatus.OK);
  }

  @PostMapping(value = "/inv-portal/export/filter")
  @ResponseStatus(value = HttpStatus.OK)
  public @ResponseBody ResponseEntity<DocumentDto> exportPortalFiltredCashflows(
      HttpServletRequest request,
      HttpServletResponse response,
      @RequestParam(name = "sortField", required = false, defaultValue = "id") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "ASC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestBody FundCashflowFilterDto filter) {
    SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
        groupByField, searchTerm);
    DocumentDto document = cashFlowValuationExportService.exportCashFlows(request, response, filter,
        specificationConfig);
    return new ResponseEntity<>(document, HttpStatus.OK);
  }


}
