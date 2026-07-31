package com.africinvest.erp.dto.workflow;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DynamicLifeCycleDto {

  private Long id;

  private WorkflowDefinitionDto workflowDefinition;

  private WorkflowInstanceDto workflowInstance;
}
