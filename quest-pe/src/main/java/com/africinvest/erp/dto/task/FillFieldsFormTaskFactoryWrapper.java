package com.africinvest.erp.dto.task;

import com.africinvest.erp.domain.workflow.ProcessInstanceReachedStep;
import com.africinvest.erp.domain.workflow.TeamMemberInstance;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FillFieldsFormTaskFactoryWrapper {

  private ProcessInstanceReachedStep reachedStep;

  private TeamMemberInstance concernedUser;

  public FillFieldsFormTaskFactoryWrapper(ProcessInstanceReachedStep reachedStep,
      TeamMemberInstance concernedUser) {
    this.reachedStep = reachedStep;
    this.concernedUser = concernedUser;
  }
}
