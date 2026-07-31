package com.africinvest.erp.dto.team;

import com.africinvest.erp.dto.crm.ParameterDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TeamMemberDto {

  private Long id;

  private String label;

  private String type;

  private boolean boardMember;

  private boolean investmentTeamMember;

  private List<ParameterDto> positions;

  public TeamMemberDto() {
    this.positions = new ArrayList<>();
  }

}
