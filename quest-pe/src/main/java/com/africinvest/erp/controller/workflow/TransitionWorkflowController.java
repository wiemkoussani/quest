package com.africinvest.erp.controller.workflow;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.workflow.*;
import com.africinvest.erp.enumerations.WorkflowModificationEnum;
import com.africinvest.erp.exception.WorkflowDefinitionNotFoundException;
import com.africinvest.erp.service.Workflow.ITransitionWorkflowService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/workflows")
public class TransitionWorkflowController {

  private final ITransitionWorkflowService transitionWorkflowService;

  @PostMapping(value = "/custom-workflow/{customWorkflowId}/transitions")
  public ResponseEntity<TransitionSnapshotDto> saveTransitionSnapshot(
      @PathVariable Long customWorkflowId,
      @RequestBody List<TransitionItemDto> transitionItemListDto) {
    ResponseEntity<TransitionSnapshotDto> transitionSnapshotDto = null;
    if (transitionItemListDto != null) {
      transitionSnapshotDto = new ResponseEntity<>(
          this.transitionWorkflowService.saveTransitionSnapshot(customWorkflowId,
              transitionItemListDto,
              WorkflowModificationEnum.EDIT_TRANSITIONS),
          HttpStatus.ACCEPTED);
    }
    return transitionSnapshotDto;
  }

  @PostMapping(value = "/definition/{workflowDefinitionId}/transitions")
  public ResponseEntity<TransitionSnapshotDto> addToTransitionSnapshot(
      @PathVariable Long workflowDefinitionId,
      @RequestBody List<TransitionItemDto> transitionItemListDto) {
    ResponseEntity<TransitionSnapshotDto> transitionSnapshotDto = null;
    if (transitionItemListDto != null) {
      transitionSnapshotDto = new ResponseEntity<>(
          this.transitionWorkflowService.addTransitionItems(workflowDefinitionId,
              transitionItemListDto),
          HttpStatus.ACCEPTED);
    }
    return transitionSnapshotDto;
  }

  @PostMapping(value = "/definition/{workflowDefinitionId}/validators")
  public ResponseEntity<TransitionSnapshotDto> updateValidators(
      @PathVariable Long workflowDefinitionId,
      @RequestBody List<TransitionValidatorsDto> transitionValidatorsDtoList) {
    ResponseEntity<TransitionSnapshotDto> transitionSnapshotDto = null;
    if (transitionValidatorsDtoList != null) {
      transitionSnapshotDto = new ResponseEntity<>(
          this.transitionWorkflowService.updateTransitionValidators(
              workflowDefinitionId, transitionValidatorsDtoList), HttpStatus.ACCEPTED);
    }
    return transitionSnapshotDto;
  }

  @PostMapping(value = "/definition/{workflowDefinitionId}/planned-process")
  public ResponseEntity<TransitionSnapshotDto> updatePlannedProcess(
      @PathVariable Long workflowDefinitionId,
      @RequestBody List<TransitionPlannedProcessDto> transitionPlannedProcessList) {
    ResponseEntity<TransitionSnapshotDto> transitionSnapshotDto = null;
    if (transitionPlannedProcessList != null) {
      transitionSnapshotDto = new ResponseEntity<>(this.transitionWorkflowService
          .updatePlannedProcess(workflowDefinitionId, transitionPlannedProcessList),
          HttpStatus.ACCEPTED);
    }
    return transitionSnapshotDto;
  }

  @PostMapping(value = "/custom-workflow/{customWorkflowId}/validators")
  public ResponseEntity<TransitionSnapshotDto> saveTransitionSnapshotValidators(
      @PathVariable Long customWorkflowId,
      @RequestBody List<TransitionItemDto> transitionItemListDto) {
    ResponseEntity<TransitionSnapshotDto> transitionSnapshotDto = null;
    if (transitionItemListDto != null) {
      transitionSnapshotDto = new ResponseEntity<>(
          this.transitionWorkflowService.saveTransitionSnapshot(customWorkflowId,
              transitionItemListDto,
              WorkflowModificationEnum.EDIT_VALIDATORS),
          HttpStatus.ACCEPTED);
    }
    return transitionSnapshotDto;
  }

  @PostMapping(value = "/custom-workflow/{customWorkflowId}/process")
  public ResponseEntity<TransitionSnapshotDto> saveTransitionSnapshotProcess(
      @PathVariable Long customWorkflowId,
      @RequestBody List<TransitionItemDto> transitionItemListDto) {
    ResponseEntity<TransitionSnapshotDto> transitionSnapshotDto = null;
    if (transitionItemListDto != null) {
      transitionSnapshotDto = new ResponseEntity<>(
          this.transitionWorkflowService.saveTransitionSnapshot(customWorkflowId,
              transitionItemListDto,
              WorkflowModificationEnum.EDIT_PROCESS),
          HttpStatus.ACCEPTED);
    }
    return transitionSnapshotDto;
  }

  @PostMapping(value = "/custom-workflow/{customWorkflowId}/mandatory-fields")
  public ResponseEntity<TransitionSnapshotDto> saveTransitionSnapshotMandatoryFields(
      @PathVariable Long customWorkflowId,
      @RequestBody List<TransitionItemDto> transitionItemListDto) {
    ResponseEntity<TransitionSnapshotDto> transitionSnapshotDto = null;
    if (transitionItemListDto != null) {
      transitionSnapshotDto = new ResponseEntity<>(
          this.transitionWorkflowService.saveTransitionSnapshot(customWorkflowId,
              transitionItemListDto,
              WorkflowModificationEnum.EDIT_MANDATORY_FIELDS),
          HttpStatus.ACCEPTED);
    }
    return transitionSnapshotDto;
  }

  @PostMapping(value = "/definition/{workflowDefinitionId}/mandatory-fields")
  public ResponseEntity<TransitionSnapshotDto> updateMandatoryFields(
      @PathVariable Long workflowDefinitionId,
      @RequestBody List<TransitionMandatoryFieldsDto> transitionMandatoryFieldsDtoList) {
    ResponseEntity<TransitionSnapshotDto> transitionSnapshotDto = null;
    if (transitionMandatoryFieldsDtoList != null) {
      transitionSnapshotDto = new ResponseEntity<>(
          this.transitionWorkflowService.updateMandatoryFields(
              workflowDefinitionId, transitionMandatoryFieldsDtoList), HttpStatus.ACCEPTED);
    }
    return transitionSnapshotDto;
  }

  @GetMapping(value = "/custom-workflows/{customWorkflowId}/transitions/last-transitions-snapshot")
  public ResponseEntity<TransitionSnapshotDto> getLastTransitionSnapshotByCustomWorkflow(
      @PathVariable Long customWorkflowId) {
    try {
      TransitionSnapshotDto transitionSnapshotDto = this.transitionWorkflowService
          .getLastTransitionSnapshotByCustomWorkflow(customWorkflowId);
      return new ResponseEntity<>(transitionSnapshotDto, HttpStatus.ACCEPTED);
    } catch (NullPointerException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @GetMapping(value = "/definition/{workflowDefinitionId}/transitions")
  public ResponseEntity<TransitionSnapshotDto> getTransitionSnapshotByWorkflowDefinition(
      @PathVariable Long workflowDefinitionId) {
    try {
      TransitionSnapshotDto transitionSnapshotDto = this.transitionWorkflowService
          .getTransitionSnapshotByWorkflowDefinition(workflowDefinitionId, null);
      return new ResponseEntity<>(transitionSnapshotDto, HttpStatus.ACCEPTED);
    } catch (NullPointerException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @GetMapping(value = "/definition/{workflowDefinitionId}/transitions/revision/{revisionId}")
  public ResponseEntity<TransitionSnapshotDto> getTransitionSnapshotByWorkflowDefinitionAtSpecificRevision(
      @PathVariable Long workflowDefinitionId, @PathVariable Integer revisionId) {
    try {
      TransitionSnapshotDto transitionSnapshotDto = this.transitionWorkflowService
          .getTransitionSnapshotByWorkflowDefinition(workflowDefinitionId, revisionId);
      return new ResponseEntity<>(transitionSnapshotDto, HttpStatus.ACCEPTED);
    } catch (NullPointerException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @GetMapping(value = "/custom-workflows/{customWorkflowId}/workflow-history/page")
  public ResponseEntity<ResultListWrapper<HistoryConfigItemDto>> getWorkflowDefinitionList(
      @PathVariable Long customWorkflowId,
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage) {
    return new ResponseEntity<>(
        this.transitionWorkflowService.getHistoryConfigItemList(customWorkflowId, page,
            itemPerPage),
        HttpStatus.ACCEPTED);
  }

  @GetMapping(value = "/definitions/{definitionId}")
  public ResponseEntity<WorkflowDefinitionDto> getWorkflowDefinition(
      @PathVariable Long definitionId) {
    try {
      WorkflowDefinitionDto lastWorkflowDefinitionDto = this.transitionWorkflowService
          .getWorkflowDefinitionById(definitionId);
      return new ResponseEntity<>(lastWorkflowDefinitionDto, HttpStatus.ACCEPTED);
    } catch (WorkflowDefinitionNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @GetMapping(value = "/definitions/last")
  public ResponseEntity<WorkflowDefinitionDto> getLastWorkflowDefinition() {
    try {
      WorkflowDefinitionDto lastWorkflowDefinitionDto = this.transitionWorkflowService
          .getLastWorkflowDefinition();
      return new ResponseEntity<>(lastWorkflowDefinitionDto, HttpStatus.ACCEPTED);
    } catch (WorkflowDefinitionNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }
}
