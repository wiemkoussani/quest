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
public class ChecklistTask extends Task implements ArchivableByUsers {

  @Column(name = "active", columnDefinition = "boolean default true")
  private boolean active = true;

  @ManyToOne
  private ProcessInstanceReachedCheckList processInstanceReachedCheckList;

  @ManyToOne
  private TeamMemberInstance concernedUser;

  @Column(name = "seen", columnDefinition = "boolean default false")
  private boolean seen = false;

  @Column
  private Boolean fromRejection = false;
  @Column
  private String reasonOfRejection;


  @ManyToOne
  private AIUser delegateUser;

  @OneToOne
  private ChecklistData checklistData;

  @OneToOne
  private ChecklistData savedChecklistData;

  @OneToMany(mappedBy = "checklistTask")
  private List<ValidationChecklistTask> validationChecklistTasks;

  @ManyToMany(targetEntity = AIUser.class)
  @JoinTable(name = "Checklist_ArchivedByUsers", joinColumns = @JoinColumn(name = "TASK_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "USER_ID", referencedColumnName = "id"))
  private List<AIUser> archivedByUsers;

  private Integer validationRequired;
  @Column
  private Date submissionDate;

  public ChecklistTask() {
    this.setCreationDate(new Date());
    this.archivedByUsers = new ArrayList<>();
  }

  public void addAllValidationFieldsFormTasks(
      List<ValidationChecklistTask> validationChecklistTasks) {
    validationChecklistTasks.addAll(validationChecklistTasks);
  }
}
