package com.africinvest.erp.domain.deliverable;

import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.userManagement.CompanyProfile;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class MetricRule {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private String name;

  @ManyToMany(targetEntity = CompanyProfile.class)
  @JoinTable(name = "METRIC_RULE_PROFILE", joinColumns = @JoinColumn(name = "RULE_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "PROFILE_ID", referencedColumnName = "id"))
  private List<CompanyProfile> companyProfiles;

  @ManyToMany(targetEntity = AfricinvestEntitySummary.class)
  @JoinTable(name = "METRIC_RULES_INCLUDED_COMPANY", joinColumns = @JoinColumn(name = "RULE_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "COMPANY_ID", referencedColumnName = "id"))
  private List<AfricinvestEntitySummary> includedCompanies;

  @ManyToMany(targetEntity = AfricinvestEntitySummary.class)
  @JoinTable(name = "METRIC_RULES_EXCLUDED_COMPANY", joinColumns = @JoinColumn(name = "RULE_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "COMPANY_ID", referencedColumnName = "id"))
  private List<AfricinvestEntitySummary> excludedCompanies;

  @ElementCollection(fetch = FetchType.LAZY)
  @JoinTable(name = "rule_id_associated_template", joinColumns = @JoinColumn(name = "rule_id"))
  private List<TemplatePeriod> associatedTemplates;

  @Column(columnDefinition = "boolean default false")
  private boolean overrideable;

  @Column(columnDefinition = "boolean default false")
  private boolean replaceable;

  @Column(columnDefinition = "boolean default false")
  private boolean forcedVisibility;

  public MetricRule() {
    this.companyProfiles = new ArrayList<CompanyProfile>();
    this.includedCompanies = new ArrayList<AfricinvestEntitySummary>();
    this.excludedCompanies = new ArrayList<AfricinvestEntitySummary>();
    this.associatedTemplates = new ArrayList<TemplatePeriod>();
  }
}
