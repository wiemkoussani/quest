package com.africinvest.erp.dto.deal;

import com.africinvest.erp.dto.workflow.CustomWorkflowDto;
import com.africinvest.erp.dto.workflow.WorkflowDefinitionShortDto;
import java.util.LinkedHashMap;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DealKanban {

  private LinkedHashMap<String, List<DealSnapshotDto>> kanbanData;

  private Long workflowDefinitionId;

  private CustomWorkflowDto selectedWorkflow;

  private List<WorkflowDefinitionShortDto> allWorkflowDefinitions;

  private boolean hasDealsFromOtherWorkflowDefinition;

  public DealKanban() {
  }

  public DealKanban(
      LinkedHashMap<String, List<DealSnapshotDto>> kanbanData,
      Long workflowDefinitionId,
      CustomWorkflowDto selectedWorkflow,
      boolean hasDealsFromOtherWorkflowDefinition,
      List<WorkflowDefinitionShortDto> allWorkflowDefinitions
  ) {
    this.kanbanData = kanbanData;
    this.workflowDefinitionId = workflowDefinitionId;
    this.hasDealsFromOtherWorkflowDefinition = hasDealsFromOtherWorkflowDefinition;
    this.selectedWorkflow = selectedWorkflow;
    this.allWorkflowDefinitions = allWorkflowDefinitions;
  }
}
