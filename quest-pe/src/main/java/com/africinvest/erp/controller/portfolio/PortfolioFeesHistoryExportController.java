package com.africinvest.erp.controller.portfolio;

import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.exportCSVExcel.fees.FeesHistoryExportDto;
import com.africinvest.erp.service.exportExcelCSV.fees.IFeesExportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/portfolio/fees-history")
public class PortfolioFeesHistoryExportController {

  private final IFeesExportService feesExportService;


  @PostMapping("/{feeID}/export")
  @ResponseStatus(value = HttpStatus.OK)
  public @ResponseBody ResponseEntity<DocumentDto> exportFeesHistory(HttpServletRequest request,
                                                                     HttpServletResponse response,
                                                                     @RequestBody FeesHistoryExportDto feesHistoryExportDto,
                                                                     @PathVariable Long feeID) {

    DocumentDto document = feesExportService.exportFeesHistory(request, response, feesHistoryExportDto, feeID);
    return new ResponseEntity<>(document, HttpStatus.OK);

  }
}
