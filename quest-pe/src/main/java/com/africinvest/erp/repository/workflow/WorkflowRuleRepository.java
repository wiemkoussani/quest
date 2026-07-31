package com.africinvest.erp.repository.workflow;

import com.africinvest.erp.domain.workflow.WorkflowRule;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

public interface WorkflowRuleRepository extends CrudRepository<WorkflowRule, Long> {

  List<WorkflowRule> findAllByOrderByRank();

  WorkflowRule findByRank(Long rank);

  @Query("select count(workflowRule) from WorkflowRule as workflowRule")
  Long countAllRules();
}
