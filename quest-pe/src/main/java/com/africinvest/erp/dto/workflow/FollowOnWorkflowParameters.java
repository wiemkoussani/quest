package com.africinvest.erp.dto.workflow;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FollowOnWorkflowParameters {

  private List<CustomWorkflowDto> allCustomWorkflow;

  public FollowOnWorkflowParameters() {
    this.allCustomWorkflow = new ArrayList<>();
  }
}
