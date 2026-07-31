package com.africinvest.erp.service.impl.Workflow;

import com.africinvest.erp.converters.mappers.WorkflowDefinitionMapper;
import com.africinvest.erp.domain.workflow.CustomWorkflow;
import com.africinvest.erp.domain.workflow.WorkflowRule;
import com.africinvest.erp.dto.workflow.WorkflowRuleDto;
import com.africinvest.erp.repository.workflow.CustomWorkflowRepository;
import com.africinvest.erp.repository.workflow.WorkflowRuleRepository;
import com.africinvest.erp.service.Workflow.IWorkflowRuleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
@Service
public class WorkflowRuleServiceImpl implements IWorkflowRuleService {


  private final CustomWorkflowRepository customWorkflowRepository;

  private final WorkflowDefinitionMapper workflowDefinitionMapper;

  private final WorkflowRuleRepository workflowRuleRepository;

  @Override
  @Transactional
  public WorkflowRuleDto saveWorkflowRule(WorkflowRuleDto reqBody) {
    WorkflowRule workflowRule = workflowDefinitionMapper.workflowRuleDtoToWorkflowRule(reqBody);
    CustomWorkflow customWorkflow = customWorkflowRepository.findById(reqBody.getWorkflow().getId())
        .orElse(null);
    workflowRule.setWorkflow(customWorkflow);
    workflowRuleRepository.save(workflowRule);
    return workflowDefinitionMapper.workflowRuleToWorkflowRuleDto(workflowRule);
  }

  @Override
  public List<WorkflowRuleDto> getAllWorkflowRules() {
    List<WorkflowRule> rules = workflowRuleRepository.findAllByOrderByRank();
    List<WorkflowRuleDto> result = new ArrayList<>();
    if (rules != null) {
      for (WorkflowRule rule : rules) {
        result.add(workflowDefinitionMapper.workflowRuleToWorkflowRuleDto(rule));
      }
    }
    return result;
  }

  @Override
  @Transactional
  public void deleteWorkflowRule(Long id) {
    this.workflowRuleRepository.deleteById(id);
  }

  @Override
  @Transactional
  public WorkflowRuleDto editWorkflowRule(Long id, WorkflowRuleDto workflowRuleReq) {
    WorkflowRule workflowRule = workflowRuleRepository.findById(id).orElse(null);
    WorkflowRule req = workflowDefinitionMapper.workflowRuleDtoToWorkflowRule(workflowRuleReq);
    workflowRule.setName(req.getName());
    workflowRule.setWorkflow(
        customWorkflowRepository.findById(workflowRuleReq.getWorkflow().getId()).orElse(null));
    workflowRule.setRank(req.getRank());
    workflowRule.setCompanyProfiles(req.getCompanyProfiles());
    return workflowDefinitionMapper.workflowRuleToWorkflowRuleDto(workflowRule);
  }

  @Override
  @Transactional
  public void changeWorkflowRuleRank(Long id, int action) {
    if (action == 1) {
      /* move up */
      WorkflowRule ruleToMoveUp = workflowRuleRepository.findById(id).orElse(null);
      if (ruleToMoveUp.getRank() == 1) {
        return;
      }
      WorkflowRule ruleToMoveDown = workflowRuleRepository.findByRank(ruleToMoveUp.getRank() - 1);
      ruleToMoveUp.setRank(ruleToMoveUp.getRank() - 1);
      ruleToMoveDown.setRank(ruleToMoveDown.getRank() + 1);

    } else if (action == 0) {
      /* move down */
      WorkflowRule ruleToMoveDown = workflowRuleRepository.findById(id).orElse(null);
      if (ruleToMoveDown.getRank().equals(workflowRuleRepository.countAllRules())) {
        return;
      }
      WorkflowRule ruleToMoveUp = workflowRuleRepository.findByRank(ruleToMoveDown.getRank() + 1);
      ruleToMoveUp.setRank(ruleToMoveUp.getRank() - 1);
      ruleToMoveDown.setRank(ruleToMoveDown.getRank() + 1);
    }
  }
}
