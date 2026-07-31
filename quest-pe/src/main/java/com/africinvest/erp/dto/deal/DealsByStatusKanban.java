package com.africinvest.erp.dto.deal;

import com.africinvest.erp.dto.workflow.CustomWorkflowDto;
import com.africinvest.erp.dto.workflow.WorkflowCluster;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DealsByStatusKanban {

  private CustomWorkflowDto selectedWorkflow;
  private WorkflowCluster boardSource;
  private LinkedHashMap<String, List<DealSnapshotDto>> board;
  private Set<WorkflowCluster> workflowVersionCluster;

  public DealsByStatusKanban() {
  }

  public DealsByStatusKanban(CustomWorkflowDto selectedWorkflow, WorkflowCluster boardSource,
      LinkedHashMap<String, List<DealSnapshotDto>> board,
      Set<WorkflowCluster> workflowVersionCluster) {
    this.selectedWorkflow = selectedWorkflow;
    this.boardSource = boardSource;
    this.board = board;
    this.workflowVersionCluster = workflowVersionCluster;
  }
}
