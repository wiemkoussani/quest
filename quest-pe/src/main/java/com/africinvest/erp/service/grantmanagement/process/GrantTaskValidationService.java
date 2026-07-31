package com.africinvest.erp.service.grantmanagement.process;

import com.africinvest.erp.domain.grantManagement.GrantProcessStep;
import com.africinvest.erp.enumerations.ProcessInstanceStepStateEnum;

public interface GrantTaskValidationService {
  void saveStepInfo(Long stepId, String comment, String rejectionReason);

  void removeRelatedTasks(GrantProcessStep finishedStep);

  void validRelatedTasks(GrantProcessStep step);

  GrantProcessStep getStepById(Long stepId);


  void saveStepState(ProcessInstanceStepStateEnum processInstanceStepStateEnum, GrantProcessStep finishedStep);

  void setUnlockRequestAsFinished(Long taskId);
}
