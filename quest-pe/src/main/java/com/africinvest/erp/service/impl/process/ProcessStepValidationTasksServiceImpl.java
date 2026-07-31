package com.africinvest.erp.service.impl.process;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.ProcessTasksMapper;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.ProcessInstanceReachedStep;
import com.africinvest.erp.domain.workflow.ValidationStepTask;
import com.africinvest.erp.dto.task.ValidationStepTaskBodyDto;
import com.africinvest.erp.dto.task.ValidationStepTaskDto;
import com.africinvest.erp.dto.task.ValidationStepTaskResponseDto;
import com.africinvest.erp.enumerations.TaskStatusEnum;
import com.africinvest.erp.repository.task.ChecklistTaskRepository;
import com.africinvest.erp.repository.task.FillFieldsFormTaskRepository;
import com.africinvest.erp.repository.task.ValidationChecklistTaskRepository;
import com.africinvest.erp.repository.task.ValidationStepTaskRepository;
import com.africinvest.erp.repository.workflow.UpdateDocumentRequestRepository;
import com.africinvest.erp.repository.workflow.UploadArtifactTaskRepository;
import com.africinvest.erp.repository.workflow.ValidationArtifactTaskRepository;
import com.africinvest.erp.repository.workflow.ValidationFieldsFormTaskRepository;
import com.africinvest.erp.service.process.IProcessStepValidationTasksService;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProcessStepValidationTasksServiceImpl implements IProcessStepValidationTasksService {

  private final SessionBean sessionBean;
  private final ProcessTasksMapper processTasksMapper;

  private final UploadArtifactTaskRepository uploadArtifactTaskRepository;
  private final ValidationStepTaskRepository validationStepTaskRepository;
  private final FillFieldsFormTaskRepository fillFieldsFormTaskRepository;
  private final ChecklistTaskRepository checklistTaskRepository;
  private final ValidationFieldsFormTaskRepository validationFieldsFormTaskRepository;
  private final ValidationChecklistTaskRepository validationChecklistTaskRepository;
  private final ValidationArtifactTaskRepository validationArtifactTaskRepository;
  private final UpdateDocumentRequestRepository updateDocumentRequestRepository;
  private final ProcessUtilsService processUtilsService;

  @Override
  public List<ValidationStepTaskDto> getProcessValidationStepTasksHeaderByUser() {
    AIUser user = sessionBean.getUser();
    List<ValidationStepTask> validationStepTaskList = validationStepTaskRepository.findActiveByUser(
        user);
    return processTasksMapper.validationStepTaskListToValidationStepTaskDtoList(validationStepTaskList);
  }


  @Override
  @Transactional
  public void respondToProcessStepValidationTask(ValidationStepTaskResponseDto taskResponse) {
    ValidationStepTask validationStepTask = validationStepTaskRepository.findById(
        taskResponse.getId()).orElse(null);
    validationStepTask.setValidationDate(new Date());
    validationStepTask.setStatus(
        taskResponse.isValid() ? TaskStatusEnum.VALIDATED : TaskStatusEnum.REJECTED);
    validationStepTask.getProcessInstanceReachedStep().setComment(taskResponse.getComment());
    validationStepTaskRepository.save(validationStepTask);
    if (isRequiredValidationsAttempted(validationStepTask)) {
      processUtilsService.finishStepAndMoveOn(validationStepTask.getProcessInstanceReachedStep());
      deleteUnansweredValidationTask(validationStepTask.getProcessInstanceReachedStep());
    }
  }

  public boolean isRequiredValidationsAttempted(ValidationStepTask validationStepTask) {
    List<ValidationStepTask> validatedTask = new ArrayList<>();
    for (ValidationStepTask aValidationStepTask : validationStepTask.getProcessInstanceReachedStep()
        .getValidationStepTasks()) {
      if (aValidationStepTask.getStatus().equals(TaskStatusEnum.VALIDATED)) {
        validatedTask.add(aValidationStepTask);
      }
    }
    return validatedTask.size() >= validationStepTask.getProcessInstanceReachedStep()
        .getProcessStepDefinition()
        .getRequiredValidation()
        || validatedTask.size() == validationStepTask.getProcessInstanceReachedStep()
        .getValidationStepTasks().size();
  }

  @Override
  public ValidationStepTaskBodyDto getStepValidationTaskBodyById(Long id) {
    ValidationStepTask validationStepTask = validationStepTaskRepository.findById(id).orElse(null);
    return processTasksMapper.validationStepTaskToValidationStepTaskBodyDto(validationStepTask);
  }

  public void deleteUnansweredValidationTask(
      ProcessInstanceReachedStep processInstanceReachedStep) {

    processUtilsService.deleteUnansweredValidationTask(processInstanceReachedStep);

  }
}
