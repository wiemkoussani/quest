package com.africinvest.erp.controller.deliverables;

import com.africinvest.erp.dto.deliverables.MetricConfigurationDto;
import com.africinvest.erp.dto.deliverables.MetricIdentifierDto;
import com.africinvest.erp.service.Deliverables.ICompanyMetricsConfigurationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/company-metrics-configurations")
public class CompanyMetricsConfigurationController {

  private final ICompanyMetricsConfigurationService companyMetricConfigurationService;


  @PostMapping(value = "/{companyId}")
  public ResponseEntity saveCompanyMetricConfiguration(@PathVariable Long companyId,
                                                       @RequestBody MetricConfigurationDto configuration) {
    companyMetricConfigurationService.saveCompanyMetricConfiguration(companyId, configuration);
    return new ResponseEntity<>(HttpStatus.CREATED);
  }

  @PostMapping(value = "/{companyId}/entry")
  public ResponseEntity saveCompanyEntryMetricConfiguration(@PathVariable Long companyId,
                                                            @RequestBody MetricConfigurationDto configuration) {
    companyMetricConfigurationService.saveCompanyEntryMetricConfiguration(companyId, configuration);
    return new ResponseEntity<>(HttpStatus.CREATED);
  }

  @GetMapping(value = "/{companyId}")
  public ResponseEntity<MetricConfigurationDto> getCompanyMetricConfiguration(
      @PathVariable Long companyId,
      @RequestParam(name = "category") String category) {
    return new ResponseEntity<>(
        companyMetricConfigurationService.getCompanyMetricConfiguration(companyId, category),
        HttpStatus.OK);
  }

  @GetMapping(value = "/{companyId}/entry")
  public ResponseEntity<MetricConfigurationDto> getCompanyEntryMetricConfiguration(
      @PathVariable Long companyId) {
    return new ResponseEntity<>(
        companyMetricConfigurationService.getCompanyEntryMetricConfiguration(companyId), HttpStatus.OK);
  }

  @PostMapping(value = "/{companyId}/identifiers-set")
  public ResponseEntity saveMetricConfigurationWithIdentifiersSet(@PathVariable Long companyId,
                                                                  @RequestParam(name = "category", required = true) String category,
                                                                  @RequestBody List<MetricIdentifierDto> dto) {
    companyMetricConfigurationService.saveMetricConfigurationIdentifiersSet(companyId, category, dto);
    return new ResponseEntity<>(HttpStatus.CREATED);
  }

}
