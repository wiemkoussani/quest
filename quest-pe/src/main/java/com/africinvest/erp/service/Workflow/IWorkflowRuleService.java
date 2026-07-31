package com.africinvest.erp.service.Workflow;

import com.africinvest.erp.dto.workflow.WorkflowRuleDto;

import java.util.List;

public interface IWorkflowRuleService {

  WorkflowRuleDto saveWorkflowRule(WorkflowRuleDto reqBody);

  List<WorkflowRuleDto> getAllWorkflowRules();

  void deleteWorkflowRule(Long id);

  WorkflowRuleDto editWorkflowRule(Long id, WorkflowRuleDto workflowRuleReq);

  void changeWorkflowRuleRank(Long id, int action);

}
