package com.africinvest.erp.controller.ExportExcelCsv.fundRaising;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.exportCSVExcel.FundRaising.FundRaisingExportDto;
import com.africinvest.erp.service.exportExcelCSV.fundraising.IFundRaisingExportService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/fund-raisings")
public class FundRaisingExportController {

  private final IFundRaisingExportService fundRaisingExportService;

  @PostMapping(value = "/export")
  @ResponseStatus(value = HttpStatus.OK)
  @PreAuthorize(value = "hasPermission(#user,'exportFundRaisingToExcel')")
  public @ResponseBody ResponseEntity<DocumentDto> exportFundRaising(
      HttpServletRequest request,
      HttpServletResponse response,
      @RequestParam(name = "sortField", required = false, defaultValue = "id") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "DESC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestBody FundRaisingExportDto fundRaisingExportDto) {
    SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
        groupByField, searchTerm);
    DocumentDto document =
        fundRaisingExportService.exportFundRaisings(
            request, response, fundRaisingExportDto, specificationConfig);
    return new ResponseEntity<>(document, HttpStatus.OK);
  }


}
