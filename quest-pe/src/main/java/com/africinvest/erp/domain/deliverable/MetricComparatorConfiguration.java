package com.africinvest.erp.domain.deliverable;

import com.africinvest.erp.domain.commons.GICS;
import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.parameter.Parameter;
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
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class MetricComparatorConfiguration {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private String name;

  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter category;

  @OneToOne(targetEntity = MetricComparatorChartConfiguration.class)
  private MetricComparatorChartConfiguration chartConfiguration;

  @ManyToMany(fetch = FetchType.LAZY)
  private List<Company> companies;

  @ManyToMany(fetch = FetchType.LAZY)
  @JoinTable(name = "MetricComparatorConfiguration_FilteredCompanies", joinColumns = @JoinColumn(name = "config_id"), inverseJoinColumns = @JoinColumn(name = "filteredCompany_id"))
  private List<Company> filteredCompanies;

  @ManyToMany(fetch = FetchType.LAZY)
  private List<Location> countries;

  @ManyToMany(fetch = FetchType.LAZY)
  private List<GICS> sectorsGICS;

  @ManyToMany(fetch = FetchType.LAZY)
  private List<Fund> funds;

  @OneToMany(targetEntity = MetricComparatorBloc.class)
  private List<MetricComparatorBloc> blocs;

  public MetricComparatorConfiguration() {
    this.companies = new ArrayList<Company>();
    this.filteredCompanies = new ArrayList<Company>();
    this.countries = new ArrayList<>();
    this.sectorsGICS = new ArrayList<>();
    this.funds = new ArrayList<>();
    this.blocs = new ArrayList<>();
  }
}
