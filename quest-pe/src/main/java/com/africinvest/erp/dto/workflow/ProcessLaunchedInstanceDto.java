package com.africinvest.erp.dto.workflow;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProcessLaunchedInstanceDto {

  private String dealName;

  private String dealSource;

  private List<ReachedStepIncludeDocumentDto> processInstanceReachedSteps;

  private ProcessDefinitionDto processDefinitionDto;

  public ProcessLaunchedInstanceDto() {
    this.processInstanceReachedSteps = new ArrayList<>();
  }

  public void addProcessInstanceReachedStep(
      ReachedStepIncludeDocumentDto reachedStepIncludeDocumentDto) {
    this.processInstanceReachedSteps.add(reachedStepIncludeDocumentDto);
  }
}
