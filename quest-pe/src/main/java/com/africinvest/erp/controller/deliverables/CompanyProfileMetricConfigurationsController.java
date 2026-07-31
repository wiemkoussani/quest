package com.africinvest.erp.controller.deliverables;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.company.CompanyProfileMetricConfigDto;
import com.africinvest.erp.dto.deliverables.DeliverableTasksParametersDto;
import com.africinvest.erp.service.Deliverables.ICompanyProfileMetricConfigurationsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/profiles/configurations")
public class CompanyProfileMetricConfigurationsController {

  final ICompanyProfileMetricConfigurationsService companyProfileMetricConfigurationService;

  @GetMapping()
  public ResponseEntity<ResultListWrapper<CompanyProfileMetricConfigDto>> getAllConfigurations() {
    return new ResponseEntity<>(
        companyProfileMetricConfigurationService.getAllConfigurations(), HttpStatus.OK);
  }

  @GetMapping(value = "/parameters/{category}")
  public ResponseEntity<DeliverableTasksParametersDto> getConfigurationsParameters(
      @PathVariable String category,
      @RequestParam(name = "companyId", required = false, defaultValue = "-1") Long companyId) {
    return new ResponseEntity<>(
        companyProfileMetricConfigurationService.getconfigurationsParameters(category, companyId),
        HttpStatus.OK);
  }

  @PostMapping()
  public ResponseEntity<CompanyProfileMetricConfigDto> saveConfiguration(
      @RequestBody CompanyProfileMetricConfigDto dto) {
    return new ResponseEntity<>(
        companyProfileMetricConfigurationService.saveConfiguration(dto),
        HttpStatus.OK);
  }

  @DeleteMapping(value = "/{id}")
  public void deleteConfiguration(@PathVariable Long id) {
    companyProfileMetricConfigurationService.deleteConfiguration(id);
  }


}
