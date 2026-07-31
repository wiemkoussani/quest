package com.africinvest.erp.domain.task;

import com.africinvest.erp.enumerations.TaskStatusEnum;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Entity
@Getter
@Setter
public class TaskOpportunityDefinitionInstance {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "taskOpportunityDefinition_id")
  private TaskOpportunityDefinition taskOpportunityDefinition;

  @OneToMany(mappedBy = "taskOpportunityDefinitionInstance", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<TaskOpportunityEvaluation> taskOpportunityEvaluations;

  @OneToMany(mappedBy = "taskOpportunityDefinitionInstance", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<TaskOpportunityValidation> taskOpportunityValidations;

  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private TaskStatusEnum status;

  @Column
  private Date creationDate;

  private String companyName;

  private String fundName;

  private String uniqueIdentifier;


  public TaskOpportunityDefinitionInstance() {
    this.taskOpportunityEvaluations = new ArrayList<>();
    this.taskOpportunityValidations = new ArrayList<>();
    this.status = TaskStatusEnum.NOT_ANSWERED;
    this.creationDate = new Date();
  }

  public void addTaskOpportunityEvaluations(List<TaskOpportunityEvaluation> taskOpportunityEvaluations) {
    for (TaskOpportunityEvaluation taskOpportunityEvaluation : taskOpportunityEvaluations) {
      taskOpportunityEvaluation.setTaskOpportunityDefinitionInstance(this);
      this.taskOpportunityEvaluations.add(taskOpportunityEvaluation);
    }
  }

  public void addTaskOpportunityValidations(List<TaskOpportunityValidation> taskOpportunityValidations) {
    for (TaskOpportunityValidation taskOpportunityValidation : taskOpportunityValidations) {
      taskOpportunityValidation.setTaskOpportunityDefinitionInstance(this);
      this.taskOpportunityValidations.add(taskOpportunityValidation);
    }
  }
}
