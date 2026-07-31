package com.africinvest.erp.domain.workflow;

import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class ProcessDefinition {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)

  private Long id;

  @Column
  private String name;

  @Column
  private String description;

  @Column(name = "active", columnDefinition = "boolean default true")
  private boolean active = true;

  @OneToMany(fetch = FetchType.LAZY, mappedBy = "processDefinition")
  private List<ProcessStepDefinition> steps;

  @OneToMany
  private List<ProcessDefinition> previousVersions;

  @ManyToOne
  private CustomWorkflow workflow;
  @Column
  private boolean auditField = false;

  public ProcessDefinition() {

    this.steps = new ArrayList<>();
    this.previousVersions = new ArrayList<>();
  }

  public void addStep(ProcessStepDefinition processStepDefinition) {
    this.steps.add(processStepDefinition);
  }

  public ProcessStepDefinition getFirstStep() {
    ProcessStepDefinition result = null;
    for (ProcessStepDefinition processStepDefinition : this.steps) {
      if (processStepDefinition.getRank() == 1) {
        result = processStepDefinition;
      }
    }
    return result;
  }

  public void addPreviousVersions(ProcessDefinition previousVersions) {
    this.previousVersions.add(previousVersions);
  }
}
