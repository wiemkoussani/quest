package com.africinvest.erp.dto.fund;

import com.africinvest.erp.dto.team.TeamMemberInstanceDto;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class DynamicFundTeamDto {

  private Long id;

  private Long fundId;

  private List<TeamMemberInstanceDto> teamMemberInstanceList;
}
