package com.africinvest.erp.domain.workflow;

import com.africinvest.erp.domain.task.ArchivableByUsers;
import com.africinvest.erp.domain.task.Task;
import com.africinvest.erp.domain.userManagement.AIUser;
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
public class ValidationStepTask extends Task implements ArchivableByUsers {

  @Column(name = "active", columnDefinition = "boolean default true")
  private boolean active = true;

  @ManyToOne
  private ProcessInstanceReachedStep processInstanceReachedStep;

  @ManyToOne
  private TeamMemberInstance validator;

  @Column(name = "seen", columnDefinition = "boolean default false")
  private boolean seen = false;

  @ManyToOne
  private AIUser delegateUser;

  @ManyToMany(targetEntity = AIUser.class)
  @JoinTable(name = "ValidationStepTask_ArchivedByUsers", joinColumns = @JoinColumn(name = "TASK_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "USER_ID", referencedColumnName = "id"))
  private List<AIUser> archivedByUsers;

  @Column
  private Date validationDate;

  public ValidationStepTask() {
    this.setCreationDate(new Date());
    this.archivedByUsers = new ArrayList<>();
  }
}
