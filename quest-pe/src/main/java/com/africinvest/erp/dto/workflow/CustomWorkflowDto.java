package com.africinvest.erp.dto.workflow;

import com.africinvest.erp.dto.team.TeamDefinitionDto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CustomWorkflowDto {

  private Long id;

  private String name;

  private String description;

  private TeamDefinitionDto teamDefinition;
}
