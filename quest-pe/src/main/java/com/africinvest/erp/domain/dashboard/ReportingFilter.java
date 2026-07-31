package com.africinvest.erp.domain.dashboard;

import com.africinvest.erp.domain.commons.GICS;
import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.parameter.Office;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.userManagement.Operation;
import com.africinvest.erp.domain.workflow.Status;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import jakarta.persistence.*;

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class ReportingFilter {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  Long id;
  @ManyToMany
  private List<Fund> funds;
  @ManyToMany
  private List<Company> companies;
  @ManyToMany
  private List<Location> locations;
  @ManyToMany
  private List<Office> officeInCharge;
  @ManyToMany
  private List<Status> status;
  @ManyToMany
  private List<GICS> gics;
  @ManyToMany
  private List<Operation> operationTypes;

  @ManyToMany
  private List<Investor> investors;

  @ManyToMany
  @JoinTable(name = "reportingFilter_investementRange", joinColumns = @JoinColumn(name = "ReportingFilter_id", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "investementRanges_id", referencedColumnName = "id"))
  private List<Parameter> investementRanges;

  @ManyToMany
  @JoinTable(name = "reportingFilter_eAndsCategories", joinColumns = @JoinColumn(name = "ReportingFilter_id", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "eAndsCategories_id", referencedColumnName = "id"))
  private List<Parameter> eAndsCategories;

  @ManyToMany
  @JoinTable(name = "reportingFilter_exitType", joinColumns = @JoinColumn(name = "ReportingFilter_id", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "exitTypes_id", referencedColumnName = "id"))
  private List<Parameter> exitTypes;

  private String startDate;

  private String endDate;

  private Date cashflowStartDate;

  private Date cashflowEndDate;

  private Date startInvestDate;

  private Date endInvestDate;

  private Date startExitDate;

  private Date endExitDate;

  public ReportingFilter() {
    this.funds = new ArrayList<Fund>();
    this.companies = new ArrayList<Company>();
    this.locations = new ArrayList<Location>();
    this.officeInCharge = new ArrayList<Office>();
    this.status = new ArrayList<Status>();
    this.gics = new ArrayList<GICS>();
    this.operationTypes = new ArrayList<Operation>();
    this.investors = new ArrayList<Investor>();
    this.investementRanges = new ArrayList<>();
    this.eAndsCategories = new ArrayList<>();
    this.exitTypes = new ArrayList<>();
    this.startDate = "";
    this.endDate = "";
  }

  public void clearAllLists() {
    this.getInvestors().clear();
    this.getFunds().clear();
    this.getCompanies().clear();
    this.getGics().clear();
    this.getInvestementRanges().clear();
    this.getLocations().clear();
    this.getOfficeInCharge().clear();
    this.getLocations().clear();
    this.getOperationTypes().clear();
    this.getStatus().clear();
    this.getExitTypes().clear();
    this.getEAndsCategories().clear();
  }
}
