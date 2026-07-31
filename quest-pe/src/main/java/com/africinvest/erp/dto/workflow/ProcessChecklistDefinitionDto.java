package com.africinvest.erp.dto.workflow;

import com.africinvest.erp.dto.checklist.ChecklistDataDto;
import com.africinvest.erp.dto.checklist.ChecklistInstanceDto;
import com.africinvest.erp.dto.team.TeamMemberDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProcessChecklistDefinitionDto {

  private Long id;

  private String label;

  private String description;

  private boolean isRequired;

  private int requiredValidations;

  private ProcessStepDto processStepDefinition;

  private ChecklistInstanceDto checklistInstance;

  private List<TeamMemberDto> assignees;

  private List<TeamMemberDto> validators;

  private ChecklistDataDto checklistData;


  public ProcessChecklistDefinitionDto() {
    assignees = new ArrayList<>();
    validators = new ArrayList<>();
  }
}
