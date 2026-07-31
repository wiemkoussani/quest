package com.africinvest.erp.dto.workflow;

import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OverviewConfigurationParametersDto {

  private Long workflowDefinitionId;

  private CustomWorkflowDto selectedWorkflow;

  private List<WorkflowDefinitionShortDto> allWorkflowDefinitions;
}
