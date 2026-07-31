package com.africinvest.erp.service.impl.grantmanagement.process;

import com.africinvest.erp.converters.mappers.grantmanagement.GrantTaskMapper;
import com.africinvest.erp.domain.grantManagement.*;
import com.africinvest.erp.dto.grantmanagement.GrantTaskDto;
import com.africinvest.erp.enumerations.ProcessInstanceStepStateEnum;
import com.africinvest.erp.enumerations.grantmanagement.DocumentValidationEnum;
import com.africinvest.erp.repository.grantmanagement.DocumentsValidationRepository;
import com.africinvest.erp.repository.grantmanagement.GrantRepository;
import com.africinvest.erp.repository.grantmanagement.GrantTaskRepository;
import com.africinvest.erp.repository.grantmanagement.IUnlockRequestRepository;
import com.africinvest.erp.service.grantmanagement.process.GrantTaskRejectionService;
import com.africinvest.erp.service.grantmanagement.process.GrantTaskValidationService;
import com.africinvest.erp.service.grantmanagement.process.IDocumentsValidationService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class DocumentValidationServiceImpl implements IDocumentsValidationService {

  private final GrantTaskMapper grantTaskMapper;
  private final DocumentsValidationRepository documentsValidationRepository;
  private final GrantProcessLauncher grantProcessLauncher;
  private final GrantRepository grantRepository;
  private final GrantTaskRepository grantTaskRepository;
  private final GrantTaskValidationService taskValidationService;
  private final IUnlockRequestRepository iUnlockRequestRepository;
  private final GrantTaskRejectionService taskRejectionService;


  @Override
  public GrantTaskDto saveDocumentsValidation(GrantTaskDto grantTaskDto, Long stepId, String comment, String rejectionReason) {
    GrantTask grantTask = grantTaskRepository.getReferenceById(grantTaskDto.getId());
    GrantTask newGrantTask = grantTaskMapper.grantTaskDtoToGrantTask(grantTaskDto);
    List<DocumentValidation> documentValidations = newGrantTask.getDocumentValidation();
    documentsValidationRepository.deleteAll();
    documentValidations = documentsValidationRepository.saveAll(documentValidations);
    grantTask.setDocumentValidation(documentValidations);
    grantTaskRepository.save(grantTask);
    taskValidationService.saveStepInfo(stepId, comment, rejectionReason);
    Long taskId = grantTask.getId();
    stepDecision(taskId, documentValidations, stepId);

    return null;
  }

  private void stepDecision(Long taskId, List<DocumentValidation> documentValidations, Long stepId) {
    List<DocumentValidationEnum> validationStatus = documentValidations.stream().map(DocumentValidation::getValidationStatus
    ).toList();
    checkValidation(validationStatus, taskId, stepId);
  }

  private void checkValidation(List<DocumentValidationEnum> validationStatus, Long taskId, Long stepId) {
    boolean hasRejected = validationStatus.stream()
        .anyMatch(status -> status == DocumentValidationEnum.REJECTED);
    GrantProcessStep finishedStep = taskValidationService.getStepById(stepId);
    if (hasRejected) {
      taskRejectionService.rejectProcess(taskId);
      //reinitialize process
    } else {
      boolean allValidated = validationStatus.stream()
          .allMatch(status -> status == DocumentValidationEnum.VALIDATED);

      if (allValidated) {
        FtiGrant ftiGrant = grantRepository.findGrantFromTaskId(taskId).get(0);
        UnlockRequestHistory unlockRequestHistory = null;
        List<UnlockRequestHistory> unlockRequestHistories = iUnlockRequestRepository.findUnlockRequestByTaskId(taskId);
        if (!unlockRequestHistories.isEmpty()) {
          unlockRequestHistory = unlockRequestHistories.get(0);
        }
        grantProcessLauncher.launchThirdStep(ftiGrant, unlockRequestHistory);
        taskValidationService.saveStepState(ProcessInstanceStepStateEnum.FINISHED, finishedStep);
        taskValidationService.validRelatedTasks(finishedStep);
      }
    }
  }


}
