package com.africinvest.erp.controller.checklist;

import com.africinvest.erp.dto.checklist.BriefChecklistInstanceDto;
import com.africinvest.erp.dto.checklist.ChecklistInstanceDto;
import com.africinvest.erp.service.checklist.IChecklistInstanceService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/checklist-instances")
public class ChecklistInstanceController {

  private final IChecklistInstanceService checklistInstanceService;

  @PostMapping
  public ResponseEntity<ChecklistInstanceDto> saveChecklistInstance(
      @RequestBody ChecklistInstanceDto checklistInstanceDto) {
    ResponseEntity<ChecklistInstanceDto> checklistInstanceResponseEntity = null;
    if (checklistInstanceDto != null) {
      checklistInstanceResponseEntity = new ResponseEntity<>(
          checklistInstanceService.saveChecklistInstance(
              checklistInstanceDto),
          HttpStatus.ACCEPTED);
    }
    return checklistInstanceResponseEntity;
  }

  @GetMapping(value = "/schemas/{id}/last")
  public ResponseEntity<ChecklistInstanceDto> getChecklistInstance(@PathVariable Long id) {

    return new ResponseEntity<>(
        this.checklistInstanceService.getChecklistInstance(id),
        HttpStatus.ACCEPTED);
  }

  @GetMapping(value = "/workflow-instances/{id}")
  public ResponseEntity<List<BriefChecklistInstanceDto>> getChecklistInstanceListByWorkflowInstance(
      @PathVariable Long id) {
    try {
      List<BriefChecklistInstanceDto> briefChecklistInstanceDtoList = this.checklistInstanceService
          .getBriefChecklistInstanceListByWorkflowInstance(id);
      return new ResponseEntity<>(briefChecklistInstanceDtoList,
          HttpStatus.ACCEPTED);
    } catch (NullPointerException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

  }
}
