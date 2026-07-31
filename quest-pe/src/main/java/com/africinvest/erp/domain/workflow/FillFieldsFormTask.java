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
public class FillFieldsFormTask extends Task implements ArchivableByUsers {

  @Column(name = "active", columnDefinition = "boolean default true")
  private boolean active = true;
  @Column(columnDefinition = "boolean default false")
  private boolean fromRejection = false;
  @Column
  private String reasonOfRejection;
  @ManyToOne
  private ProcessInstanceReachedFieldsForm processInstanceFieldsForm;
  @ManyToOne
  private TeamMemberInstance validator;

  @OneToMany(mappedBy = "fieldsFormTask")
  private List<ValidationFieldsFormTask> validationFieldsFormTasks;

  @ManyToOne
  private TeamMemberInstance concernedUser;

  @Column(name = "seen", columnDefinition = "boolean default false")
  private boolean seen = false;

  @ManyToOne
  private AIUser delegateUser;
  @OneToOne
  private TaskFormFields taskFormFields;
  @ManyToMany(targetEntity = AIUser.class)
  @JoinTable(name = "FieldsFormTask_ArchivedByUsers", joinColumns = @JoinColumn(name = "TASK_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "USER_ID", referencedColumnName = "id"))
  private List<AIUser> archivedByUsers;
  @Column
  private Date submissionDate;

  public FillFieldsFormTask() {
    this.setCreationDate(new Date());
    this.validationFieldsFormTasks = new ArrayList<>();
    this.archivedByUsers = new ArrayList<>();
  }


  public void addAllValidationFieldsFormTasks(
      List<ValidationFieldsFormTask> validationFieldsFormTasks) {
    this.validationFieldsFormTasks.addAll(validationFieldsFormTasks);
  }
}
