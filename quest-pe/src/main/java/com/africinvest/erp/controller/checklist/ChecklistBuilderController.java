package com.africinvest.erp.controller.checklist;

import com.africinvest.erp.dto.checklist.ChecklistDataDto;
import com.africinvest.erp.dto.checklist.ChecklistInstanceDto;
import com.africinvest.erp.dto.checklist.CustomChecklistDto;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.service.checklist.IChecklistBuilderService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/erp/checklist-builder/checklists")
@RequiredArgsConstructor
public class ChecklistBuilderController {

  private final IChecklistBuilderService checklistBuilderService;


  @GetMapping()
  public ResponseEntity<ResultListWrapper<CustomChecklistDto>> getCustomChecklists(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(value = "search", required = false, defaultValue = "") String searchQuery) {
    return new ResponseEntity<>(
        this.checklistBuilderService.getCustomChecklists(page, itemPerPage, searchQuery), HttpStatus.ACCEPTED);

  }

  @PostMapping()
  public ResponseEntity<CustomChecklistDto> saveCustomChecklist(
      @RequestBody CustomChecklistDto customChecklist) {
    return new ResponseEntity<>(
        this.checklistBuilderService.saveCustomChecklist(customChecklist),
        HttpStatus.ACCEPTED);
  }


  @GetMapping(value = "/schemas/{schemaId}/submissions")
  public ResponseEntity<List<ChecklistDataDto>> getSchemaSubmissionsByWorkflowInstance(
      @PathVariable Long schemaId,
      @RequestParam(name = "workflowId", required = false) Long workflowId) {
    return new ResponseEntity<>(
        this.checklistBuilderService.getSchemaSubmissionsByWorkflowInstance(schemaId, workflowId),
        HttpStatus.ACCEPTED);
  }


  @DeleteMapping(value = "/{id}")
  public ResponseEntity<CustomChecklistDto> deleteCustomChecklist(@PathVariable Long id) {
    return new ResponseEntity<>(
        this.checklistBuilderService.deleteCustomChecklist(id),
        HttpStatus.ACCEPTED);
  }

  @GetMapping(value = "/custom-checklists/{id}/instance")
  public ResponseEntity<ChecklistInstanceDto> getChecklistInstanceByChecklistMetaDataId(
      @PathVariable Long id) {
    return new ResponseEntity<>(
        this.checklistBuilderService.getChecklistInstanceByChecklistMetaDataId(id),
        HttpStatus.ACCEPTED);
  }

  @GetMapping(value = "/custom-checklists/{id}/instance/clone")
  public ResponseEntity<ChecklistInstanceDto> cloneChecklistInstanceByChecklistMetaDataId(
      @PathVariable Long id) {
    return new ResponseEntity<>(
        this.checklistBuilderService.cloneChecklistInstanceByChecklistMetaDataId(id),
        HttpStatus.ACCEPTED);
  }

  @PostMapping(value = "/validate")
  public ResponseEntity<Boolean> checkFilledChecklist(
      @RequestBody ChecklistDataDto checklistDataDto) {
    return new ResponseEntity<>(
        this.checklistBuilderService.checkFilledChecklist(
            checklistDataDto.getChecklistInstanceDto().getDefinition(),
            checklistDataDto.getSubmission()),
        HttpStatus.OK);
  }
}
