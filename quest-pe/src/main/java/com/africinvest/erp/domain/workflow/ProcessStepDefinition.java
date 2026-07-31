package com.africinvest.erp.domain.workflow;

import com.africinvest.erp.enumerations.StepTypeEnum;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class
ProcessStepDefinition {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "processStepDefinition_rank")
  private int rank;

  @Column
  private String label;

  @Column
  private String description;

  @Column
  private boolean hasArtifacts;

  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private StepTypeEnum type;

  @ManyToOne
  private ProcessDefinition processDefinition;

  @ManyToMany
  @JoinTable(name = "NEXT_STEPS", joinColumns = @JoinColumn(name = "STEP_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "NEXT_STEP_ID", referencedColumnName = "id"))
  private List<ProcessStepDefinition> nextStepDefinitions;


  @OneToMany(mappedBy = "processStepDefinition")
  private List<ProcessArtifactDefinition> processArtifactDefinitions;

  @OneToOne(mappedBy = "processStepDefinition")
  private ProcessMandatoryFieldsDefinition processMandatoryFieldsDefinition;

  @OneToOne(mappedBy = "processStepDefinition")
  private ProcessChecklistDefinition processChecklistDefinition;

  @ManyToMany
  @JoinTable(name = "STEP_VALIDATORS", joinColumns = @JoinColumn(name = "STEP_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "VALIDATOR_ID", referencedColumnName = "id"))
  private List<TeamMember> validators;

  @Column
  private int requiredValidation;

  @ManyToMany
  @JoinTable(name = "STEP_OBSOLETE_STEP", joinColumns = @JoinColumn(name = "STEP_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "OBSOLETE_STEP_ID", referencedColumnName = "id"))
  private List<ProcessStepDefinition> obsoleteSteps;

  @ManyToMany
  @JoinTable(name = "STEP_OBSOLETE_ARTIFACT", joinColumns = @JoinColumn(name = "STEP_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "OBSOLETE_ARTIFACT_ID", referencedColumnName = "id"))
  private List<ProcessArtifactDefinition> obsoleteArtifacts;

  public ProcessStepDefinition() {
    this.validators = new ArrayList<>();
    this.obsoleteArtifacts = new ArrayList<>();
    this.obsoleteSteps = new ArrayList<>();
    this.nextStepDefinitions = new ArrayList<>();
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    ProcessStepDefinition that = (ProcessStepDefinition) o;
    return id.equals(that.id);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id);
  }


  public void addValidators(TeamMember validator) {
    this.validators.add(validator);
  }

  public void addObsoleteStep(ProcessStepDefinition processStepDefinition) {
    this.obsoleteSteps.add(processStepDefinition);
  }

  public void addObsoleteArtifacts(ProcessArtifactDefinition processArtifactDefinition) {
    this.obsoleteArtifacts.add(processArtifactDefinition);
  }
}
