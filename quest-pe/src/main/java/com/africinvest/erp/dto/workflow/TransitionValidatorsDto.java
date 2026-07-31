package com.africinvest.erp.dto.workflow;

import com.africinvest.erp.dto.team.TeamMemberDto;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TransitionValidatorsDto {

  private Long id;
  private List<TeamMemberDto> validators;
}
