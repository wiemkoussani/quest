package com.africinvest.erp.controller.workflow;

import com.africinvest.erp.domain.workflow.CustomWorkflow;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.workflow.*;
import com.africinvest.erp.exception.CustomWorkflowNotFoundException;
import com.africinvest.erp.exception.DeplicateStatusLabelException;
import com.africinvest.erp.repository.commons.EntityJointsValidation;
import com.africinvest.erp.service.Workflow.IWorkflowService;
import com.africinvest.utils.EntityJointsValidationResult;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("erp/workflows")
public class WorkflowController {

  private final IWorkflowService workflowService;

  private final EntityJointsValidation entityJointsValidation;


  @PostMapping(value = "/custom-workflows")
  public ResponseEntity<CustomWorkflowDto> saveCustomWorkflow(
      @RequestBody CustomWorkflowDto customWorkflowDto)
      throws DeplicateStatusLabelException {
    ResponseEntity<CustomWorkflowDto> response = null;
    if (customWorkflowDto != null) {
      response = new ResponseEntity<>(
          this.workflowService.saveCustomWorkflow(customWorkflowDto),
          HttpStatus.CREATED);
    }
    return response;
  }

  @GetMapping(value = "/custom-workflows/{customWorkflowId}/definitions/last-definition")
  public ResponseEntity<WorkflowDefinitionDto> getLastDefinitionByCustomWorkflow(
      @PathVariable Long customWorkflowId) {
    return new ResponseEntity<>(
        this.workflowService.getLastDefinitionByCustomWorkflow(customWorkflowId), HttpStatus.OK);
  }

  @GetMapping(value = "/custom-workflows/page")
  public ResponseEntity<ResultListWrapper<CustomWorkflowDto>> getCustomWorkflowList(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage) {
    return new ResponseEntity<>(
        this.workflowService.getCustomWorkflowPage(page, itemPerPage), HttpStatus.OK);
  }

  @PutMapping(value = "/definition/{workflowDefinitionId}")
  public ResponseEntity<Void> updateWorkflowDefinitionVersionName(
      @PathVariable Long workflowDefinitionId,
      @RequestBody String version) {
    this.workflowService.updateWorkflowDefinitionVersionName(workflowDefinitionId, version);
    return new ResponseEntity<>(HttpStatus.ACCEPTED);
  }

  @GetMapping(value = "/custom-workflows/{customWorkflowId}/definitions/last")
  public ResponseEntity<WorkflowVersionDto> getLastWorkflowDefinitionIdByCustomWorkflow(
      @PathVariable Long customWorkflowId) {
    return new ResponseEntity<>(
        this.workflowService.getLastWorkflowDefinitionIdByCustomWorkflow(customWorkflowId),
        HttpStatus.OK);
  }

  @GetMapping(value = "/custom-workflows/last")
  public ResponseEntity<?> getLastCustomWorkflow() {
    try {
      return new ResponseEntity<>(this.workflowService.getLastUsedCustomWorkflow(), HttpStatus.OK);
    } catch (CustomWorkflowNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @PostMapping(value = "/custom-workflows/{customWorkflowId}/follow-on-configuration")
  public ResponseEntity<FollowOnConfiguration> saveFollowOnConfiguration(
      @PathVariable Long customWorkflowId,
      @RequestBody FollowOnConfiguration followOnConfiguration) {
    return new ResponseEntity<>(
        this.workflowService.saveFollowOnConfiguration(customWorkflowId, followOnConfiguration),
        HttpStatus.ACCEPTED);
  }

  @GetMapping(value = "/custom-workflows/{customWorkflowId}/follow-on-configuration")
  public ResponseEntity<FollowOnConfiguration> getFollowOnConfiguration(
      @PathVariable Long customWorkflowId) {
    return new ResponseEntity<>(
        this.workflowService.getFollowOnConfiguration(customWorkflowId), HttpStatus.ACCEPTED);
  }

  @GetMapping(value = "/custom-workflows/{customWorkflowId}/follow-on-parameters")
  public ResponseEntity<FollowOnWorkflowParameters> getFollowOnConfigurationParameters(
      @PathVariable Long customWorkflowId) {
    return new ResponseEntity<>(
        this.workflowService.getFollowOnConfigurationParameters(customWorkflowId),
        HttpStatus.ACCEPTED);

  }

  @GetMapping(value = "/custom-workflows/companies/{companyId}")
  public ResponseEntity<CustomWorkflowDto> getCustomWorkflowByCompanyProfile(
      @PathVariable Long companyId) {
    CustomWorkflowDto customWorkflowDto = this.workflowService.getCustomWorkflowByCompanyProfile(
        companyId);
    return new ResponseEntity<>(customWorkflowDto, HttpStatus.ACCEPTED);
  }

  @GetMapping(value = "/custom-workflows")
  public ResponseEntity<List<CustomWorkflowDto>> getAllCustomWorkflow() {
    return new ResponseEntity<>(this.workflowService.getAllCustomWorkflow(), HttpStatus.ACCEPTED);
  }

  @GetMapping(value = "/check/missed-follow-on-config-for-used-workflow-definition")
  public void checkMissedFollowOnConfigForUsedWorkflowDefinition() {
    this.workflowService.checkMissedFollowOnConfigForUsedWorkflowDefinition();
  }

  @GetMapping(value = "/custom-workflows/name-existence")
  public boolean checkWorkflowNameExistence(
      @RequestParam(name = "name") String name
  ) {
    return this.workflowService.checkWorkflowNameExistence(name);
  }

  @DeleteMapping(value = "/custom-workflows/{customWorkflowId}")
  public ResponseEntity<Void> deleteWorkflowById(
      @PathVariable Long customWorkflowId) {
    this.workflowService.deleteWorkflowById(customWorkflowId);
    return new ResponseEntity<>(HttpStatus.OK);

  }

  @GetMapping(value = "/check-entity-joints/{workflowId}")
  public ResponseEntity<EntityJointsValidationResult> customWorkflowIdDeleteValidity(
      @PathVariable Long workflowId) {
    return new ResponseEntity<>(entityJointsValidation.checkEntityJoints(CustomWorkflow.class, workflowId), HttpStatus.OK);

  }

}
