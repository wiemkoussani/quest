package com.africinvest.erp.domain.workflow;

import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

import jakarta.persistence.*;
import java.util.Set;

@Entity
@Audited
@Getter
@Setter
public class CustomWorkflow {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private String name;

  @Column
  private String description;

  @OneToOne(cascade = {CascadeType.REMOVE})
  private TeamDefinition teamDefinition;

  @OneToMany(fetch = FetchType.LAZY, cascade = CascadeType.REMOVE, mappedBy = "customWorkflow")
  private Set<WorkflowDefinition> workflowDefinitions;

  @Column(name = "active", columnDefinition = "boolean default true")
  private boolean active = true;

  public WorkflowDefinition getLatestWorkflowDefinition() {
    return workflowDefinitions.stream().max((o1, o2) -> Math.toIntExact(o1.getId() - o2.getId())).get();
  }
}
