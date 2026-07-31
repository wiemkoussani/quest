package com.africinvest.erp.domain.deal;

import com.africinvest.erp.domain.workflow.WorkflowDefinition;
import com.africinvest.erp.domain.workflow.WorkflowInstance;
import com.africinvest.utils.annotations.FollowsRule;
import com.africinvest.utils.annotations.RuleEntity;
import com.africinvest.utils.annotations.RuleField;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@RuleEntity(show = false)
@Entity
@Audited
@Getter
@Setter
public class DynamicLifeCycle {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @OneToOne
  @JoinColumn(name = "DEAL_ID")
  private Deal deal;

  @ManyToOne
  @JoinColumn(name = "WORKFLOW_DEFINITION_ID")
  private WorkflowDefinition workflowDefinition;


  @RuleField(operators = {"none"})
  @FollowsRule
  @OneToOne
  @JoinColumn(name = "WORKFLOW_INSTANCE_ID")
  private WorkflowInstance workflowInstance;
}
