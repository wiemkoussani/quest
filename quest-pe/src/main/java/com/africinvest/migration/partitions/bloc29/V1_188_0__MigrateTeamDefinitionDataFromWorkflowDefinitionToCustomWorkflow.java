package com.africinvest.migration.partitions.bloc29;

import com.africinvest.erp.domain.workflow.CustomWorkflow;
import com.africinvest.erp.domain.workflow.WorkflowDefinition;
import com.africinvest.erp.repository.workflow.CustomWorkflowRepository;
import com.africinvest.erp.repository.workflow.WorkflowDefinitionRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import java.util.List;

public class V1_188_0__MigrateTeamDefinitionDataFromWorkflowDefinitionToCustomWorkflow extends
    BaseJavaMigration {

  private final WorkflowDefinitionRepository workflowDefinitionRepository =
      SpringUtility.getBean(WorkflowDefinitionRepository.class);
  private final CustomWorkflowRepository customWorkflowRepository =
      SpringUtility.getBean(CustomWorkflowRepository.class);

  @Override
  public void migrate(Context context) throws Exception {
    List<CustomWorkflow> customWorkflows = customWorkflowRepository.findAllByActiveTrue();
    customWorkflows.forEach(customWorkflow -> {
      if (customWorkflow.getTeamDefinition() == null) {
        WorkflowDefinition newestWorkflowDefinition = workflowDefinitionRepository.
            findFirst1ByCustomWorkflowIdOrderByWorkflowModificationDateDesc(customWorkflow.getId());
        customWorkflow.setTeamDefinition(newestWorkflowDefinition.getTeamDefinition());
      }
    });
  }

}
