package com.africinvest.erp.dto.reporting;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CashflowReportingFilterDto {

  private List<Long> companies;

  private List<Long> funds;

  private List<Long> investors;

  private Date startDate;

  private Date endDate;

  public CashflowReportingFilterDto() {
    this.funds = new ArrayList<Long>();
    this.companies = new ArrayList<Long>();
    this.investors = new ArrayList<Long>();
  }
}
