package com.africinvest.erp.dto.reporting;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReportingFilterDto {

  private Long id;
  private List<Long> funds;

  private List<Long> companies;

  private List<Long> locations;

  private List<Long> officeInCharge;

  private List<String> status;

  private List<Long> sectors;

  private List<Long> operationTypes;

  private List<Long> investors;

  private List<String> investementRanges;

  private List<String> eAndsCategories;

  private List<String> exitTypes;
  private String startDate;
  private String endDate;

  private Date cashflowStartDate;

  private Date cashflowEndDate;

  private Date startInvestDate;

  private Date endInvestDate;

  private Date startExitDate;

  private Date endExitDate;


  public ReportingFilterDto() {
    this.funds = new ArrayList<Long>();
    this.companies = new ArrayList<Long>();
    this.locations = new ArrayList<Long>();
    this.officeInCharge = new ArrayList<Long>();
    this.status = new ArrayList<String>();
    this.sectors = new ArrayList<Long>();
    this.operationTypes = new ArrayList<Long>();
    this.investors = new ArrayList<Long>();
    this.investementRanges = new ArrayList<>();
    this.eAndsCategories = new ArrayList<>();
    this.exitTypes = new ArrayList<>();
    this.startDate = "";
    this.endDate = "";

  }


  @Override
  public String toString() {
    return "ReportingFilterDto{" +
        "funds=" + funds +
        ", companies=" + companies +
        ", locations=" + locations +
        ", officeInCharge=" + officeInCharge +
        ", status=" + status +
        ", sectors=" + sectors +
        ", operationTypes=" + operationTypes +
        '}';
  }
}
