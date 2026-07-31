package com.africinvest.erp.dto.workflow;

import com.africinvest.erp.dto.team.TeamMemberDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ArtifactDto {

  private Long id;

  private String label;

  private String description;

  private boolean isRequired;

  private int requiredValidations;

  private List<TeamMemberDto> uploaders;

  private List<TeamMemberDto> validators;

  private boolean isSuperAdminsIncludedAsValidators = false;

  private boolean amendable;

  public ArtifactDto() {
    this.uploaders = new ArrayList<>();
    this.validators = new ArrayList<>();
  }
}
