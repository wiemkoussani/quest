package com.africinvest.erp.domain.workflow;

import com.africinvest.erp.enumerations.WorkflowModificationEnum;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class WorkflowDefinition {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @OneToOne(cascade = CascadeType.REMOVE)
  @JoinColumn(name = "TRANSITION_SNAPSHOT_ID")
  private TransitionSnapshot transitionSnapshot;

  @Deprecated(since = "25 oct 2023, use teamDefinition in CustomWorkflow instead")
  @ManyToOne
  @JoinColumn(name = "TEAM_DEFINITION_ID")
  private TeamDefinition teamDefinition;

  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private WorkflowModificationEnum workflowModification;

  @ManyToOne(cascade = CascadeType.REMOVE)
  @JoinColumn(name = "STATUS_GROUP_ID")
  private StatusGroup statusGroup;

  @Column
  private Date workflowModificationDate;

  @ManyToOne
  @JoinColumn(name = "COINV_FORK_STATUS_ID")
  private Status coInvForkStatus;

  @ManyToOne
  @JoinColumn(name = "CUSTOM_WORKFLOW_ID")
  private CustomWorkflow customWorkflow;

  @Column
  private String version;

  @ManyToMany(fetch = FetchType.LAZY)
  @JoinTable(name = "WorkflowDefinition_FollowOnEnableStatus", joinColumns = @JoinColumn(name = "WORKFLOWDEFINITION_ID"), inverseJoinColumns = @JoinColumn(name = "STATUS_ID"))
  private List<Status> followOnEnableStatus;

  @ManyToMany(fetch = FetchType.LAZY)
  @JoinTable(name = "WorkflowDefinition_FollowOnApprovalStatus", joinColumns = @JoinColumn(name = "WORKFLOWDEFINITION_ID"), inverseJoinColumns = @JoinColumn(name = "STATUS_ID"))
  private List<Status> followOnApprovalStatus;

  @ManyToOne
  private CustomWorkflow followOnCustomWorkflow;

  @ManyToMany
  @JoinTable(name = "WorkflowDefinition_Cashflow_Status", joinColumns = @JoinColumn(name = "WORKFLOWDEF_ID"), inverseJoinColumns = @JoinColumn(name = "STATUS_ID"))
  private List<Status> cashflowStatusList;
  @Column
  private boolean auditField = false;

  @Column
  private Boolean obsolete = false;

  public WorkflowDefinition() {
    this.cashflowStatusList = new ArrayList<>();
    this.followOnEnableStatus = new ArrayList<>();
    this.followOnApprovalStatus = new ArrayList<>();
  }

  public WorkflowDefinition(
      CustomWorkflow customWorkflow,
      TransitionSnapshot transitionSnapshot,
      TeamDefinition teamDefinition,
      WorkflowModificationEnum workflowModification,
      StatusGroup statusGroup,
      Status coInvForkStatus,
      List<Status> cashflowStatusList,
      List<Status> followOnEnableStatus,
      List<Status> followOnApprovalStatus,
      CustomWorkflow followOnCustomWorkflow,
      boolean isObsolete
  ) {
    this.transitionSnapshot = transitionSnapshot;
    this.teamDefinition = teamDefinition;
    this.workflowModification = workflowModification;
    this.statusGroup = statusGroup;
    this.coInvForkStatus = coInvForkStatus;
    this.workflowModificationDate = new Date();
    this.customWorkflow = customWorkflow;
    this.cashflowStatusList = cashflowStatusList;
    this.followOnEnableStatus = followOnEnableStatus;
    this.followOnApprovalStatus = followOnApprovalStatus;
    this.followOnCustomWorkflow = followOnCustomWorkflow;
    this.obsolete = isObsolete;
  }
}
