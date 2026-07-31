package com.africinvest.erp.controller.checklist;

import com.africinvest.erp.dto.checklist.BriefChecklistDataDto;
import com.africinvest.erp.dto.checklist.ChecklistDataDto;
import com.africinvest.erp.service.checklist.IChecklistDataService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/checklist-data")
public class ChecklistDataController {

  private final IChecklistDataService checklistDataService;


  @PostMapping()
  public ResponseEntity<ChecklistDataDto> saveChecklistData(
      @RequestBody ChecklistDataDto checklistDataDto) {
    return new ResponseEntity<>(
        this.checklistDataService.saveChecklistData(checklistDataDto),
        HttpStatus.ACCEPTED);
  }

  @GetMapping(value = "/workflow-instances/{workflowInstanceId}/checklist-instances/{checklistInstanceId}")
  public ResponseEntity<ChecklistDataDto> getChecklistDataByWorkflowInstanceAndChecklistInstance(
      @PathVariable Long workflowInstanceId, @PathVariable Long checklistInstanceId) {
    try {
      ChecklistDataDto checklistDataDto = this.checklistDataService.getChecklistDataByWorkflowInstanceAndChecklistInstance(
          workflowInstanceId, checklistInstanceId);
      return new ResponseEntity<>(checklistDataDto, HttpStatus.ACCEPTED);
    } catch (NullPointerException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @GetMapping(value = "/workflow-instances/{id}")
  public ResponseEntity<List<BriefChecklistDataDto>> getBriefChecklistDataListByWorkflowInstance(
      @PathVariable Long id) {
    try {
      List<BriefChecklistDataDto> briefChecklistDataDtoList = this.checklistDataService
          .getBriefChecklistDataListByWorkflowInstance(id);
      return new ResponseEntity<>(briefChecklistDataDtoList,
          HttpStatus.ACCEPTED);
    } catch (NullPointerException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }


}
