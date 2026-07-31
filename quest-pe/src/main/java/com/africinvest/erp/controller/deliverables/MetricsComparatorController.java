package com.africinvest.erp.controller.deliverables;

import com.africinvest.erp.dto.company.CompanyMetricsDto;
import com.africinvest.erp.dto.deliverables.MetricTemplateInstanceDto;
import com.africinvest.erp.dto.financial.FinancialAnalysis;
import com.africinvest.erp.service.Deliverables.IMetricsComparatorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/comparator")
public class MetricsComparatorController {

  private final IMetricsComparatorService metricsComparatorService;


  @PostMapping(value = "/{category}")
  ResponseEntity<List<CompanyMetricsDto>> getCompanyMetrics(@PathVariable String category,
                                                            @RequestBody FinancialAnalysis filter) {
    return ResponseEntity.ok(metricsComparatorService.getCompanyMetrics(category, filter));

  }

  @GetMapping(value = "/metric-template-instances")
  ResponseEntity<List<MetricTemplateInstanceDto>> getMetricsTemplateInstance(
      @RequestParam Long companyId,
      @RequestParam String periodIdentifier) {
    return ResponseEntity.ok(
        metricsComparatorService.getMetricTemplateInstance(companyId, periodIdentifier));
  }


}
