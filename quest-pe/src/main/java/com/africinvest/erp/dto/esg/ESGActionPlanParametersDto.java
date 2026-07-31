package com.africinvest.erp.dto.esg;

import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.parameter.RegionDto;
import com.africinvest.erp.dto.parameter.SynonymParameterDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ESGActionPlanParametersDto {

  private List<SynonymParameterDto> completionIndicatorList;

  private List<ParameterDto> severityList;

  private List<ParameterDto> standardPerformance;

  private List<RegionDto> countries;

  private List<ActionPlanCategoryParameterDto> actionPlanCategories;

  private List<ParameterDto> quarterProgressList;

  private List<ParameterDto> responsibles;

  public ESGActionPlanParametersDto() {
    this.completionIndicatorList = new ArrayList<>();
    this.severityList = new ArrayList<>();
    this.standardPerformance = new ArrayList<>();
    this.countries = new ArrayList<>();
    this.actionPlanCategories = new ArrayList<>();
    this.quarterProgressList = new ArrayList<>();
    this.responsibles = new ArrayList<>();
  }
}
