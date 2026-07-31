package com.africinvest.erp.controller.overviewFields;


import com.africinvest.erp.dto.configuration.FieldsConfigurationDto;
import com.africinvest.erp.dto.parameter.EnvironmentOverviewFieldsDto;
import com.africinvest.erp.dto.workflow.EnvironmentOverviewConfigurationDto;
import com.africinvest.erp.dto.workflow.OverviewConfigurationDto;
import com.africinvest.erp.dto.workflow.OverviewFieldsDto;
import com.africinvest.erp.enumerations.FieldsConfigurationEnum;
import com.africinvest.erp.exception.WorkflowDefinitionNotFoundException;
import com.africinvest.erp.service.overviewFields.IOverviewFieldsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/overview-fields/configurations")
public class OverviewFieldsController {

  private final IOverviewFieldsService overviewFieldsService;


  @GetMapping(value = "/{workflowDefinitionId}")
  public ResponseEntity<OverviewConfigurationDto> getOverviewFieldsConfigurationsByWorkflowDefinition(
      @PathVariable Long workflowDefinitionId, @RequestParam() String lang) throws WorkflowDefinitionNotFoundException {
    return new ResponseEntity<>(
        overviewFieldsService.getOverviewConfigurationByWorkflow(workflowDefinitionId, null, lang),
        HttpStatus.OK);
  }

  @GetMapping(value = "/{workflowDefinitionId}/revision/{revisionId}")
  public ResponseEntity<OverviewConfigurationDto> getOverviewFieldsConfigurationsByWorkflowDefinitionAtSpecificRevision(
      @PathVariable Long workflowDefinitionId, @PathVariable Integer revisionId, @RequestParam() String lang)
      throws WorkflowDefinitionNotFoundException {
    return new ResponseEntity<>(
        overviewFieldsService.getOverviewConfigurationByWorkflow(workflowDefinitionId, revisionId, lang),
        HttpStatus.OK);
  }


  @PostMapping()
  public ResponseEntity<OverviewConfigurationDto> saveOverviewConfiguration(
      @RequestBody List<OverviewFieldsDto> config) {
    return new ResponseEntity<>(
        overviewFieldsService.saveOverviewConfigurationDto(config),
        HttpStatus.OK);
  }

  @GetMapping(value = "/fields/{key}")
  public ResponseEntity<FieldsConfigurationDto> getFieldsConfiguration(
      @PathVariable FieldsConfigurationEnum key) {
    return new ResponseEntity<>(
        overviewFieldsService.getFieldsConfigurationByKey(key), HttpStatus.OK);
  }

  @GetMapping(value = "/environment-about-company-fields-configuration")
  public ResponseEntity<EnvironmentOverviewConfigurationDto> getEnvironmentOverviewFieldsConfigurations(@RequestParam() String lang) {
    return new ResponseEntity<>(
        overviewFieldsService.getEnvironmentOverviewFieldsConfigurations(lang),
        HttpStatus.OK);
  }

  @PostMapping("about-company")
  public ResponseEntity<EnvironmentOverviewConfigurationDto> saveAboutCompanyConfiguration(
      @RequestBody List<EnvironmentOverviewFieldsDto> config) {
    return new ResponseEntity<>(
        overviewFieldsService.saveAboutCompanyConfigurationDto(config),
        HttpStatus.OK);
  }
}
