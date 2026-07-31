package com.africinvest.erp.controller.dealAndCompanyOpportunity;

import com.africinvest.erp.dto.configuration.FieldConfigurationShortcutDto;
import com.africinvest.erp.service.Company.ICompanyParameterService;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/companies-and-deals-opportunities")
public class CompanyOpportunityVisibilityController {

  private final ICompanyParameterService companyParameterService;

  @GetMapping(value = "/fields")
  public ResponseEntity<Map<String, List<FieldConfigurationShortcutDto>>> getOverviewFields() {
    return new ResponseEntity<>(
        companyParameterService.getAboutCompanyFields(), HttpStatus.OK);
  }

  @GetMapping(value = "/fields/{companyId}")
  public ResponseEntity<List<FieldConfigurationShortcutDto>> getOverviewFields(@PathVariable Long companyId) {
    return new ResponseEntity<>(
        companyParameterService.getAboutDealCompanyFields(companyId), HttpStatus.OK);
  }

}
