package com.africinvest.erp.domain.workflow;

import com.africinvest.erp.enumerations.ProcessInstanceArtifactStateEnum;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.BatchSize;
import org.hibernate.envers.AuditJoinTable;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class ProcessInstanceReachedArtifact {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)

  private Long id;

  @ManyToOne
  private ProcessArtifactDefinition processArtifactDefinition;

  @ManyToOne
  private ProcessInstanceReachedStep processInstanceReachedStep;

  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private ProcessInstanceArtifactStateEnum state;

  @OneToMany(mappedBy = "processInstanceReachedArtifact")
  private List<UploadArtifactTask> uploadArtifactTasks;

  @OneToMany(mappedBy = "processInstanceReachedArtifact")
  private List<UpdateDocumentRequest> updateDocumentRequests;

  @OneToMany
  @BatchSize(size = 10)
  @AuditJoinTable(name = "ReachedArtifact_ProcessArtifactVersion")
  private List<ProcessArtifactInstanceVersion> validatedVersions;

  @OneToMany
  private List<ProcessComment> processCommentList = new ArrayList<>();

  public ProcessInstanceReachedArtifact() {
    this.state = ProcessInstanceArtifactStateEnum.PENDING;
    this.uploadArtifactTasks = new ArrayList<>();
    this.validatedVersions = new ArrayList<>();
    this.updateDocumentRequests = new ArrayList<>();
  }

  public void addUploadArtifactTask(UploadArtifactTask uploadArtifactTask) {
    this.uploadArtifactTasks.add(uploadArtifactTask);
  }

  public void addAllUploadArtifactTask(List<UploadArtifactTask> uploadArtifactTaskList) {
    this.uploadArtifactTasks.addAll(uploadArtifactTaskList);
  }

  public void addValidatedVersions(ProcessArtifactInstanceVersion validatedVersion) {
    this.validatedVersions.add(validatedVersion);
  }

  public void addArtifactComment(ProcessComment processComment) {
    this.processCommentList.add(processComment);
  }

  public void addUpdateDocumentRequest(UpdateDocumentRequest updateDocumentRequest) {
    this.updateDocumentRequests.add(updateDocumentRequest);
    updateDocumentRequest.setProcessInstanceReachedArtifact(this);
  }

  public void removeUpdateDocumentRequest(UpdateDocumentRequest updateDocumentRequest) {
    this.updateDocumentRequests.remove(updateDocumentRequest);
    updateDocumentRequest.setProcessInstanceReachedArtifact(null);
  }

  public void removeUpdateDocumentRequestList(
      List<UpdateDocumentRequest> updateDocumentRequestList) {
    updateDocumentRequestList.forEach(this::removeUpdateDocumentRequest);
  }
}
