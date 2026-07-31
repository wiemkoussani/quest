package com.africinvest.erp.controller.deliverables;

import com.africinvest.erp.domain.deliverable.Period;
import com.africinvest.erp.dto.deal.HiddenIdentifierDto;
import com.africinvest.erp.dto.deal.HiddenIdentifiersDto;
import com.africinvest.erp.dto.deliverables.*;
import com.africinvest.erp.enumerations.QuestAppTypeEnum;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.service.Deliverables.ICompanyMetricService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/company-metrics")
public class CompanyMetricsController {

  private final ICompanyMetricService companyMetricService;

  @GetMapping(value = "/responsibles/{companyId}")
  ResponseEntity<List<CompanyMetricResponsibleDto>> getResponsibles(@PathVariable Long companyId) {
    return new ResponseEntity<>(
        companyMetricService.getResponsiblesByCompanyId(companyId), HttpStatus.OK);
  }

  @PostMapping(value = "/responsibles/{companyId}")
  ResponseEntity<List<CompanyMetricResponsibleDto>> saveResponsibles(@PathVariable Long companyId,
                                                                     @RequestBody List<CompanyMetricResponsibleDto> reqBody) {
    companyMetricService.saveResponsibles(reqBody, companyId);
    return new ResponseEntity<>(HttpStatus.OK);
  }


  /**
   *
   **/


  @GetMapping(value = "/{companyId}")
  public ResponseEntity<List<TemplateDto>> getAllTemplatesMetricsByCompanyAndCategory(
      @PathVariable Long companyId,
      @RequestParam(name = "category", required = false) String category) {
    return new ResponseEntity<>(
        companyMetricService.getAllTemplatesMetricsByCompanyAndCategory(companyId,
            category),
        HttpStatus.OK);
  }

  @PostMapping(value = "/{companyId}/entry")
  public ResponseEntity<Map<String, List<MetricValueDto>>> getCompanyEntryMetricsByCompany(
      @RequestParam(name = "category", required = false, defaultValue = "Financial") String category,
      @PathVariable Long companyId, @RequestBody MetricFilterDto filter) {
    return new ResponseEntity<>(
        companyMetricService.getCompanyEntryMetricsByCompany(companyId, category, filter, QuestAppTypeEnum.ERP),
        HttpStatus.OK);
  }

  @PostMapping(value = "/investor-portal/{companyId}/entry")
  public ResponseEntity<Map<String, List<MetricValueDto>>> getCompanyEntryMetricsByInvestorPortal(
      @RequestParam(name = "category", required = false, defaultValue = "Financial") String category,
      @PathVariable Long companyId, @RequestBody MetricFilterDto filter) {
    return new ResponseEntity<>(
        companyMetricService.getCompanyEntryMetricsByCompany(companyId, category, filter, QuestAppTypeEnum.INVESTOR),
        HttpStatus.OK);
  }

  @PostMapping(value = "/company-portal/{companyId}/entry")
  public ResponseEntity<Map<String, List<MetricValueDto>>> getCompanyEntryMetricsByCompanyPortal(
      @RequestParam(name = "category", required = false, defaultValue = "Financial") String category,
      @PathVariable Long companyId, @RequestBody MetricFilterDto filter) {
    return new ResponseEntity<>(
        companyMetricService.getCompanyEntryMetricsByCompany(companyId, category, filter, QuestAppTypeEnum.COMPANY),
        HttpStatus.OK);
  }


  @PostMapping(value = "/{companyId}/verify/exist-identifier")
  public ResponseEntity<Boolean> verifyExistIdentifier(@PathVariable Long companyId,
                                                       @RequestBody String identifier,
                                                       @RequestParam(name = "category", required = true) String category) {
    return new ResponseEntity<>(
        companyMetricService.verifyExistIdentifier(companyId, identifier, category),
        HttpStatus.OK);
  }


  @PostMapping(value = "/{companyId}/hide-metric-period")
  public void deletePeriod(@PathVariable Long companyId,
                           @RequestParam(name = "category") String category,
                           @RequestBody MetricIdentifierDto identifierDto) {
    this.companyMetricService.hideSpreadsheetColumn(companyId, category, identifierDto);
  }

  @GetMapping(value = "/{companyId}/hide-metric-period")
  public ResponseEntity<HiddenIdentifierDto> isIdentifierHidden(@PathVariable Long companyId,
                                                                @RequestParam(name = "category") String category,
                                                                @RequestParam(name = "identifier") String identifier) {
    try {
      return new ResponseEntity<>(this.companyMetricService.isIdentifierHidden(companyId, category, identifier), HttpStatus.OK);
    } catch (CompanyNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @GetMapping(value = "/{companyId}/identifiers")
  public ResponseEntity<List<Period>> getAllIdentifiersByCompany(@PathVariable Long companyId,
                                                                 @RequestParam(name = "category",
                                                                     required = false,
                                                                     defaultValue = "Financial") String category) {
    return new ResponseEntity<>(
        companyMetricService.getAllIdentifiersByCompany(companyId, category),
        HttpStatus.OK);
  }

  @GetMapping(value = "/{companyId}/hidden-identifiers")
  public ResponseEntity<HiddenIdentifiersDto> getAllHiddenIdentifiersByCompany(@PathVariable Long companyId,
                                                                               @RequestParam(name = "category",
                                                                                   required = false,
                                                                                   defaultValue = "Financial") String category) {
    return new ResponseEntity<>(
        companyMetricService.getAllHiddenIdentifiersByCompanyAndCategory(companyId, category),
        HttpStatus.OK);
  }


}
