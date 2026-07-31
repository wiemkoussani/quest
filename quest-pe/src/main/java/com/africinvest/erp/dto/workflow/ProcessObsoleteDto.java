package com.africinvest.erp.dto.workflow;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProcessObsoleteDto {

  private Long rejectedValidationStepId;
  private Long rejectedValidationArtifactId;
  private List<Long> obsoleteSteps;
  private List<Long> obsoleteArtifacts;
  private String reasonOfRejection;
  private Long rejectedValidationFormStepId;
  private Long rejectedValidationChecklistId;

  public ProcessObsoleteDto() {
    this.obsoleteArtifacts = new ArrayList<>();
    this.obsoleteSteps = new ArrayList<>();
  }
}
