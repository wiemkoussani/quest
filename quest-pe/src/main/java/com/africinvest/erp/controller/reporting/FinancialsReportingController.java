package com.africinvest.erp.controller.reporting;

import com.africinvest.erp.dto.financial.FinancialsCustomWidgetConfiguration;
import com.africinvest.erp.dto.reporting.ReportingResultChart;
import com.africinvest.erp.service.Reporting.IFinancialsReportingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/erp/financials-reporting")
public class FinancialsReportingController {

  private final IFinancialsReportingService financialsReportingService;


  @PostMapping
  public ResponseEntity<List<ReportingResultChart>> getData(
      @RequestBody FinancialsCustomWidgetConfiguration widgetConfig) {
    return new ResponseEntity<>(
        financialsReportingService.getData(widgetConfig), HttpStatus.OK);
  }
}
