package com.africinvest.erp.dto.workflow;

import com.africinvest.erp.dto.team.TeamMemberDto;
import com.africinvest.erp.enumerations.StepTypeEnum;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProcessStepDto {

  private Long id;

  private String label;

  private int rank;

  private String description;

  private boolean hasArtifacts;
  private StepTypeEnum type;

  private List<TeamMemberDto> validators;

  private int requiredValidations;

  private List<ArtifactDto> artifacts;

  private List<ObsoleteStepDto> obsoleteSteps;

  private List<ObsoleteArtifactDto> obsoleteArtifacts;

  private ProcessMandatoryFieldsDefinitionDto processMandatoryFieldsDefinition;

  private ProcessChecklistDefinitionDto processChecklistDefinitionDto;
  private List<Integer> nextStepsRanks;

  public ProcessStepDto() {
    this.validators = new ArrayList<>();
    this.artifacts = new ArrayList<>();
    this.obsoleteArtifacts = new ArrayList<>();
    this.obsoleteSteps = new ArrayList<>();
    this.nextStepsRanks = new ArrayList<>();

  }

  public void addValidators(TeamMemberDto validator) {
    this.validators.add(validator);
  }

  public void addArtifact(ArtifactDto artifactDto) {
    this.artifacts.add(artifactDto);
  }

  public void addObsoleteStep(ObsoleteStepDto obsoleteStepDto) {
    this.obsoleteSteps.add(obsoleteStepDto);
  }

  public void addObsoleteArtifact(ObsoleteArtifactDto obsoleteArtifactDto) {
    this.obsoleteArtifacts.add(obsoleteArtifactDto);
  }
}
