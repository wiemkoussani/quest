package com.africinvest.erp.domain.fund;

import com.africinvest.erp.domain.investor.Investor;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class ManagementFeesConfigurationPerYear {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private Integer year;

  @Column
  private Double costOfInvestment;

  @Column
  private Double annualFees;

  @Column
  private Date beginOfInvestmentDate;

  @Column
  private Date endOfInvestmentDate;

  @Column
  private Date beginOfDivestmentDate;

  @Column
  private Date endOfDivestmentDate;

  @ManyToOne
  private Fund fund;

  @ManyToMany(targetEntity = Investor.class)
  @JoinTable(name = "ManagementFeesConfiguration_IncludedInvestors", joinColumns = @JoinColumn(name = "CONFIG_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "INVESTOR_ID", referencedColumnName = "id"))
  private List<Investor> includedInvestors;

  @ManyToMany(targetEntity = Investor.class)
  @JoinTable(name = "ManagementFeesConfiguration_ExcludedInvestors", joinColumns = @JoinColumn(name = "CONFIG_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "INVESTOR_ID", referencedColumnName = "id"))
  private List<Investor> excludedInvestors;

  public ManagementFeesConfigurationPerYear() {
    this.includedInvestors = new ArrayList<Investor>();
    this.excludedInvestors = new ArrayList<Investor>();
  }
}
