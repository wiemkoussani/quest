package com.africinvest.erp.controller.deliverables;

import com.africinvest.erp.dto.comparator.MetricComparatorConfigurationDto;
import com.africinvest.erp.service.Deliverables.IMetricsComparatorConfigurationService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/comparator/configurations")
public class MetricsComparatorConfigurationController {

  private final IMetricsComparatorConfigurationService metricsComparatorConfigurationService;


  @PostMapping()
  public ResponseEntity<MetricComparatorConfigurationDto> postPortalComparatorParameters(
      @RequestBody MetricComparatorConfigurationDto comparatorConfiguration) {
    return new ResponseEntity<>(
        metricsComparatorConfigurationService.saveComparatorConfiguration(comparatorConfiguration),
        HttpStatus.OK);
  }

  @GetMapping(value = "/{category}")
  public ResponseEntity<List<MetricComparatorConfigurationDto>> getConfigurationByCategory(
      @PathVariable String category) {
    return new ResponseEntity<>(
        metricsComparatorConfigurationService.getConfigurationByMetricCategory(category), HttpStatus.OK);
  }
}
