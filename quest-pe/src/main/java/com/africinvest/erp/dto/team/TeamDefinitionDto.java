package com.africinvest.erp.dto.team;

import java.util.Date;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TeamDefinitionDto {

  private Long id;
  private Date creationDate;
  private List<TeamGroupDto> teamGroupList;

}
