package com.africinvest.erp.dto.team;

import com.africinvest.erp.dto.userManagement.AIUserDto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TeamMemberInstanceDto {

  private Long id;

  private AIUserDto concreteUser;

  private TeamMemberDto teamMember;

  public TeamMemberInstanceDto() {
  }
}
