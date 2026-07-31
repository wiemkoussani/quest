package com.africinvest.erp.domain.workflow;

import com.africinvest.erp.domain.userManagement.CompanyProfile;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class WorkflowRule {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private String name;

  @Column(name = "workflowRule_rank")
  private Long rank;

  @ManyToOne
  private CustomWorkflow workflow;

  @ManyToMany(targetEntity = CompanyProfile.class)
  @JoinTable(name = "WORKFLOW_RULE_PROFILE", joinColumns = @JoinColumn(name = "RULE_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "PROFILE_ID", referencedColumnName = "id"))
  private List<CompanyProfile> companyProfiles;

  public WorkflowRule() {
    this.companyProfiles = new ArrayList<>();
  }
}
