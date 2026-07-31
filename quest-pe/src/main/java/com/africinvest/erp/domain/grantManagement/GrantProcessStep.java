package com.africinvest.erp.domain.grantManagement;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.enumerations.ProcessInstanceStepStateEnum;
import com.africinvest.erp.enumerations.grantmanagement.GrantProcessStepNameEnum;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;
import java.util.Date;
import java.util.List;

@Entity
@Getter
@Setter
public class GrantProcessStep {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private GrantProcessStepNameEnum name;

  private ProcessInstanceStepStateEnum processStepStateEnum;

  @Column(columnDefinition = "TEXT")
  private String comment;

  @Column(columnDefinition = "TEXT")
  private String reasonOfRejection;

  @ManyToOne
  private AIUser rejectedBy;

  @OneToMany
  private List<GrantTask> tasks;

  @ManyToOne
  private UnlockRequestHistory unlockRequestHistory;

  private Date validationDate;

}
