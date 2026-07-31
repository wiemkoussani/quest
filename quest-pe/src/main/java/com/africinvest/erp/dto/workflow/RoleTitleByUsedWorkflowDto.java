package com.africinvest.erp.dto.workflow;

import com.africinvest.erp.dto.team.TeamMemberDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RoleTitleByUsedWorkflowDto {

  private List<TeamMemberDto> roleTitleList;

  private String workflowVersionDto;

  public RoleTitleByUsedWorkflowDto() {
    this.roleTitleList = new ArrayList<>();
  }

  public RoleTitleByUsedWorkflowDto(List<TeamMemberDto> roleTitleList, String workflowVersionDto) {
    this.roleTitleList = roleTitleList;
    this.workflowVersionDto = workflowVersionDto;
  }
}
