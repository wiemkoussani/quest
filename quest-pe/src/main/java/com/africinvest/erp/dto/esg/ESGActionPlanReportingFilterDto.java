package com.africinvest.erp.dto.esg;


import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ESGActionPlanReportingFilterDto {

  private List<Long> companies;
  private String startDate;
  private String endDate;

  public ESGActionPlanReportingFilterDto() {
    this.companies = new ArrayList<Long>();
  }
}
