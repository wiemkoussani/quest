package com.africinvest.erp.controller.workflow;

import com.africinvest.erp.dto.workflow.WorkflowRuleDto;
import com.africinvest.erp.service.Workflow.IWorkflowRuleService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("erp/workflows/rules")
public class WorkflowRulesController {

  private final IWorkflowRuleService workflowRuleService;


  @PostMapping()
  public ResponseEntity<WorkflowRuleDto> saveWorkflowRule(@RequestBody WorkflowRuleDto reqBody) {
    return new ResponseEntity<>(this.workflowRuleService.saveWorkflowRule(reqBody),
        HttpStatus.CREATED);
  }

  @GetMapping()
  public ResponseEntity<List<WorkflowRuleDto>> getAllWorkflowRules() {
    return new ResponseEntity<>(this.workflowRuleService.getAllWorkflowRules(),
        HttpStatus.OK);
  }

  @DeleteMapping(value = "/{id}")
  public ResponseEntity<Void> deleteWorkflowRule(@PathVariable Long id) {
    this.workflowRuleService.deleteWorkflowRule(id);
    return new ResponseEntity<>(HttpStatus.OK);
  }

  @PutMapping(value = "/{id}")
  public ResponseEntity<WorkflowRuleDto> editWorkflowRule(@PathVariable Long id,
      @RequestBody WorkflowRuleDto workflowRuleReq) {
    return new ResponseEntity<>(
        this.workflowRuleService.editWorkflowRule(id, workflowRuleReq),
        HttpStatus.OK);
  }

  @PostMapping(value = "/{id}/rank")
  public ResponseEntity<List<WorkflowRuleDto>> updateRank(@PathVariable Long id,
      @RequestParam(name = "action") int action) {
    this.workflowRuleService.changeWorkflowRuleRank(id, action);
    return new ResponseEntity<>(this.workflowRuleService.getAllWorkflowRules(),
        HttpStatus.OK);
  }

}
