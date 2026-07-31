package com.africinvest.erp.domain.workflow;

import com.africinvest.erp.enumerations.CompanyDynamicStatusEnum;
import com.africinvest.erp.enumerations.DealCardinalityEnum;
import com.africinvest.erp.enumerations.DealStatusEnum;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class CompanyStatusConfig {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)

  private Long id;

  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private CompanyDynamicStatusEnum companyStatus;

  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private DealCardinalityEnum dealCardinality;

  @Deprecated
  @ManyToMany
  @JoinTable(name = "CompanyStatusConfig_Status", joinColumns = @JoinColumn(name = "CONFIG_ID"), inverseJoinColumns = @JoinColumn(name = "STATUS_ID"))
  private List<Status> stagedStatuses;


  @ElementCollection
  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private List<DealStatusEnum> statusTypes;


  private int priority;


  public CompanyStatusConfig() {
    this.stagedStatuses = new ArrayList<>();
    this.statusTypes = new ArrayList<>();
  }

  public CompanyStatusConfig(CompanyDynamicStatusEnum companyStatus,
      DealCardinalityEnum dealCardinality,
      List<Status> stagedStatuses) {
    this.companyStatus = companyStatus;
    this.dealCardinality = dealCardinality;
    this.stagedStatuses = stagedStatuses;
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public DealCardinalityEnum getDealCardinality() {
    return dealCardinality;
  }

  public void setDealCardinality(DealCardinalityEnum dealCardinality) {
    this.dealCardinality = dealCardinality;
  }

  public List<Status> getStagedStatuses() {
    return stagedStatuses;
  }

  public void setStagedStatuses(List<Status> stagedStatuses) {
    this.stagedStatuses = stagedStatuses;
  }

  public CompanyDynamicStatusEnum getCompanyStatus() {
    return companyStatus;
  }

  public void setCompanyStatus(CompanyDynamicStatusEnum companyStatus) {
    this.companyStatus = companyStatus;
  }
}
