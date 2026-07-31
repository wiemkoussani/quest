package com.africinvest.erp.controller.deliverables;

import com.africinvest.erp.dto.MetricAggregationRequest;
import com.africinvest.erp.dto.MetricsAggregationDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.service.Deliverables.IMetricsMonitoringService;
import com.africinvest.erp.service.exportExcelCSV.IMetricMonitoringExportService;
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
@RequestMapping("/erp/metrics-monitoring")
public class MetricsMonitoringController {

  private final IMetricsMonitoringService metricsMonitoringService;
  private final IMetricMonitoringExportService metricMonitoringExportService;


  @PostMapping
  public ResponseEntity<List<MetricsAggregationDto>> getAggregationTable(
      @RequestBody MetricAggregationRequest request) {
    return new ResponseEntity<>(metricsMonitoringService.getAggregationTable(request),
        HttpStatus.OK);
  }

  @PostMapping(path = "/export")
  public ResponseEntity<DocumentDto> exportAggregationTable(
      @RequestBody MetricAggregationRequest request) {
    return new ResponseEntity<>(
        metricMonitoringExportService.exportMetricMonitoring(request), HttpStatus.OK);
  }
}
