package com.africinvest.erp.domain.financial;

import com.africinvest.erp.domain.commons.GICS;
import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deliverable.ComparatorChartPoint;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.userManagement.InvestorPortalUser;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class PortalComparatorConfiguration {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private String name;

  @Column
  private String type;

  @Column
  private String xTitle;

  @Column
  private String yTitle;

  @ManyToMany(fetch = FetchType.LAZY)
  private List<Company> companies;

  @ManyToMany(fetch = FetchType.LAZY)
  @JoinTable(name = "ComparatorConfiguration_FilteredCompanies", joinColumns = @JoinColumn(name = "config_id"), inverseJoinColumns = @JoinColumn(name = "filteredCompany_id"))
  private List<Company> filteredCompanies;

  @ManyToMany(fetch = FetchType.LAZY)
  private List<Location> countries;

  @ManyToMany(fetch = FetchType.LAZY)
  private List<Parameter> financialSectors;

  @ManyToMany(fetch = FetchType.LAZY)
  private List<GICS> sectorsGICS;

  @ManyToMany(fetch = FetchType.LAZY)
  private List<Fund> funds;

  @OneToMany(targetEntity = PortalComparatorBloc.class)
  private List<PortalComparatorBloc> blocs;

  @OneToMany(targetEntity = ComparatorChartPoint.class)
  private List<ComparatorChartPoint> chartPoints;

  @ManyToOne
  private InvestorPortalUser investorPortalUser;

  public PortalComparatorConfiguration() {
    this.companies = new ArrayList<Company>();
    this.filteredCompanies = new ArrayList<Company>();
    this.countries = new ArrayList<Location>();
    this.financialSectors = new ArrayList<Parameter>();
    this.blocs = new ArrayList<PortalComparatorBloc>();
    this.sectorsGICS = new ArrayList<GICS>();
    this.funds = new ArrayList<Fund>();
    this.chartPoints = new ArrayList<ComparatorChartPoint>();
  }
}
