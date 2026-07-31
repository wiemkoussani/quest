package com.africinvest.erp.domain.workflow;

import com.africinvest.erp.enumerations.ProcessInstanceStepStateEnum;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class ProcessInstanceReachedStep {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)

  private Long id;

  @Column
  private Date reachedDate;

  @ManyToOne
  private ProcessStepDefinition processStepDefinition;

  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private ProcessInstanceStepStateEnum state;

  @OneToMany(mappedBy = "processInstanceReachedStep")
  private List<ValidationStepTask> validationStepTasks;

  @OneToMany(mappedBy = "processInstanceReachedStep")
  private List<ProcessInstanceReachedArtifact> processInstanceReachedArtifacts;

  @OneToOne(mappedBy = "processInstanceReachedStep", cascade = CascadeType.PERSIST)
  private ProcessInstanceReachedFieldsForm processInstanceReachedFieldsForm;
  @OneToOne(mappedBy = "processInstanceReachedStep", cascade = CascadeType.PERSIST)
  private ProcessInstanceReachedCheckList processInstanceReachedCheckList;
  @ManyToMany
  @JoinTable(name = "STEP_OBSOLETE_STEPS", joinColumns = @JoinColumn(name = "STEP_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "OBSOLETE_STEP_ID", referencedColumnName = "id"))
  private List<ProcessInstanceReachedStep> obsoleteReachedSteps;
  @ManyToOne
  private ProcessInstance processInstance;

  @Column
  private String reasonOfRejection;

  @Column
  private String comment;

  @OneToMany
  private List<ProcessComment> processCommentList = new ArrayList<>();
  ;

  public ProcessInstanceReachedStep() {
    this.reachedDate = new Date();
    this.state = ProcessInstanceStepStateEnum.PENDING;
    this.processInstanceReachedArtifacts = new ArrayList<>();
    this.validationStepTasks = new ArrayList<>();
    this.obsoleteReachedSteps = new ArrayList<>();
  }

  public void addProcessInstanceReachedArtifact(
      ProcessInstanceReachedArtifact processInstanceReachedArtifact) {
    this.processInstanceReachedArtifacts.add(processInstanceReachedArtifact);
  }


  public void addAllProcessInstanceReachedArtifact(
      List<ProcessInstanceReachedArtifact> processInstanceReachedArtifactList) {
    this.processInstanceReachedArtifacts.addAll(processInstanceReachedArtifactList);
  }

  public void addValidationStepTask(ValidationStepTask validationStepTask) {
    this.validationStepTasks.add(validationStepTask);
  }

  public void addAllValidationStepTask(List<ValidationStepTask> validationStepTaskList) {
    this.validationStepTasks.addAll(validationStepTaskList);
  }

  public void addStepComment(ProcessComment processComment) {
    this.processCommentList.add(processComment);
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof ProcessInstanceReachedStep)) {
      return false;
    }
    ProcessInstanceReachedStep that = (ProcessInstanceReachedStep) o;
    return Objects.equals(getId(), that.getId());
  }

  @Override
  public int hashCode() {
    return Objects.hash(getId());
  }

  public List<ProcessInstanceReachedStep> getObsoleteReachedSteps() {
    return obsoleteReachedSteps;
  }

  public void setObsoleteReachedSteps(List<ProcessInstanceReachedStep> obsoleteReachedSteps) {
    this.obsoleteReachedSteps = obsoleteReachedSteps;
  }

  public ProcessInstanceReachedFieldsForm getProcessInstanceReachedFieldsForm() {
    return processInstanceReachedFieldsForm;
  }

  public void setProcessInstanceReachedFieldsForm(
      ProcessInstanceReachedFieldsForm processInstanceReachedFieldsForm) {
    this.processInstanceReachedFieldsForm = processInstanceReachedFieldsForm;
  }

  public ProcessInstanceReachedCheckList getProcessInstanceReachedCheckList() {
    return processInstanceReachedCheckList;
  }

  public void setProcessInstanceReachedCheckList(
      ProcessInstanceReachedCheckList processInstanceReachedCheckList) {
    this.processInstanceReachedCheckList = processInstanceReachedCheckList;
  }
}
