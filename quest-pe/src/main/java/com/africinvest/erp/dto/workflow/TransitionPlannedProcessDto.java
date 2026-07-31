package com.africinvest.erp.dto.workflow;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TransitionPlannedProcessDto {

  private Long id;
  private ProcessDefinitionDto processDefinition;

}
