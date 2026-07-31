package com.africinvest.erp.dto.workflow;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProcessRejectionInfoDto {

  private Long id;

  private boolean rejectedArtifact;

  private boolean rejectedFormStepId;

  private boolean rejectedChecklistId;

  private boolean rejectedStepId;


  public ProcessRejectionInfoDto(Long id, boolean rejectedArtifact, boolean rejectedStepId,
      boolean rejectedFormStepId, boolean rejectedChecklistId) {
    this.id = id;
    this.rejectedArtifact = rejectedArtifact;
    this.rejectedStepId = rejectedStepId;
    this.rejectedFormStepId = rejectedFormStepId;
    this.rejectedChecklistId = rejectedChecklistId;
  }
}
