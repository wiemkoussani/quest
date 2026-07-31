package com.africinvest.erp.controller.deliverables;

import com.africinvest.erp.dto.deliverables.EmptyMandatoryFieldsLocation;
import com.africinvest.erp.dto.deliverables.MetricFilterDto;
import com.africinvest.erp.dto.deliverables.MetricValueDto;
import com.africinvest.erp.dto.deliverables.TemplateInstanceDto;
import com.africinvest.erp.service.Deliverables.IDealMetricsService;
import com.africinvest.erp.service.Deliverables.IDeliverableTaskMetricsService;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/tasks/instances")
public class DeliverableTasksInstancesController {

  private final IDealMetricsService dealMetricsService;
  private final IDeliverableTaskMetricsService deliverableTasksMetricsService;


  @PostMapping(value = "/{deliverableTaskInstanceId}")
  public ResponseEntity<Map<String, List<MetricValueDto>>> getTaskMetricsByCompany(
      @RequestParam(name = "category", required = false) String category,
      @PathVariable Long deliverableTaskInstanceId, @RequestBody MetricFilterDto filter) {
    return new ResponseEntity<>(
        dealMetricsService.getTaskMetricsByCompany(deliverableTaskInstanceId, category,
            filter),
        HttpStatus.OK);
  }


  @PostMapping(value = "/{deliverableTaskInstanceId}/empty-mandatory-fields")
  public ResponseEntity<List<EmptyMandatoryFieldsLocation>> verifyMandatoryFields(
      @RequestParam(name = "category", required = false) String category,
      @PathVariable Long deliverableTaskInstanceId, @RequestBody MetricFilterDto filter) {
    return new ResponseEntity<>(
        deliverableTasksMetricsService.verifyMandatoryFields(deliverableTaskInstanceId, category, filter),
        HttpStatus.OK);
  }

  @GetMapping(value = "/last-template-instance/{taskId}")
  public ResponseEntity<TemplateInstanceDto> getTaskRelatedTemplateInstance(
      @PathVariable Long taskId) {
    return new ResponseEntity<>(deliverableTasksMetricsService.getTaskRelatedTemplateInstance(taskId),
        HttpStatus.OK);
  }


  @GetMapping(value = "/metric-parameters/{taskInstanceId}")
  public ResponseEntity<MetricFilterDto> getMetricFilterParameters(
      @PathVariable Long taskInstanceId,
      @RequestParam(name = "category") String category) {
    return new ResponseEntity<>(
        deliverableTasksMetricsService.getFilterParameters(taskInstanceId, category), HttpStatus.CREATED);
  }
}
