package com.africinvest.erp.service.impl.grantmanagement.process;

import com.africinvest.erp.converters.mappers.grantmanagement.GrantTaskMapper;
import com.africinvest.erp.domain.grantManagement.FtiGrant;
import com.africinvest.erp.domain.grantManagement.GrantProcessStep;
import com.africinvest.erp.domain.grantManagement.GrantTask;
import com.africinvest.erp.domain.grantManagement.UnlockRequestHistory;
import com.africinvest.erp.dto.grantmanagement.GrantTaskDto;
import com.africinvest.erp.enumerations.ProcessInstanceStepStateEnum;
import com.africinvest.erp.enumerations.TaskStatusEnum;
import com.africinvest.erp.enumerations.grantmanagement.GrantProcessStepNameEnum;
import com.africinvest.erp.enumerations.grantmanagement.UnlockRequestStatusEnum;
import com.africinvest.erp.repository.grantmanagement.GrantProcessStepRepository;
import com.africinvest.erp.repository.grantmanagement.GrantRepository;
import com.africinvest.erp.repository.grantmanagement.GrantTaskRepository;
import com.africinvest.erp.repository.grantmanagement.IUnlockRequestRepository;
import com.africinvest.erp.service.edm.IEdmService;
import com.africinvest.erp.service.grantmanagement.process.GrantTaskRejectionService;
import com.africinvest.erp.service.grantmanagement.process.GrantTaskValidationService;
import com.africinvest.erp.service.grantmanagement.process.IGrantStepValidationService;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class GrantStepValidationServiceImpl implements IGrantStepValidationService {

  private final GrantTaskMapper grantTaskMapper;
  private final GrantProcessLauncher grantProcessLauncher;
  private final GrantRepository grantRepository;
  private final GrantTaskRepository grantTaskRepository;
  private final GrantTaskValidationService taskValidationService;
  private final GrantProcessStepRepository grantProcessStepRepository;
  private final GrantTaskRejectionService taskRejectionService;
  private final IUnlockRequestRepository unlockRequestRepository;
  private final IEdmService edmService;

  @Override
  public GrantTaskDto saveGrantStepValidation(GrantTaskDto grantTaskDto, Long stepId, String comment, String rejectionReason) {
    GrantTask grantTask = grantTaskRepository.getReferenceById(grantTaskDto.getId());
    if (grantTask != null && grantTask.getStatus().equals(TaskStatusEnum.NOT_ANSWERED)) {
      GrantTask newGrantTask = grantTaskMapper.grantTaskDtoToGrantTask(grantTaskDto);
      Boolean valid = newGrantTask.getValidation();
      grantTask.setValidation(valid);
      grantTaskRepository.save(grantTask);
      taskValidationService.saveStepInfo(stepId, comment, rejectionReason);
      stepDecision(valid, grantTask.getId(), stepId);
    }
    return null;
  }

  @Override
  public GrantTaskDto validateUploadDocumentTask(String requestStatus, Long grantId, Long taskId, Long stepId, List<Long> documentId) {
    edmService.saveGrantRequestDocuments(grantId, documentId, requestStatus);
    stepDecision(true, taskId, stepId);
    return null;
  }


  private void stepDecision(boolean valid, Long taskId, Long stepId) {
    GrantProcessStep finishedStep = taskValidationService.getStepById(stepId);

    if (!valid) {
      taskRejectionService.rejectProcess(taskId);
    } else {
      processNextStep(taskId, finishedStep);
    }

  }

  private void processNextStep(Long taskId, GrantProcessStep finishedStep) {
    GrantProcessStepNameEnum stepName = getStepNameById(finishedStep.getId());

    switch (stepName) {
      case UPLOAD_DOCUMENT:
      case DATA_VERIFICATION:
      case FOLDER_VERIFICATION_FINANCIAL_DIRECTION:
      case TRANSFER_ORDER_VALIDATION:
        this.launchNextStep(taskId, finishedStep, stepName);
        break;

      default:
        break;
    }
  }

  private GrantProcessStepNameEnum getStepNameById(Long stepId) {
    return grantProcessStepRepository.getReferenceById(stepId).getName();
  }

  private void launchNextStep(Long taskId, GrantProcessStep finishedStep, GrantProcessStepNameEnum stepName) {
    FtiGrant ftiGrant = grantRepository.findGrantFromTaskId(taskId).get(0);
    List<UnlockRequestHistory> unlockRequestHistories = unlockRequestRepository.findUnlockRequestByTaskId(taskId);
    UnlockRequestHistory unlockRequestHistory = unlockRequestHistories.get(0);

    switch (stepName) {
      case UPLOAD_DOCUMENT:
        grantProcessLauncher.launchThirdStep(ftiGrant, unlockRequestHistory);
        break;

      case DATA_VERIFICATION:
        grantProcessLauncher.launchFourthStep(ftiGrant, unlockRequestHistory);
        break;

      case FOLDER_VERIFICATION_FINANCIAL_DIRECTION:
        grantProcessLauncher.launchFifthStep(ftiGrant, unlockRequestHistory);
        break;

      case TRANSFER_ORDER_VALIDATION:
        grantProcessLauncher.launchSeventhStep(ftiGrant, unlockRequestHistory);
        finishProcess(taskId);
        break;
      default: {
        System.out.println("Unexpected next step name !");
        break;
      }
    }
    taskValidationService.saveStepState(ProcessInstanceStepStateEnum.FINISHED, finishedStep);
    taskValidationService.validRelatedTasks(finishedStep);
  }

  public void setUnlockRequestHistoryStatusToFinished(Long stepId) {
    Long unlockRequestId = unlockRequestRepository.findUnlockRequestIdByStepId(stepId);
    Optional<UnlockRequestHistory> unlockRequestHistory = unlockRequestRepository.findById(unlockRequestId);
    if (unlockRequestHistory.isPresent()) {
      UnlockRequestHistory history = unlockRequestHistory.get();
      history.setStatus(UnlockRequestStatusEnum.FINISHED);
      history.setValidationOrRejectionDate(new Date());
      unlockRequestRepository.save(history);
    }
  }

  public void finishProcess(Long taskId) {
    Long stepId = grantTaskRepository.findStepIdByTaskId(taskId);
    setUnlockRequestHistoryStatusToFinished(stepId);
  }

}
