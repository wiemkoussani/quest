package com.africinvest.erp.domain.deliverable;

import com.africinvest.erp.domain.commons.GICS;
import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.financial.FinancialComparisonParameters;
import com.africinvest.erp.domain.parameter.Parameter;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class ComparatorParameters {

  @ManyToMany(fetch = FetchType.LAZY)
  private List<Company> companies;

  @ManyToMany(fetch = FetchType.LAZY)
  private List<Location> countries;

  @ManyToMany(fetch = FetchType.LAZY)
  private List<Parameter> financialSectors;
  @ManyToMany(fetch = FetchType.LAZY)
  private List<FinancialComparisonParameters> financialComparisonParameters;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private String name;

  @ManyToMany(fetch = FetchType.LAZY)
  private List<GICS> sectorsGICS;

  public ComparatorParameters() {
    this.companies = new ArrayList<Company>();
    this.countries = new ArrayList<Location>();
    this.financialSectors = new ArrayList<Parameter>();
    this.financialComparisonParameters = new ArrayList<FinancialComparisonParameters>();
    this.sectorsGICS = new ArrayList<GICS>();
  }
}
