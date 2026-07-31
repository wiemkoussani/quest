package com.africinvest.erp.domain.deliverable;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.userManagement.CompanyProfile;
import java.util.HashSet;
import java.util.Set;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class TemplateRule {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "templateRule_rank")
  private int rank;

  @ManyToMany
  private Set<Company> companies = new HashSet<>();

  @ManyToMany
  private Set<CompanyProfile> companyProfiles = new HashSet<>();

  @ManyToMany
  private Set<Template> templates = new HashSet<>();

  @ManyToMany
  private Set<TemplateGroup> templateGroups = new HashSet<>();

  @ManyToOne
  private Parameter categoryParam;
}
