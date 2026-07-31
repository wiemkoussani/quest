package com.africinvest.erp.domain.workflow;

import com.africinvest.erp.domain.task.ArchivableByUsers;
import com.africinvest.erp.domain.task.Task;
import com.africinvest.erp.domain.userManagement.AIUser;
import java.util.ArrayList;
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
public class ValidationArtifactTask extends Task implements ArchivableByUsers {

  @Column(name = "active", columnDefinition = "boolean default true")
  private boolean active = true;

  @ManyToOne
  private UploadArtifactTask uploadArtifactTask;

  @ManyToOne
  private TeamMemberInstance concernedUser;

  @Column(name = "seen", columnDefinition = "boolean default false")
  private boolean seen = false;

  @ManyToOne
  private AIUser delegateUser;

  @ManyToMany(targetEntity = AIUser.class)
  @JoinTable(name = "ValidationArtifactTask_ArchivedByUsers", joinColumns = @JoinColumn(name = "TASK_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "USER_ID", referencedColumnName = "id"))
  private List<AIUser> archivedByUsers;

  public ValidationArtifactTask() {
    this.archivedByUsers = new ArrayList<>();
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof ValidationArtifactTask)) {
      return false;
    }
    ValidationArtifactTask that = (ValidationArtifactTask) o;
    return Objects.equals(getId(), that.getId());
  }

  @Override
  public int hashCode() {
    return Objects.hash(getId());
  }
}
