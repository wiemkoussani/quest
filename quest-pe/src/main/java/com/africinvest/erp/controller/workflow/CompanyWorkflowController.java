package com.africinvest.erp.controller.workflow;

import com.africinvest.erp.dto.company.CompanyStatusDefinitionDto;
import com.africinvest.erp.service.Workflow.ICompanyWorkflowService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/workflows")
public class CompanyWorkflowController {

  private final ICompanyWorkflowService companyWorkflowService;


  @PostMapping(value = "/definitions/company-configurations")
  public ResponseEntity<CompanyStatusDefinitionDto> updateCompanyStatusConfiguration(
      @RequestBody CompanyStatusDefinitionDto companyStatusDefinitionDto) {
    ResponseEntity<CompanyStatusDefinitionDto> companyStatusDefinitionRes;
    try {
      companyStatusDefinitionRes = new ResponseEntity<>(
          this.companyWorkflowService
              .updateCompanyStatusConfiguration(companyStatusDefinitionDto),
          HttpStatus.ACCEPTED);
    } catch (NullPointerException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
    return companyStatusDefinitionRes;
  }


  @GetMapping(value = "/custom-workflows/company-status-configuration/last")
  public ResponseEntity<CompanyStatusDefinitionDto> getLastCompanyStatusDefinition() {
    ResponseEntity<CompanyStatusDefinitionDto> companyStatusDefinitionDto;
    try {
      companyStatusDefinitionDto = new ResponseEntity<>(
          this.companyWorkflowService.getLastCompanyStatusDefinition(),
          HttpStatus.ACCEPTED);
    } catch (NullPointerException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
    return companyStatusDefinitionDto;
  }
}
