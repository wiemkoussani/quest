package com.africinvest.erp.repository.workflow;

import com.africinvest.erp.domain.workflow.ProcessInstance;
import com.africinvest.erp.domain.workflow.ProcessInstanceReachedStep;
import com.africinvest.erp.domain.workflow.ProcessStepDefinition;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface ProcessInstanceReachedStepRepository extends
    CrudRepository<ProcessInstanceReachedStep, Long>,
    RevisionRepository<ProcessInstanceReachedStep, Long, Integer> {

  ProcessInstanceReachedStep findProcessInstanceReachedStepByProcessStepDefinitionAndProcessInstance(
      ProcessStepDefinition step, ProcessInstance processInstance);

  ProcessInstanceReachedStep save(ProcessInstanceReachedStep reachedStep);
}
