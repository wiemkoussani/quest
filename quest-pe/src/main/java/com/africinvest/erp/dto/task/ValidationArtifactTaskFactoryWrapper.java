package com.africinvest.erp.dto.task;

import com.africinvest.erp.domain.workflow.TeamMemberInstance;
import com.africinvest.erp.domain.workflow.UploadArtifactTask;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ValidationArtifactTaskFactoryWrapper {

  private UploadArtifactTask uploadArtifactTask;

  private TeamMemberInstance concernedUser;

  public ValidationArtifactTaskFactoryWrapper(UploadArtifactTask uploadArtifactTask,
      TeamMemberInstance concernedUser) {
    this.uploadArtifactTask = uploadArtifactTask;
    this.concernedUser = concernedUser;
  }
}
