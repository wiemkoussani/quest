package com.africinvest.erp.controller.customRule;


import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.customRule.ComplianceAlertDto;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.service.ComplianceAlert.IComplianceAlertService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/compliance-alerts")
public class ComplianceAlertController {

  private final IComplianceAlertService complianceAlertService;


  @GetMapping(value = "/page")
  public ResponseEntity<ResultListWrapper<ComplianceAlertDto>> getComplianceAlertsPage(

      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "id") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "ASC") String order,
      @RequestParam(name = "scope", required = false) AfricinvestEntityEnumType scope,
      @RequestParam(name = "monitoringTargets", required = false) List<Long> monitoringTargets) {
    SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order);
    ResultListWrapper<ComplianceAlertDto> result = complianceAlertService.getComplianceAlertPage(
        page, specificationConfig, itemPerPage, scope, monitoringTargets);
    return new ResponseEntity<>(result, HttpStatus.OK);
  }

  @PostMapping()
  public ResponseEntity<ComplianceAlertDto> saveComplianceAlert(
      @RequestBody ComplianceAlertDto complianceAlertDto) {
    ResponseEntity<ComplianceAlertDto> complianceAlert = null;
    if (complianceAlertDto != null) {
      complianceAlert = new ResponseEntity<>(
          complianceAlertService.saveComplianceAlert(complianceAlertDto), HttpStatus.CREATED);
    }
    return complianceAlert;
  }

  @DeleteMapping(value = "/{alertId}")
  public ResponseEntity<Void> deleteComplianceAlert(@PathVariable Long alertId) {
    complianceAlertService.deleteComplianceAlert(alertId);
    return new ResponseEntity<>(HttpStatus.OK);
  }

  @PutMapping(value = "/activate/{alertId}")
  public ResponseEntity<Void> activateComplianceAlert(@PathVariable Long alertId,
      @RequestBody Boolean active) {
    complianceAlertService.activateComplianceAlert(alertId, active);
    return new ResponseEntity<>(HttpStatus.OK);
  }

}
