package com.africinvest.erp.domain.workflow;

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
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class ProcessChecklistDefinition {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  @Column
  private String label;

  @Column
  private String description;
  @Column
  private boolean isRequired;

  @Column
  private int requiredValidations;

  @OneToOne
  private ChecklistInstance checklistInstance;
  @OneToOne(fetch = FetchType.LAZY)
  private ProcessStepDefinition processStepDefinition;

  @ManyToMany
  @JoinTable(name = "Process_Checklist_Assignees", joinColumns = @JoinColumn(name = "PROCESS_CHECKLIST_ID"), inverseJoinColumns = @JoinColumn(name = "ASSIGNEE_ID"))
  private List<TeamMember> assignees;

  @ManyToMany
  @JoinTable(name = "Process_Checklist_validators", joinColumns = @JoinColumn(name = "PROCESS_CHECKLIST_ID"), inverseJoinColumns = @JoinColumn(name = "VALIDATOR_ID"))
  private List<TeamMember> validators;


  public ProcessChecklistDefinition() {
    assignees = new ArrayList<>();
    validators = new ArrayList<>();
  }
}
