package com.africinvest.erp.dto.workflow;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProcessInstanceReachedStepDto {

  private String stepName;

  private String state;
  private int reachedStepNumber;

  private List<ProcessInstanceReachedArtifactDto> reachedArtifactList;

  public ProcessInstanceReachedStepDto() {
    this.reachedArtifactList = new ArrayList<>();
  }
}
