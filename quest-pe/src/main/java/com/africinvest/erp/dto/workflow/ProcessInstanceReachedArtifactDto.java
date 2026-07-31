package com.africinvest.erp.dto.workflow;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProcessInstanceReachedArtifactDto {

  private String artifactName;

  private String state;
}
