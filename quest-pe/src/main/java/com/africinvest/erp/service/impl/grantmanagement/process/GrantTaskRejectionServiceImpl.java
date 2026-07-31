package com.africinvest.erp.service.impl.grantmanagement.process;

import com.africinvest.erp.domain.grantManagement.FtiGrant;
import com.africinvest.erp.domain.grantManagement.GrantProcessStep;
import com.africinvest.erp.domain.grantManagement.UnlockRequestHistory;
import com.africinvest.erp.enumerations.ProcessInstanceStepStateEnum;
import com.africinvest.erp.enumerations.grantmanagement.GrantStatusEnum;
import com.africinvest.erp.enumerations.grantmanagement.UnlockRequestStatusEnum;
import com.africinvest.erp.repository.grantmanagement.GrantProcessStepRepository;
import com.africinvest.erp.repository.grantmanagement.GrantRepository;
import com.africinvest.erp.repository.grantmanagement.GrantTaskRepository;
import com.africinvest.erp.repository.grantmanagement.IUnlockRequestRepository;
import com.africinvest.erp.service.grantmanagement.process.GrantTaskRejectionService;
import com.africinvest.erp.service.grantmanagement.process.GrantTaskValidationService;
import java.util.Calendar;
import java.util.Date;
import java.util.Optional;
import java.util.Set;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class GrantTaskRejectionServiceImpl implements GrantTaskRejectionService {

  private final GrantTaskRepository grantTaskRepository;
  private final GrantTaskValidationService taskValidationService;
  private final GrantProcessStepRepository processStepRepository;
  private final IUnlockRequestRepository unlockRequestRepository;
  private final GrantRepository grantRepository;
  private final GrantProcessLauncher grantProcessLauncher;
  private static final String GRANT_REJECTED_TASK_NOTIFICATION_EMAIL_TEMPLATE = "Grant Rejected Task Notification";

  @Override
  public void rejectProcess(Long taskId) {
    Long stepId = grantTaskRepository.findStepIdByTaskId(taskId);
    GrantProcessStep step = setStepAsRejected(stepId);
    setUnlockRequestHistoryStatusToRejected(stepId);
    taskValidationService.removeRelatedTasks(step);
    grantProcessLauncher.sendTaskEmailNotification(GRANT_REJECTED_TASK_NOTIFICATION_EMAIL_TEMPLATE, step);
  }

  GrantProcessStep setStepAsRejected(Long stepId) {
    GrantProcessStep step = processStepRepository.getReferenceById(stepId);
    step.setProcessStepStateEnum(ProcessInstanceStepStateEnum.REFUSED);
    step.setValidationDate(new Date());
    return processStepRepository.save(step);
  }

  void setUnlockRequestHistoryStatusToRejected(Long stepId) {
    Long unlockRequestId = unlockRequestRepository.findUnlockRequestIdByStepId(stepId);
    Optional<UnlockRequestHistory> unlockRequestHistory = unlockRequestRepository.findById(unlockRequestId);
    if (unlockRequestHistory.isPresent()) {
      UnlockRequestHistory history = unlockRequestHistory.get();
      history.setStatus(UnlockRequestStatusEnum.REJECTED);
      history.setValidationOrRejectionDate(new Date());
      setRejectionDate(unlockRequestId);
      unlockRequestRepository.save(history);
    }
  }

  private void setRejectionDate(Long unlockRequestId) {
    FtiGrant grant = grantRepository.findGrantByUnlockRequestId(unlockRequestId);
    if (grant.getStatus().equals(GrantStatusEnum.DECISION)) {
      Calendar calendar = Calendar.getInstance();
      Date currentDate = calendar.getTime();
      Set<Date> dates = grant.getFirstRequestInitiationDays();
      dates.add(currentDate);
      grant.setFirstRequestInitiationDays(dates);
    } else if (grant.getStatus().equals(GrantStatusEnum.FIRST_UNLOCK_REQUEST)) {
      Calendar calendar = Calendar.getInstance();
      Date currentDate = calendar.getTime();
      Set<Date> dates = grant.getSecondRequestInitiationDays();
      dates.add(currentDate);
      grant.setSecondRequestInitiationDays(dates);
    }
    grantRepository.save(grant);
  }
}
