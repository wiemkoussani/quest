package com.africinvest.erp.dto.deal;

import com.africinvest.erp.dto.team.TeamGroupDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DealTeamParametersDto {

  public List<AIUserDto> aiUsers;

  private List<TeamGroupDto> teamGroupList;

  public DealTeamParametersDto() {
    this.aiUsers = new ArrayList<AIUserDto>();
    this.teamGroupList = new ArrayList<>();
  }
}
