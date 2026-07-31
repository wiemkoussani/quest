package com.africinvest.erp.controller.parameters;

import com.africinvest.erp.dto.MandatoryFieldParametersDto;
import com.africinvest.erp.dto.workflow.OverviewConfigurationParametersDto;
import com.africinvest.erp.exception.WorkflowDefinitionNotFoundException;
import com.africinvest.erp.service.Parameter.IOverviewFieldsParameterService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/parameters/overview-fields")
public class OverviewFieldsParameterController {

  private final IOverviewFieldsParameterService overviewFieldsParameterService;


  @GetMapping(value = "/{id}")
  public ResponseEntity<MandatoryFieldParametersDto> getOverviewFieldsByDestinationStatus(
      @PathVariable Long id) {
    return new ResponseEntity<>(overviewFieldsParameterService.getAllOverviewFieldsByVisibility(id),
        HttpStatus.OK);
  }

  @GetMapping(value = "/process")
  public ResponseEntity<MandatoryFieldParametersDto> getAllProcessOverviewFields(@RequestParam String lang) {
    return new ResponseEntity<>(overviewFieldsParameterService.getAllProcessOverviewFields(lang), HttpStatus.OK);
  }

  @GetMapping()
  public ResponseEntity<MandatoryFieldParametersDto> getAllOverviewFieldsParameters() {
    return new ResponseEntity<>(overviewFieldsParameterService.getAllOverviewFieldsParameters(), HttpStatus.OK);
  }


  @GetMapping(value = "/configuration")
  public ResponseEntity<OverviewConfigurationParametersDto> getOverviewFieldsConfigurationParametersByCustomWorkflowId(
      @RequestParam(required = false) Long customWorkflowId)
      throws WorkflowDefinitionNotFoundException {
    ResponseEntity<OverviewConfigurationParametersDto> responseEntity;
    if (customWorkflowId != null) {
      responseEntity = new ResponseEntity<>(
          overviewFieldsParameterService.getOverviewConfigurationParametersByCustomWorkflowId(customWorkflowId),
          HttpStatus.OK);
    } else {
      responseEntity = new ResponseEntity<>(
          overviewFieldsParameterService.getOverviewConfigurationParameters(), HttpStatus.OK);
    }
    return responseEntity;
  }
}
