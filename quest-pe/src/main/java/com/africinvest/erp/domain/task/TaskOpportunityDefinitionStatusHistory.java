package com.africinvest.erp.domain.task;

import com.africinvest.erp.enumerations.TaskStatusEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class TaskOpportunityDefinitionStatusHistory extends StatusHistory {

  @ManyToOne(fetch = FetchType.LAZY)
  TaskOpportunityDefinition taskOpportunityDefinition;

  public TaskOpportunityDefinitionStatusHistory(TaskOpportunityDefinition taskOpportunityDefinition, TaskStatusEnum status, String comment) {
    super(status, comment);
    this.taskOpportunityDefinition = taskOpportunityDefinition;
  }
}
