package com.africinvest.erp.controller.deal;

import com.africinvest.erp.dto.deal.DealFilterAndSelectedWorkflowDefinitionDto;
import com.africinvest.erp.dto.deal.DealKanban;
import com.africinvest.erp.dto.deal.DealSnapshotDto;
import com.africinvest.erp.exception.WorkflowDefinitionNotFoundException;
import com.africinvest.erp.service.Deal.IDealWorkflowKanbanService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/deal-workflows/kanban")
public class DealWorkflowKanbanController {

  private final IDealWorkflowKanbanService dealWorkflowKanbanService;


  @GetMapping()
  public ResponseEntity<DealKanban> getDealKanban(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "10") int itemPerPage,
      @RequestParam(name = "relatedWorkflowVersion", required = false, defaultValue = "false") boolean relatedWorkflowVersion) {
    try {
      return new ResponseEntity<>(
          dealWorkflowKanbanService.getInitDealKanban(page, itemPerPage, relatedWorkflowVersion),
          HttpStatus.OK);
    } catch (WorkflowDefinitionNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

  }

  @GetMapping(value = "/{customWorkflowId}")
  public ResponseEntity<DealKanban> getDealKanbanByCustomWorkflow(
      @PathVariable Long customWorkflowId,
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "10") int itemPerPage,
      @RequestParam(name = "workflowDefinitionId", required = false) Long workflowDefinitionId) {
    try {
      return new ResponseEntity<>(
          dealWorkflowKanbanService.getDealKanban(page, itemPerPage, workflowDefinitionId, customWorkflowId, true,
              true),
          HttpStatus.OK);
    } catch (WorkflowDefinitionNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

  }

  @PostMapping(value = "/section/{workflowDefinitionId}")
  public ResponseEntity<List<DealSnapshotDto>> getDealKanbanSection(
      @PathVariable Long workflowDefinitionId,
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "10") int itemPerPage,
      @RequestParam(name = "status", required = true) String status) {
    return new ResponseEntity<>(
        dealWorkflowKanbanService.getDealKanbanSection(page, itemPerPage, status, workflowDefinitionId),
        HttpStatus.OK);
  }

  @PostMapping(value = "/filter/{customWorkflowId}")
  public ResponseEntity<DealKanban> getFiltredDealKanban(
      @PathVariable Long customWorkflowId,
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemsPerPage", required = false, defaultValue = "10") int itemsPerPage,
      @RequestBody DealFilterAndSelectedWorkflowDefinitionDto filter) {
    return new ResponseEntity<>(
        dealWorkflowKanbanService.getFiltredDealKanban(filter, page, itemsPerPage), HttpStatus.OK);
  }

  @PostMapping(value = "/section/filter/{customWorkflowId}")
  public ResponseEntity<List<DealSnapshotDto>> getFiltredDealKanbanSection(
      @PathVariable Long customWorkflowId,
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "10") int itemPerPage,
      @RequestParam(name = "status", required = true) String status,
      @RequestBody DealFilterAndSelectedWorkflowDefinitionDto filter) {
    return new ResponseEntity<>(
        dealWorkflowKanbanService.getFiltredDealKanbanSection(customWorkflowId,filter, page, itemPerPage, status), HttpStatus.OK);
  }

  @GetMapping(value = "/definition/{customWorkflowId}/{workflowDefinitionId}")
  public ResponseEntity<DealKanban> getDealKanblan(@PathVariable Long customWorkflowId,
      @PathVariable Long workflowDefinitionId,
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "10") int itemPerPage,
      @RequestParam(name = "isCombineMode", required = false, defaultValue = "true") boolean isCombineMode,
      @RequestParam(name = "isSynonymMode", required = false, defaultValue = "true") boolean isSynonymMode) {
    try {
      return new ResponseEntity<>(dealWorkflowKanbanService.getDealKanban(page, itemPerPage, workflowDefinitionId,
          customWorkflowId, isCombineMode, isSynonymMode), HttpStatus.OK);
    } catch (WorkflowDefinitionNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

  }

}
