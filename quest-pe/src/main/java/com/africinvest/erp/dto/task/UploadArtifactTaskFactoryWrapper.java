package com.africinvest.erp.dto.task;

import com.africinvest.erp.domain.workflow.ProcessInstanceReachedArtifact;
import com.africinvest.erp.domain.workflow.TeamMemberInstance;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UploadArtifactTaskFactoryWrapper {

  private ProcessInstanceReachedArtifact reachedArtifact;

  private TeamMemberInstance concernedUser;

  public UploadArtifactTaskFactoryWrapper(ProcessInstanceReachedArtifact reachedArtifact,
      TeamMemberInstance concernedUser) {
    this.reachedArtifact = reachedArtifact;
    this.concernedUser = concernedUser;
  }
}
