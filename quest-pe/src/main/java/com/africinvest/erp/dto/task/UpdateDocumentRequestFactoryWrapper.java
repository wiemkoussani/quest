package com.africinvest.erp.dto.task;

import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.ProcessInstanceReachedArtifact;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateDocumentRequestFactoryWrapper {

  private AIUser requestedBy;

  private Document replacedDocument;

  private List<Document> recentList;

  private ProcessInstanceReachedArtifact reachedArtifact;

  public UpdateDocumentRequestFactoryWrapper(AIUser requestedBy, Document replacedDocument,
      List<Document> recentList,
      ProcessInstanceReachedArtifact reachedArtifact) {
    this.requestedBy = requestedBy;
    this.replacedDocument = replacedDocument;
    this.recentList = recentList;
    this.reachedArtifact = reachedArtifact;
  }
}
