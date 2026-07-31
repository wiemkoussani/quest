package com.africinvest.erp.dto.workflow;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class WorkflowCluster implements Comparable<WorkflowCluster> {

  private String labelGroup;
  private List<WorkflowDefinitionShortDto> workflowDefinitionList;
  private StatusGroupDto statusGroup;
  private Integer order;

  public WorkflowCluster(String customWorkflowName, int index) {
    this.labelGroup = customWorkflowName + "-status structure-" + index;
    this.workflowDefinitionList = new ArrayList<>();
    this.order = index;
  }

  public void addWorkflowDefinition(WorkflowDefinitionShortDto workflowDefinition) {
    this.workflowDefinitionList.add(workflowDefinition);
  }

  @Override
  public int compareTo(WorkflowCluster workflowCluster) {
    if (order.equals(workflowCluster.getOrder())) {
      return 0;
    } else if (order < workflowCluster.getOrder()) {
      return -1;
    } else {
      return 1;
    }
  }
}
