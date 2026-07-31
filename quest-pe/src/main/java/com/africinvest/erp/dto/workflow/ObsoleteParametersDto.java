package com.africinvest.erp.dto.workflow;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ObsoleteParametersDto {

  private List<ProcessStepDto> parameters;
  private List<ProcessStepDto> obsoleteSteps;
  private List<ArtifactDto> obsoleteArtifacts;

  public ObsoleteParametersDto() {
    this.parameters = new ArrayList<>();
    this.obsoleteSteps = new ArrayList<>();
    this.obsoleteArtifacts = new ArrayList<>();
  }

  public void addParameter(ProcessStepDto parameter) {
    this.parameters.add(parameter);
  }

  public void addObsoleteStep(ProcessStepDto obProcessStep) {
    this.obsoleteSteps.add(obProcessStep);
  }

  public void addAllObsoleteStep(List<ProcessStepDto> obProcessStepList) {
    this.obsoleteSteps.addAll(obProcessStepList);
  }

  public void addObsoleteArtifact(ArtifactDto artifact) {
    this.obsoleteArtifacts.add(artifact);
  }

  public void addAllObsoleteArtifact(List<ArtifactDto> artifactList) {
    this.obsoleteArtifacts.addAll(artifactList);
  }
}
