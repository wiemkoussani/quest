package com.africinvest.erp.dto.workflow;

import com.africinvest.erp.dto.team.TeamDefinitionDto;
import com.africinvest.erp.enumerations.WorkflowModificationEnum;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class WorkflowDefinitionDto {

  private Long id;
  private TransitionSnapshotDto transitionSnapshot;
  @Deprecated(since = "25 oct 2023, use teamDefinition in CustomWorkflowDto instead")
  private TeamDefinitionDto teamDefinition;
  private WorkflowModificationEnum workflowModification;
  private StatusGroupDto statusGroup;
  private Date workflowModificationDate;
  private StatusDto coInvForkStatus;
  private CustomWorkflowDto customWorkflow;
  private String version;
  private List<StatusDto> cashflowStatusList;
  private boolean obsolete = false;

  public WorkflowDefinitionDto() {
    this.cashflowStatusList = new ArrayList<>();
  }

}
