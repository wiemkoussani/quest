package com.africinvest.erp.views;

import com.africinvest.erp.domain.deal.DynamicLifeCycle;
import com.africinvest.erp.domain.workflow.CustomWorkflow;
import com.africinvest.erp.domain.workflow.Status;
import com.africinvest.erp.domain.workflow.WorkflowDefinition;
import com.africinvest.erp.domain.workflow.WorkflowInstance;
import com.africinvest.erp.enumerations.WorkflowModificationEnum;
import com.blazebit.persistence.view.EntityView;
import com.blazebit.persistence.view.IdMapping;
import java.util.Date;

@EntityView(DynamicLifeCycle.class)
public interface DynamicLifeCycleView {

  @IdMapping
  Long getId();

  WorkflowDefinitionView getWorkflowDefinition();

  WorkflowInstanceView getWorkflowInstance();

  @EntityView(WorkflowDefinition.class)
  public interface WorkflowDefinitionView {

    @IdMapping
    Long getId();

    WorkflowModificationEnum getWorkflowModification();

    Date getWorkflowModificationDate();

    String getVersion();

    boolean isAuditField();

    Boolean isObsolete();

    CustomWorkflowView getCustomWorkflow();
  }

  @EntityView(CustomWorkflow.class)
  public interface CustomWorkflowView {

    Long getId();
  }

  @EntityView(WorkflowInstance.class)
  public interface WorkflowInstanceView {

    @IdMapping
    Long getId();

    Status getCurrentStatus();
  }
}
