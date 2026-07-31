package com.africinvest.erp.domain.task;

import com.africinvest.erp.domain.dealAndCompanyOpportunity.DealOpportunity;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.enumerations.TaskStatusEnum;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
public class TaskOpportunityDefinition {

  @OneToMany(mappedBy = "taskOpportunityDefinition", cascade = CascadeType.ALL)
  List<TaskOpportunityDefinitionStatusHistory> taskOpportunityDefinitionStatusHistories;
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @OneToOne(fetch = FetchType.LAZY)
  private DealOpportunity dealOpportunity;

  @OneToMany(mappedBy = "taskOpportunityDefinition", cascade = CascadeType.ALL)
  private List<TaskOpportunityDefinitionInstance> opportunityDefinitionInstances;
  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private TaskStatusEnum status;

  @ManyToMany(targetEntity = AIUser.class)
  @JoinTable(
      name = "TaskOpportunityDefinition_UserValidators",
      joinColumns = @JoinColumn(name = "TASK_ID", referencedColumnName = "id"),
      inverseJoinColumns = @JoinColumn(name = "USER_ID", referencedColumnName = "id"))
  private List<AIUser> userValidators;

  @ManyToMany(targetEntity = AIUser.class)
  @JoinTable(
      name = "TaskOpportunityDefinition_EvaluationUsers",
      joinColumns = @JoinColumn(name = "TASK_ID", referencedColumnName = "id"),
      inverseJoinColumns = @JoinColumn(name = "USER_ID", referencedColumnName = "id"))
  private List<AIUser> evaluationUsers;


  public TaskOpportunityDefinition() {
    this.opportunityDefinitionInstances = new ArrayList<>();
    this.evaluationUsers = new ArrayList<>();
    this.userValidators = new ArrayList<>();
    this.taskOpportunityDefinitionStatusHistories = new ArrayList<>();
  }

  public TaskOpportunityDefinition(DealOpportunity dealOpportunity, List<AIUser> userValidators, List<AIUser> userEvaluations) {
    this.opportunityDefinitionInstances = new ArrayList<>();
    this.taskOpportunityDefinitionStatusHistories = new ArrayList<>();
    this.dealOpportunity = dealOpportunity;
    this.userValidators = new ArrayList<>(userValidators);
    this.evaluationUsers = new ArrayList<>(userEvaluations);
    this.status = TaskStatusEnum.NOT_ANSWERED;
  }

  public void addOpportunityDefinitionInstance(TaskOpportunityDefinitionInstance opportunityDefinitionInstance) {
    opportunityDefinitionInstance.setTaskOpportunityDefinition(this);
    this.opportunityDefinitionInstances.add(opportunityDefinitionInstance);
  }
}
