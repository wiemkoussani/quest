package com.africinvest.erp.controller.deliverables;

import com.africinvest.erp.dto.ai.AiInsightDTO;
import com.africinvest.erp.dto.deal.DealMetrics;
import com.africinvest.erp.dto.deal.DealMetricsWithContextDto;
import com.africinvest.erp.dto.deliverables.MetricFilterDto;
import com.africinvest.erp.dto.deliverables.MetricValueDto;
import com.africinvest.erp.enumerations.QuestAppTypeEnum;
import com.africinvest.erp.service.Deliverables.IDealMetricsService;
import java.security.Principal;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/company-metrics")
public class DealMetricsController {

  private final IDealMetricsService dealMetricsService;

  @PostMapping(value = "/{companyId}")
  public ResponseEntity<DealMetrics> getMetricsByCompany(
      @RequestParam(name = "category", required = false) String category,
      @PathVariable Long companyId,
      @RequestBody MetricFilterDto filter) {
    return new ResponseEntity<>(
        dealMetricsService.getMetricsByCompany(companyId, category, filter, QuestAppTypeEnum.ERP),
        HttpStatus.OK);
  }

  @GetMapping(value = {"/{companyId}/deal/{dealId}/category/{category}", "/{companyId}/deal/{dealId}"})
  public ResponseEntity<DealMetrics> getMetricsByCompanyAndDeal(
      @PathVariable Long companyId,
      @PathVariable Long dealId,
      @PathVariable(required = false) String category) {
    return new ResponseEntity<>(
        dealMetricsService.getMetricsByCompanyAndDeal(companyId, dealId, category == null ? "null" : category),
        HttpStatus.OK);
  }

  @PostMapping(value = "/enable-disable-identifier/{companyId}")
  public ResponseEntity<Void> enableDisableIdentifierByCompanyAndCategory(
      @PathVariable Long companyId,
      @RequestParam(name = "category") String category,
      @RequestParam(name = "identifier") String identifier) {
    dealMetricsService.enableDisableIdentifierByCompanyAndCategory(companyId, category, identifier);
    return new ResponseEntity<>(HttpStatus.OK);
  }

  @PostMapping(value = "/company-portal/{companyId}")
  public ResponseEntity<DealMetrics> getMetricsByCompanyPortal(
      @RequestParam(name = "category", required = false) String category,
      @PathVariable Long companyId,
      @RequestBody MetricFilterDto filter) {
    return new ResponseEntity<>(
        dealMetricsService.getMetricsByCompany(companyId, category, filter, QuestAppTypeEnum.COMPANY),
        HttpStatus.OK);
  }

  /**
   * Investor portal
   **/
  @PostMapping(value = "/inv-portal/{companyId}")
  public ResponseEntity<Map<String, List<MetricValueDto>>> getInvestPortalMetricsByCompany(
      @RequestParam(name = "category", required = false) String category,
      @PathVariable Long companyId,
      @RequestBody MetricFilterDto filter) {
    return new ResponseEntity<>(
        dealMetricsService.getInvestPortalMetricsByCompany(companyId, category, filter),
        HttpStatus.OK);
  }

  @GetMapping(value = "/{companyId}/parameters")
  public ResponseEntity<MetricFilterDto> getMetricFilterParameters(@PathVariable Long companyId,
      @RequestParam(name = "category") String category) {
    return new ResponseEntity<>(
        dealMetricsService.getFilterParameters(companyId, category),
        HttpStatus.CREATED);
  }

  @GetMapping(value = "/{companyId}/entry-parameters")
  public ResponseEntity<MetricFilterDto> getEntryMetricFilterParameters(
      @PathVariable Long companyId,
      @RequestParam(name = "category", required = false) String category) {
    return new ResponseEntity<>(
        dealMetricsService.getFilterParameters(companyId, category),
        HttpStatus.CREATED);
  }

  @GetMapping(value = "/in-portfolio")
  public ResponseEntity<List<DealMetricsWithContextDto>> getAllInPortfolioDealMetrics() {
    return new ResponseEntity<>(dealMetricsService.getAllInPortfolioDealMetrics(), HttpStatus.OK);
  }

  @PostMapping(value = "/{companyId}/ai-insight")
  public ResponseEntity<AiInsightDTO> analyseMetricsUsingGpt(
      @PathVariable Long companyId,
      @RequestBody DealMetrics dealMetrics,
      Principal principal
  ) {
    return ResponseEntity.ok(
        dealMetricsService.analyseMetrics(dealMetrics, companyId, principal));
  }
}
