package com.africinvest.erp.service.impl.grantmanagement.process;

import com.africinvest.erp.domain.grantManagement.FtiGrant;
import com.africinvest.erp.domain.grantManagement.GrantProcessStep;
import com.africinvest.erp.enumerations.ProcessInstanceStepStateEnum;
import com.africinvest.erp.enumerations.TaskStatusEnum;
import com.africinvest.erp.enumerations.grantmanagement.GrantStatusEnum;
import com.africinvest.erp.repository.grantmanagement.GrantProcessStepRepository;
import com.africinvest.erp.repository.grantmanagement.GrantRepository;
import com.africinvest.erp.repository.grantmanagement.GrantTaskRepository;
import com.africinvest.erp.service.grantmanagement.process.GrantTaskValidationService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Calendar;
import java.util.Date;
import java.util.Optional;
import java.util.Set;

@Service
@AllArgsConstructor
public class GrantTaskValidationServiceImpl implements GrantTaskValidationService {

  private final GrantProcessStepRepository grantProcessStepRepository;
  private final GrantTaskRepository grantTaskRepository;
  private final GrantRepository grantRepository;

  public void saveStepInfo(Long stepId, String comment, String rejectionReason) {
    GrantProcessStep step = grantProcessStepRepository.getReferenceById(stepId);
    step.setComment(comment);
    step.setReasonOfRejection(rejectionReason);
    step.setValidationDate(new Date());
    grantProcessStepRepository.save(step);
  }

  public void removeRelatedTasks(GrantProcessStep step) {
    grantTaskRepository.deleteAll(step.getTasks());
  }

  public void validRelatedTasks(GrantProcessStep step) {
    step.getTasks().forEach(grantTask -> grantTask.setStatus(TaskStatusEnum.VALIDATED));
    grantTaskRepository.saveAll(step.getTasks());
  }

  public GrantProcessStep getStepById(Long stepId) {
    return grantProcessStepRepository.getReferenceById(stepId);
  }

  @Override
  public void setUnlockRequestAsFinished(Long grantId) {
    FtiGrant ftiGrant = grantRepository.findById(grantId).get();
    Calendar calendar = Calendar.getInstance();
    Date currentDate = calendar.getTime();
    Set<Date> dates = ftiGrant.getFinishDays();
    dates.add(currentDate);
    ftiGrant.setFinishDays(dates);
    setGrantStatus(ftiGrant);
    grantRepository.save(ftiGrant);
  }

  public void saveStepState(ProcessInstanceStepStateEnum stepStateEnum, GrantProcessStep step) {
    Optional<GrantProcessStep> existingFinishedStep = grantProcessStepRepository.findById(step.getId());
    if (existingFinishedStep.isPresent()) {
      step.setValidationDate(new Date());
      step.setProcessStepStateEnum(stepStateEnum);
    }
  }

  private void setGrantStatus(FtiGrant grant) {
    GrantStatusEnum oldStatus = grant.getStatus();
    if (oldStatus.equals(GrantStatusEnum.DECISION)) {
      grant.setStatus(GrantStatusEnum.FIRST_UNLOCK_REQUEST);
    }
    if (oldStatus.equals(GrantStatusEnum.FIRST_UNLOCK_REQUEST)) {
      grant.setStatus(GrantStatusEnum.SECOND_UNLOCK_REQUEST);
    }
  }
}
