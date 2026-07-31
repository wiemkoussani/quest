package com.africinvest.erp.controller.deliverables;

import com.africinvest.erp.dto.deliverables.MetricValueAndDealInfoDto;
import com.africinvest.erp.dto.deliverables.MetricValueDto;
import com.africinvest.erp.dto.deliverables.MetricValuesAndDealInfoDto;
import com.africinvest.erp.dto.deliverables.SubmissionAtPeriodDto;
import com.africinvest.erp.service.Deliverables.IMetricValueService;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/erp/metrics-values")
@RequiredArgsConstructor
public class MetricsValuesController {

  private final IMetricValueService metricValueService;


  @PostMapping(value = "/recalculate-formula")
  public ResponseEntity<MetricValueDto> recalculateFormula(@RequestBody MetricValueDto metricDto) {
    return new ResponseEntity<>(metricValueService.recalculateFormula(metricDto),
        HttpStatus.OK);
  }

  @PostMapping(value = "/metric-unit")
  public ResponseEntity saveMetricUnit(@RequestBody MetricValueDto metricDto) {
    metricValueService.saveMetricUnit(metricDto);
    return new ResponseEntity<>(HttpStatus.OK);
  }


  @PostMapping(value = "/metric-formula")
  public ResponseEntity<MetricValueDto> updateMetricFormulaValue(
      @RequestBody MetricValueDto metricDto) {
    return new ResponseEntity<>(
        metricValueService.updateMetricFormulaValue(metricDto),
        HttpStatus.CREATED);
  }

  @PostMapping(value = "/multiple")
  public ResponseEntity<Map<String, Long>> saveMultipleMetric(
      @RequestBody MetricValuesAndDealInfoDto metricsDto) {
    return new ResponseEntity<>(
        metricValueService.saveMultipleMetricValue(metricsDto.getMetricValues(), metricsDto.getDealMetricInfo()), HttpStatus.OK);
  }

  @PostMapping()
  public ResponseEntity<Long> saveMetric(@RequestBody MetricValueDto metricDto) {
    return new ResponseEntity<>(metricValueService.saveMetricValue(metricDto, null),
        HttpStatus.CREATED);
  }

  @PostMapping(value = "/convert")
  public ResponseEntity<Long> saveMetricWithConversion(@RequestBody MetricValueAndDealInfoDto metricDto) {
    return new ResponseEntity<>(metricValueService.saveMetricValue(metricDto.getMetricValue(), metricDto.getDealMetricInfo()),
        HttpStatus.CREATED);
  }

  @PostMapping(value = "/{companyId}/{category}/{template}/memory")
  public ResponseEntity<String> calculateMetricsWithoutPersist(@PathVariable Long companyId,
      @PathVariable String category, @PathVariable String template,
      @RequestBody SubmissionAtPeriodDto submissionAtPeriodDto, @RequestParam(name = "templateInstanceId") Long templateInstanceId ) {
    return new ResponseEntity<>(
        metricValueService.calculateMetricsWithoutPersist(companyId, category, template,templateInstanceId,
            submissionAtPeriodDto), HttpStatus.CREATED);
  }

}
