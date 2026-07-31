package com.africinvest.erp.domain.workflow;

import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.task.ArchivableByUsers;
import com.africinvest.erp.domain.task.Task;
import com.africinvest.erp.domain.userManagement.AIUser;
import java.util.Date;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class UpdateDocumentRequest extends Task implements ArchivableByUsers {

  @Column(name = "active", columnDefinition = "boolean default true")
  private boolean active = true;

  @ManyToOne
  private AIUser requestedBy;

  @ManyToOne
  private Document toBeObsolete;

  @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
  @JoinTable(name = "UPDATE_DOCUMENT_REQUEST_RECENT_VERSION", joinColumns = @JoinColumn(name = "REQUEST_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "DOCUMENT_ID", referencedColumnName = "id"))
  private Set<Document> recentVersionList = new HashSet<>();

  @Column
  private Date validationDate;

  @Column
  private Boolean validated;

  @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
  @JoinTable(name = "UPDATE_DOCUMENT_REQUEST_VALIDATOR", joinColumns = @JoinColumn(name = "REQUEST_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "AIUSER_ID", referencedColumnName = "id"))
  private Set<AIUser> concernedUsers;

  @Column(name = "seen", columnDefinition = "boolean default false")
  private boolean seen = false;

  @ManyToMany(targetEntity = AIUser.class)
  @JoinTable(name = "UpdateDocumentRequest_ArchivedByUsers", joinColumns = @JoinColumn(name = "TASK_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "USER_ID", referencedColumnName = "id"))
  private Set<AIUser> archivedByUsers;

  @ManyToOne(fetch = FetchType.LAZY)
  private ProcessInstanceReachedArtifact processInstanceReachedArtifact;

  public UpdateDocumentRequest() {
    this.setDelegated(false);
  }

  public UpdateDocumentRequest(Date creationDate) {
    this.setCreationDate(creationDate);
    this.setDelegated(false);
  }

  public void addConcernedUser(AIUser concernedUser) {
    this.concernedUsers.add(concernedUser);
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof UpdateDocumentRequest)) {
      return false;
    }
    UpdateDocumentRequest that = (UpdateDocumentRequest) o;
    return Objects.equals(getId(), that.getId());
  }

  @Override
  public int hashCode() {
    return Objects.hash(getId());
  }
}
