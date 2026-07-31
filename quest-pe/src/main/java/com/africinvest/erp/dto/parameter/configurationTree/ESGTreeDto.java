package com.africinvest.erp.dto.parameter.configurationTree;

import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.esg.ActionPlanCategoryParameterDto;
import com.africinvest.erp.dto.parameter.SynonymParameterDto;
import java.util.ArrayList;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ESGTreeDto {

  private ArrayList<ParameterDto> ESGCategory;

  private ArrayList<ParameterDto> ESGAssessment;

  private ArrayList<ParameterDto> ESGStandardPerformance;

  private ArrayList<ParameterDto> severityESGAp;

  private ArrayList<ParameterDto> riskLevels;

  private ArrayList<SynonymParameterDto> completionIndicator;

  private ArrayList<ParameterDto> incidentSeverity;

  private ArrayList<ParameterDto> incidentType;

  private ArrayList<ParameterDto> accidentIndicator = new ArrayList<>();

  private ArrayList<ParameterDto> percentRealization;

  private ArrayList<ParameterDto> enhancementType;

  private ArrayList<ParameterDto> actionPlanStatus;

  private ArrayList<ParameterDto> grade;

  private ArrayList<ParameterDto> scoring;
  private ArrayList<ActionPlanCategoryParameterDto> actionPlanCategory;
  private ArrayList<ParameterDto> responsible;
  private ArrayList<ParameterDto> quarterProgress;

  private ArrayList<ParameterDto> siteCategory;

}
