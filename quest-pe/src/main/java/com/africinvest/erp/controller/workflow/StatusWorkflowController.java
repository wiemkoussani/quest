package com.africinvest.erp.controller.workflow;

import com.africinvest.erp.dto.workflow.StatusDefintionDto;
import com.africinvest.erp.dto.workflow.StatusDto;
import com.africinvest.erp.exception.DeletedStatusHasActiveRequestException;
import com.africinvest.erp.exception.DeplicateStatusLabelException;
import com.africinvest.erp.exception.FoundDealAtDeletedStatusException;
import com.africinvest.erp.service.Workflow.IStatusWorkflowService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/workflows")
public class StatusWorkflowController {

  private final IStatusWorkflowService statusWorkflowService;


  @PostMapping(value = "/custom-workflow/{customWorkflowId}/status")
  public ResponseEntity<StatusDefintionDto> saveStatusList(@PathVariable Long customWorkflowId,
                                                           @RequestBody StatusDefintionDto statusDefintionDto) {
    ResponseEntity<StatusDefintionDto> statusListRes = null;
    try {
      statusListRes = new ResponseEntity<>(
          this.statusWorkflowService.saveStatus(customWorkflowId, statusDefintionDto),
          HttpStatus.ACCEPTED);
    } catch (DeplicateStatusLabelException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_ACCEPTABLE);
    }
    return statusListRes;
  }

  @GetMapping(value = "/custom-workflows/{customWorkflowId}/status/last")
  public ResponseEntity<StatusDefintionDto> getStatusListByCustomWorkflow(
      @PathVariable Long customWorkflowId) {
    return new ResponseEntity<>(
        this.statusWorkflowService.getLastStatusByCustomWorkflow(customWorkflowId),
        HttpStatus.ACCEPTED);
  }

  @GetMapping(value = "/definitions/{workflowDefinitionId}/status")
  public ResponseEntity<StatusDefintionDto> getStatusListByWorkflowDefinition(
      @PathVariable Long workflowDefinitionId) {
    return new ResponseEntity<>(
        this.statusWorkflowService.getLastStatusByWorkflowDefinition(workflowDefinitionId),
        HttpStatus.ACCEPTED);
  }

  @PutMapping(value = "/definitions/{workflowDefinitionId}/status")
  public ResponseEntity<?> updateStatusList(@PathVariable Long workflowDefinitionId,
                                            @RequestBody StatusDefintionDto statusDefintionDto,
                                            @RequestParam(name = "permitDeleteActiveRequest") boolean permitDeleteActiveRequest) {
    ResponseEntity<StatusDefintionDto> statusListRes = null;
    try {
      statusListRes = new ResponseEntity<>(
          this.statusWorkflowService.updateStatus(
              workflowDefinitionId, statusDefintionDto, permitDeleteActiveRequest),
          HttpStatus.ACCEPTED);
    } catch (DeplicateStatusLabelException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_ACCEPTABLE);
    } catch (FoundDealAtDeletedStatusException ex) {
      return new ResponseEntity<>("Deleted status is current status for some deal",
          HttpStatus.NOT_ACCEPTABLE);
    } catch (DeletedStatusHasActiveRequestException ex) {
      return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    }

    return statusListRes;
  }

  @PutMapping(value = "/definitions/{workflowDefinitionId}/status/split")
  public ResponseEntity<?> updateStatusList(@PathVariable Long workflowDefinitionId,
                                            @RequestBody StatusDto splitStatus) {
    return new ResponseEntity<>(
        this.statusWorkflowService.updateSplitStatus(workflowDefinitionId, splitStatus),
        HttpStatus.OK);
  }
}
