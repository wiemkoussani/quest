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
public class ValidationFieldsFormTask extends Task implements ArchivableByUsers {

  @Column(name = "active", columnDefinition = "boolean default true")
  private boolean active = true;

  @ManyToOne
  private FillFieldsFormTask fieldsFormTask;


  @ManyToOne
  private TeamMemberInstance concernedUser;

  @Column(name = "seen", columnDefinition = "boolean default false")
  private boolean seen = false;

  @ManyToOne
  private AIUser delegateUser;

  @ManyToMany(targetEntity = AIUser.class)
  @JoinTable(name = "ValidationFieldsFormTask_ArchivedByUsers", joinColumns = @JoinColumn(name = "TASK_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "USER_ID", referencedColumnName = "id"))
  private List<AIUser> archivedByUsers;


  @Column
  private Date validationDate;

  public ValidationFieldsFormTask() {
    this.archivedByUsers = new ArrayList<>();
  }
}
