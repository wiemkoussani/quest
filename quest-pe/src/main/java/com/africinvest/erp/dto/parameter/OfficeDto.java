package com.africinvest.erp.dto.parameter;

import com.africinvest.erp.dto.team.TeamMemberInstanceDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OfficeDto {

  private boolean active;

  private Long id;

  private String officeName;

  private List<TeamMemberInstanceDto> defaultTeamMembers;

  private Integer sortRank;

  public OfficeDto() {
    this.active = true;
    this.defaultTeamMembers = new ArrayList<>();
  }

  public OfficeDto(Long id, String officeName) {
    this.id = id;
    this.officeName = officeName;
  }
}
