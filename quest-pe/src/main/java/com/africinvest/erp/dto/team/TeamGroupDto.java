package com.africinvest.erp.dto.team;

import java.util.HashSet;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TeamGroupDto {

  private Long id;

  private String label;

  private Set<TeamMemberDto> teamMemberList;

  public TeamGroupDto() {
    teamMemberList = new HashSet<>();
  }
}
