package com.africinvest.erp.dto.workflow;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FollowOnConfiguration {

  private List<StatusDto> enableFollowOnStatus;

  private CustomWorkflowDto followOnCustomWorkflow;

  private List<StatusDto> approvalFollowOnStatus;

  public FollowOnConfiguration() {

    this.enableFollowOnStatus = new ArrayList<>();
    this.approvalFollowOnStatus = new ArrayList<>();
  }
}
