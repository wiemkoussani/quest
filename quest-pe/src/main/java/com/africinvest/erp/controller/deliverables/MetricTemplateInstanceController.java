package com.africinvest.erp.controller.deliverables;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.deliverables.*;
import com.africinvest.erp.dto.financial.FinancialReportingWidgetFilter;
import com.africinvest.erp.service.Deliverables.IMetricTemplateInstanceService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/metric-template-instances")
public class MetricTemplateInstanceController {

  private final IMetricTemplateInstanceService metricTemplateInstanceService;

  @PostMapping("/list")
  ResponseEntity<ResultListWrapper<MetricTemplateInstanceDto>> getMetricsTemplateInstancePage(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemsPerPage", required = false, defaultValue = "20") int itemsPerPage,
      @RequestParam(name = "category", required = false) String category,
      @RequestParam(name = "sortField", required = false, defaultValue = "creationDate") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "DESC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestBody MetricsListFilterDto metricsListFilterDto) {
    SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
        groupByField, searchTerm);
    return new ResponseEntity<>(
        metricTemplateInstanceService.getPage(page, specificationConfig, itemsPerPage, category, metricsListFilterDto),
        HttpStatus.OK);
  }


  @PostMapping
  ResponseEntity<MetricTemplateInstanceDto> saveMetricTemplateInstance(
      @RequestBody MetricTemplateInstanceDto metricTemplateInstanceToSave) {
    return new ResponseEntity<>(
        metricTemplateInstanceService.saveMetricTemplateInstance(metricTemplateInstanceToSave),
        HttpStatus.CREATED);
  }

  @PutMapping(value = "/{metricTemplateInstanceId}")
  ResponseEntity<MetricTemplateInstanceDto> updateMetricTemplateInstance(
      @PathVariable Long metricTemplateInstanceId,
      @RequestBody MetricTemplateInstanceDto metricTemplateInstanceToSave) {
    return ResponseEntity.ok(
        metricTemplateInstanceService.updateMetricTemplateInstance(metricTemplateInstanceId,
            metricTemplateInstanceToSave));
  }

  @DeleteMapping("/{metricId}")
  public ResponseEntity deleteMetricTemplateInstance(@PathVariable Long metricId) {
    metricTemplateInstanceService.deleteMetricTemplateInstanceDto(metricId);
    return new ResponseEntity<>(HttpStatus.OK);
  }


  @PostMapping(value = "/check/exist")
  public boolean verifyExitingTemplateMetricInstance(
      @RequestBody MetricTemplateInstanceDto metricTemplateInstanceDto) {
    return this.metricTemplateInstanceService.verifyExitingTemplateMetricInstance(
        metricTemplateInstanceDto);
  }


  @GetMapping(value = "/metrics-categories")
  public ResponseEntity<List<ParameterDto>> getMetricsCategories() {
    return new ResponseEntity<>(
        metricTemplateInstanceService.getMetricsCategories(),
        HttpStatus.OK);
  }

  @PostMapping(value = "/period-mark")
  public ResponseEntity<Void> setPeriodMark(@RequestBody PeriodMarkRequest periodMarkRequest) {
    metricTemplateInstanceService.setPeriodMark(periodMarkRequest);
    return new ResponseEntity<>(HttpStatus.OK);
  }

  @PostMapping(value = "/resolve-conflicts")
  public ResponseEntity resolveMetricTemplateInstanceConflicts(
      @RequestBody MetricConflictResolutionDto resolutionDto) {
    metricTemplateInstanceService.resolveConflicts(resolutionDto);
    return new ResponseEntity<>(HttpStatus.CREATED);
  }

  @PostMapping(value = "/financials-metrics")
  public ResponseEntity<List<DraggableCompanyMetric>> fetchFinancialsMetrics(
      @RequestBody FinancialReportingWidgetFilter filter) {
    return ResponseEntity.ok(
        metricTemplateInstanceService.fetchFinancialsMetrics(filter.getSelectedCompanies(),
            filter.getDatePeriodFilter(), filter.getSelectedMetrics()));
  }


}
