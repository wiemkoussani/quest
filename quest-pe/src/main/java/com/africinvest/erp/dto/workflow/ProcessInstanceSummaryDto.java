package com.africinvest.erp.dto.workflow;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProcessInstanceSummaryDto {

  private Long id;

  private ProcessDefinitionDto processDefinition;

  private String state;

  private List<ProcessInstanceReachedStepDto> reachedStepList;

  private List<ProcessInstanceReachedStepDto> currentSteps;

  private int totalStepNumber;


  public ProcessInstanceSummaryDto() {
    this.reachedStepList = new ArrayList<>();
    this.currentSteps = new ArrayList<>();
  }

  public void addReachedStep(ProcessInstanceReachedStepDto reachedStep) {
    this.reachedStepList.add(reachedStep);
  }
}
