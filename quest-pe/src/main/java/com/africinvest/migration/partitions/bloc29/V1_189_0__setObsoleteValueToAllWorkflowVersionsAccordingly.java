package com.africinvest.migration.partitions.bloc29;

import com.africinvest.erp.domain.workflow.WorkflowDefinition;
import com.africinvest.erp.repository.workflow.WorkflowDefinitionRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_189_0__setObsoleteValueToAllWorkflowVersionsAccordingly extends
    BaseJavaMigration {

  private final WorkflowDefinitionRepository workflowDefinitionRepository =
      SpringUtility.getBean(WorkflowDefinitionRepository.class);

  @Override
  public void migrate(Context context) throws Exception {
    Iterable<WorkflowDefinition> all = workflowDefinitionRepository
        .findAll();

    all.forEach(workflowDefinition -> {
      long workflowDefinitionUsed = workflowDefinitionRepository.isWorkflowDefinitionUsed(
          workflowDefinition.getId());
      //if workflowDefinitionUsed == 0 --> workflow is not used --> workflow is obsolete
      workflowDefinition.setObsolete(workflowDefinitionUsed == 0);
    });
    
  }

}
