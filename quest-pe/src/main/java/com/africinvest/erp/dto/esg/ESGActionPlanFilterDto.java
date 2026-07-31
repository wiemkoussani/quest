package com.africinvest.erp.dto.esg;

import com.africinvest.erp.enumerations.ActionPlanCategoryEnum;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ESGActionPlanFilterDto {

  private List<Long> completionIndicatorList;

  private List<Long> severityList;

  private List<Long> countries;

  private List<Long> companies;

  private List<Long> funds;

  private Long dealId;

  private List<ActionPlanCategoryEnum> planCategoryEnumType;

  private List<Long> actionPlanCategories;

  public ESGActionPlanFilterDto() {
    this.completionIndicatorList = new ArrayList<Long>();
    this.severityList = new ArrayList<Long>();
    this.companies = new ArrayList<Long>();
    this.funds = new ArrayList<Long>();
    this.countries = new ArrayList<Long>();
    this.planCategoryEnumType = new ArrayList<>();
    this.actionPlanCategories = new ArrayList<>();
  }
}
