package com.africinvest.erp.domain.task;

import com.africinvest.erp.domain.userManagement.AIUser;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;

@Entity
@Getter
@Setter
public class TaskOpportunityEvaluation extends Task {

  @ManyToOne(fetch = FetchType.LAZY)
  private AIUser concernedUser;

  @ManyToOne(fetch = FetchType.LAZY)
  private TaskOpportunityDefinitionInstance taskOpportunityDefinitionInstance;

  @Column(columnDefinition = "TEXT")
  private String comment;
}
