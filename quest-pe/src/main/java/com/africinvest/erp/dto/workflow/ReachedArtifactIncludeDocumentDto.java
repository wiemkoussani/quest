package com.africinvest.erp.dto.workflow;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReachedArtifactIncludeDocumentDto {

  private Long id;

  private String artifactName;

  private String state;

  private boolean required;

  private List<ProcessArtifactInstanceVersionDto> versionDto;

  private ProcessOnGoingRequestDto onGoingRequest;

  public ReachedArtifactIncludeDocumentDto() {
    this.versionDto = new ArrayList<>();
  }
}
