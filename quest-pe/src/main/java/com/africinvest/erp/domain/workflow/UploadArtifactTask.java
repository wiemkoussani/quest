package com.africinvest.erp.domain.workflow;

import com.africinvest.erp.domain.task.ArchivableByUsers;
import com.africinvest.erp.domain.task.Task;
import com.africinvest.erp.domain.userManagement.AIUser;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class UploadArtifactTask extends Task implements ArchivableByUsers {

  @Column(name = "active", columnDefinition = "boolean default true")
  private boolean active = true;

  @ManyToOne
  private ProcessInstanceReachedArtifact processInstanceReachedArtifact;

  @OneToOne
  private ProcessArtifactInstanceVersion processArtifactInstanceVersion;

  @OneToMany(mappedBy = "uploadArtifactTask")
  private List<ValidationArtifactTask> validationArtifactTasks;

  @ManyToOne
  private TeamMemberInstance concernedUser;

  @Column(name = "seen", columnDefinition = "boolean default false")
  private boolean seen = false;

  @ManyToOne
  private AIUser delegateUser;

  @ManyToMany(targetEntity = AIUser.class)
  @JoinTable(name = "UploadArtifactTask_ArchivedByUsers", joinColumns = @JoinColumn(name = "TASK_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "USER_ID", referencedColumnName = "id"))
  private List<AIUser> archivedByUsers;

  public UploadArtifactTask() {
    this.setCreationDate(new Date());
    this.validationArtifactTasks = new ArrayList<>();
    this.archivedByUsers = new ArrayList<>();
  }

  public void addValidationArtifactsTasks(ValidationArtifactTask validationArtifactTask) {
    this.validationArtifactTasks.add(validationArtifactTask);
  }

  public void addAllValidationArtifactsTasks(List<ValidationArtifactTask> validationArtifactTask) {
    this.validationArtifactTasks.addAll(validationArtifactTask);
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof UploadArtifactTask)) {
      return false;
    }
    UploadArtifactTask that = (UploadArtifactTask) o;
    return Objects.equals(getId(), that.getId());
  }

  @Override
  public int hashCode() {
    return Objects.hash(getId());
  }

  public AIUser getDelegateUser() {
    return delegateUser;
  }

  public void setDelegateUser(AIUser delegateUser) {
    this.delegateUser = delegateUser;
  }

  public List<AIUser> getArchivedByUsers() {
    return archivedByUsers;
  }

  public void setArchivedByUsers(List<AIUser> archivedByUsers) {
    this.archivedByUsers = archivedByUsers;
  }
}
