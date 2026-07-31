package com.africinvest.erp.controller.deliverables;

import com.africinvest.erp.dto.deliverables.MetricValueDto;
import com.africinvest.erp.dto.deliverables.TemplateInstanceDto;
import com.africinvest.erp.exception.TemplateNotFoundException;
import com.africinvest.erp.service.Deliverables.ITemplateInstanceService;
import com.africinvest.erp.service.Deliverables.ITemplateMetricsService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/templates/instances")
public class TemplateInstanceController {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final ITemplateInstanceService templateInstanceService;
  private final ITemplateMetricsService templateMetricsService;


  @GetMapping(value = "/{templateId}/last")
  public ResponseEntity<TemplateInstanceDto> getLastTemplateInstanceByTemplateId(
      @PathVariable Long templateId) {
    return new ResponseEntity<>(
        this.templateInstanceService.getLastTemplateInstanceByTemplateId(templateId), HttpStatus.OK);
  }

  @GetMapping(value = "/periodic-tasks")
  public ResponseEntity getAllValidatedTemplatePeriodicTask() {
    return new ResponseEntity(HttpStatus.OK);
  }

  @GetMapping(value = "/{templateInstanceId}")
  public ResponseEntity<TemplateInstanceDto> getTemplateInstanceById(
      @PathVariable Long templateInstanceId) {
    return new ResponseEntity<>(this.templateInstanceService.getTemplateInstanceById(templateInstanceId),
        HttpStatus.OK);
  }


  @GetMapping(value = "/{templateInstanceId}/decimal-metrics")
  public ResponseEntity<List<MetricValueDto>> getDecimalMetricsByTemplate(
      @PathVariable Long templateInstanceId) {
    return new ResponseEntity<>(
        templateMetricsService.getDecimalMetricsByTemplate(templateInstanceId),
        HttpStatus.OK);
  }

  @GetMapping(value = "/verify/related-metric-template-instance/{templateId}")
  public boolean verifyRelatedMetricTemplateInstance(@PathVariable Long templateId) {
    boolean result = true;
    try {
      result = templateInstanceService.verifyRelatedMetricTemplateInstance(templateId);
    } catch (TemplateNotFoundException e) {
      logger.error("An error occurred", e);
    }
    return result;
  }


}
