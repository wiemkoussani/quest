package com.africinvest.erp.controller.deliverables;

import com.africinvest.erp.dto.deliverables.MetricRuleDto;
import com.africinvest.erp.dto.deliverables.MetricsRuleParametersDto;
import com.africinvest.erp.dto.deliverables.TemplatePeriodsTemplatesVisibility;
import com.africinvest.erp.service.Deliverables.IMetricsRulesService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/metrics-rules")
public class MetricsRulesController {

  private final IMetricsRulesService metricRulesService;


  @PostMapping()
  public ResponseEntity<MetricRuleDto> saveMetricRule(@RequestBody MetricRuleDto dto) {
    return new ResponseEntity<>(this.metricRulesService.saveMetricRule(dto),
        HttpStatus.CREATED);
  }

  @GetMapping()
  public ResponseEntity<List<MetricRuleDto>> getAllMetricRule() {
    return new ResponseEntity<>(
        this.metricRulesService.getAllMetricRule(),
        HttpStatus.OK);
  }

  @DeleteMapping(value = "/{ruleId}")
  public void deleteMetricRule(@PathVariable Long ruleId) {
    this.metricRulesService.deleteMetricRule(ruleId);
  }

  @GetMapping(value = "/companies/{companyId}")
  public ResponseEntity<TemplatePeriodsTemplatesVisibility> getAllMetricRulesByCompany(
      @PathVariable Long companyId,
      @RequestParam(name = "category", required = true) String category) {
    return new ResponseEntity<>(
        metricRulesService.getAllMetricRulesByCompany(companyId, category),
        HttpStatus.OK);
  }

  @GetMapping(value = "/parameters")
  public ResponseEntity<MetricsRuleParametersDto> getRuleConfigurationParameters() {
    return new ResponseEntity<>(
        metricRulesService.getRuleConfigurationParameters(), HttpStatus.OK);
  }
}
