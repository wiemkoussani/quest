package com.africinvest.erp.dto.deal;

import com.africinvest.erp.dto.team.TeamMemberInstanceDto;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DynamicDealTeamDto {

  private Long id;

  private Long dealId;

  private List<TeamMemberInstanceDto> teamMemberInstanceList;

  private Long teamDefinitionId;

 
}
