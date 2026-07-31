package com.africinvest.erp.controller.deliverables;

import com.africinvest.erp.dto.SpecificMetricDto;
import com.africinvest.erp.dto.deliverables.MetricValueDto;
import com.africinvest.erp.dto.deliverables.MetricsSchemaInjection;
import com.africinvest.erp.service.Deliverables.ITemplateMetricsService;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/templates/metrics")
public class TemplateMetricsController {

  private final ITemplateMetricsService templateMetricsService;


  @GetMapping()
  public ResponseEntity<Map<String, List<MetricValueDto>>> getTemplateMetrics() {
    return new ResponseEntity<>(
        this.templateMetricsService.getAllTemplatesMetrics(),
        HttpStatus.OK);
  }


  @PostMapping(value = "/sheet")
  public ResponseEntity<List<MetricValueDto>> addMetricToTemplateFromExcelLike(
      @RequestBody MetricsSchemaInjection request) {
    return new ResponseEntity<>(
        this.templateMetricsService.addMetricToTemplateFromExcelLike(request),
        HttpStatus.OK);
  }

  @PostMapping(value = "/specifics")
  public ResponseEntity<Void> deleteSpecificMetric(@RequestBody SpecificMetricDto request) {
    this.templateMetricsService.deleteSpecificMetric(request);
    return new ResponseEntity<>(HttpStatus.OK);
  }
}
