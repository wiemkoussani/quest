package com.africinvest.erp.dto.userManagement;

import com.africinvest.erp.dto.team.TeamMemberDto;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserProfileDto {

  private Long id;
  private String name;
  private String description;
  private List<TeamMemberDto> roles;
}
