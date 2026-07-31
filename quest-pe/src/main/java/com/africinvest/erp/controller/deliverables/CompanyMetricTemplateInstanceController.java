package com.africinvest.erp.controller.deliverables;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.deliverables.MetricTemplateInstanceDto;
import com.africinvest.erp.dto.deliverables.MetricsPeriodSummary;
import com.africinvest.erp.dto.deliverables.TemplateDto;
import com.africinvest.erp.service.Deliverables.IMetricTemplateInstanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/company-metric-template-instances")
public class CompanyMetricTemplateInstanceController {

  private final IMetricTemplateInstanceService metricTemplateInstanceService;


  @PostMapping(value = "/{companyId}/identifier")
  public void removeMetricTemplateInstanceByCategoryAndIdentifierAndCompanyId(@PathVariable Long companyId,
                                                                              @RequestParam(name = "category", required = true) String category,
                                                                              @RequestBody String identifier) {
    this.metricTemplateInstanceService.removeMetricTemplateInstanceByCategoryAndIdentifierAndCompanyId(
        companyId, category, identifier);
  }

  @GetMapping(value = "/{companyId}/templates/{templateId}/periods/{identifier}/")
  public ResponseEntity<MetricTemplateInstanceDto> findByCompanyAndTemplateAndPeriod(
      @PathVariable Long companyId,
      @PathVariable Long templateId, @PathVariable String identifier) {
    return new ResponseEntity<>(
        metricTemplateInstanceService.findByCompanyAndTemplateAndPeriod(companyId, templateId,
            identifier),
        HttpStatus.OK);
  }

  @GetMapping("/page")
  ResponseEntity<ResultListWrapper<MetricTemplateInstanceDto>> getMetricsTemplateInstancePageByCompany(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "entryField", required = false, defaultValue = "false") boolean atEntryPeriod,
      @RequestParam(name = "itemsPerPage", required = false, defaultValue = "20") int itemsPerPage,
      @RequestParam(name = "category", required = false) String category,
      @RequestParam(name = "companyId", required = false) Long companyId,
      @RequestParam(name = "sortField", required = false, defaultValue = "creationDate") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "DESC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm) {
    SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
        groupByField, searchTerm);
    return new ResponseEntity<>(
        metricTemplateInstanceService.getPageByCompany(companyId, page, itemsPerPage, category,
            atEntryPeriod, specificationConfig),
        HttpStatus.OK);
  }

  @PostMapping(value = "/{companyId}/check/exist-at-entry")
  public ResponseEntity<List<TemplateDto>> checkExistMetricsTemplateInstancesAtEntry(
      @PathVariable Long companyId,
      @RequestBody List<TemplateDto> templates) {
    return new ResponseEntity<>(
        this.metricTemplateInstanceService.checkExistMetricsTemplateInstancesAtEntry(companyId,
            templates),
        HttpStatus.OK);
  }

  @GetMapping(value = "/inv-portal/metrics-summary/{companyId}")
  public ResponseEntity<List<MetricsPeriodSummary>> getMetricsSummaryInv(
      @PathVariable Long companyId,
      @RequestParam(name = "category", required = false) String category) {
    return new ResponseEntity<>(
        metricTemplateInstanceService.getMetricsSummaryInv(companyId, category), HttpStatus.OK);
  }

  @GetMapping(value = "/metrics-summary/{companyId}")
  public ResponseEntity<List<MetricsPeriodSummary>> getMetricsSummary(@PathVariable Long companyId,
                                                                      @RequestParam(name = "category", required = false) String category) {
    return new ResponseEntity<>(
        metricTemplateInstanceService.getMetricsSummary(companyId, category), HttpStatus.OK);
  }
}
