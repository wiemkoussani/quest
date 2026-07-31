package com.africinvest.erp.dto.task;

import com.africinvest.erp.domain.workflow.ChecklistTask;
import com.africinvest.erp.domain.workflow.TeamMemberInstance;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ValidationChecklistTaskFactoryWrapper {

  private ChecklistTask checklistTask;
  private TeamMemberInstance concernedUser;

  public ValidationChecklistTaskFactoryWrapper(ChecklistTask checklistTask,
      TeamMemberInstance concernedUser) {
    this.checklistTask = checklistTask;
    this.concernedUser = concernedUser;
  }
}
