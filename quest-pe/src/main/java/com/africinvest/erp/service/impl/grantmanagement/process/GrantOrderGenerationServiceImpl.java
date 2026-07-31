package com.africinvest.erp.service.impl.grantmanagement.process;

import com.africinvest.erp.domain.grantManagement.FtiGrant;
import com.africinvest.erp.domain.grantManagement.GrantProcessStep;
import com.africinvest.erp.domain.grantManagement.UnlockRequestHistory;
import com.africinvest.erp.dto.grantmanagement.GrantTaskDto;
import com.africinvest.erp.enumerations.ProcessInstanceStepStateEnum;
import com.africinvest.erp.repository.grantmanagement.GrantRepository;
import com.africinvest.erp.repository.grantmanagement.IUnlockRequestRepository;
import com.africinvest.erp.service.grantmanagement.IGrantOrderGenerationService;
import com.africinvest.erp.service.grantmanagement.process.GrantTaskValidationService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@AllArgsConstructor
public class GrantOrderGenerationServiceImpl implements IGrantOrderGenerationService {

  private final GrantProcessLauncher grantProcessLauncher;
  private final GrantRepository grantRepository;
  private final GrantTaskValidationService grantTaskValidationService;
  private final IUnlockRequestRepository unlockRequestRepository;

  @Override
  public GrantTaskDto saveGrantOrderGeneration(GrantTaskDto grantTaskDto, Long stepId) {
    GrantProcessStep finishedStep = grantTaskValidationService.getStepById(stepId);
    Long taskId = grantTaskDto.getId();
    FtiGrant ftiGrant = grantRepository.findGrantFromTaskId(taskId).get(0);
    Long unlockRequestHistoryId = unlockRequestRepository.findUnlockRequestIdByStepId(stepId);
    Optional<UnlockRequestHistory> unlockRequestHistory = unlockRequestRepository.findById(unlockRequestHistoryId);
    unlockRequestHistory.ifPresent(requestHistory -> grantProcessLauncher.launchSixthStep(ftiGrant, requestHistory));
    grantTaskValidationService.saveStepState(ProcessInstanceStepStateEnum.FINISHED, finishedStep);
    grantTaskValidationService.validRelatedTasks(finishedStep);
    return grantTaskDto;
  }

}
