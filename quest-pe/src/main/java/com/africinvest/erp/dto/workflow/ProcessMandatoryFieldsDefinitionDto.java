package com.africinvest.erp.dto.workflow;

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
public class ProcessMandatoryFieldsDefinitionDto {

  private Long id;

  private String label;

  private String description;

  private boolean isRequired;

  private int requiredValidations;

  private ProcessStepDto processStepDefinition;

  private Set<MandatoryFieldsEnum> mandatoryFields;

  private List<Long> dynamicICApprovalMandatoryFields;

  private List<Long> dynamicSubICApprovalMandatoryFields;

  private List<Long> dynamicCompanyKeyDatesMandatoryFields;

  private List<Long> dynamicDealMainTermMandatoryFields;

  private List<TeamMemberDto> assignees;

  private List<TeamMemberDto> validators;

  private List<Long> customKeyFigureFields;

  private List<Long> customValuationAtEntryFields;

  private List<Long> customOtherDealInfoFields;

  private List<Long> customDealOverviewFields;

  public ProcessMandatoryFieldsDefinitionDto() {
    mandatoryFields = new HashSet<>();
    dynamicICApprovalMandatoryFields = new ArrayList<>();
    dynamicSubICApprovalMandatoryFields = new ArrayList<>();
    dynamicCompanyKeyDatesMandatoryFields = new ArrayList<>();
    dynamicDealMainTermMandatoryFields = new ArrayList<>();
    customKeyFigureFields = new ArrayList<>();
    customValuationAtEntryFields = new ArrayList<>();
    customOtherDealInfoFields = new ArrayList<>();
    customDealOverviewFields = new ArrayList<>();
    assignees = new ArrayList<>();
    validators = new ArrayList<>();
  }
}
