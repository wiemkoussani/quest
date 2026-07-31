package com.africinvest.erp.dto.task;

import com.africinvest.erp.domain.workflow.FillFieldsFormTask;
import com.africinvest.erp.domain.workflow.TeamMemberInstance;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ValidationFieldsFormTaskFactoryWrapper {

  private FillFieldsFormTask fillFieldsFormTask;
  private TeamMemberInstance concernedUser;

  public ValidationFieldsFormTaskFactoryWrapper(FillFieldsFormTask fillFieldsFormTask,
      TeamMemberInstance concernedUser) {
    this.fillFieldsFormTask = fillFieldsFormTask;
    this.concernedUser = concernedUser;
  }
}
