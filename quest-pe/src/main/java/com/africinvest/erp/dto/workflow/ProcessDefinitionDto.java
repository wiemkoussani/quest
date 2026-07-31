package com.africinvest.erp.dto.workflow;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProcessDefinitionDto {

  private Long id;

  private String name;

  private String description;

  private List<ProcessStepDto> processStepList;

  private boolean hasInstance;

  private List<ProcessDefinitionDto> previousVersions;

  private CustomWorkflowDto workflow;

  public ProcessDefinitionDto() {
    this.processStepList = new ArrayList<>();
    this.previousVersions = new ArrayList<>();
  }

  public ProcessStepDto findStepByLabel(String stepLabel) {
    ProcessStepDto result = null;
    for (ProcessStepDto processStepDto : this.processStepList) {
      if (processStepDto.getLabel().equals(stepLabel)) {
        result = processStepDto;
      }
    }
    return result;
  }
}
