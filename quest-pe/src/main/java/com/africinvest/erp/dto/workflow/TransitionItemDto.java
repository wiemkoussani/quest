package com.africinvest.erp.dto.workflow;

import com.africinvest.erp.dto.checklist.ChecklistInstanceDto;
import com.africinvest.erp.dto.team.TeamMemberDto;
import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TransitionItemDto {

  private Long id;

  private StatusDto source;

  private StatusDto destination;

  private Set<MandatoryFieldsEnum> mandatoryFields;

  private List<TeamMemberDto> validators;

  private ChecklistInstanceDto checklistInstance;

  private ProcessDefinitionDto processDefinition;

  private List<Long> dynamicICApprovalMandatoryFields;

  private List<Long> dynamicSubICApprovalMandatoryFields;

  private List<Long> dynamicDealMainTermMandatoryFields;

  private List<Long> dynamicCompanyKeyDatesMandatoryFields;

  private List<Long> customKeyFigureFields;

  private List<Long> customValuationAtEntryFields;

  private List<Long> customOtherDealInfoFields;

  private List<Long> customDealOverviewFields;

  public TransitionItemDto() {
    mandatoryFields = new HashSet<>();
    validators = new ArrayList<>();
  }
}
