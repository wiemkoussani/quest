package com.africinvest.erp.service.impl.process;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.ProcessTasksMapper;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.ProcessInstanceReachedArtifact;
import com.africinvest.erp.domain.workflow.ProcessInstanceReachedStep;
import com.africinvest.erp.domain.workflow.UploadArtifactTask;
import com.africinvest.erp.domain.workflow.ValidationArtifactTask;
import com.africinvest.erp.dto.workflow.ValidationArtifactTaskBodyDto;
import com.africinvest.erp.dto.workflow.ValidationArtifactTaskDto;
import com.africinvest.erp.dto.workflow.ValidationArtifactTaskResponseDto;
import com.africinvest.erp.enumerations.ProcessInstanceArtifactStateEnum;
import com.africinvest.erp.enumerations.TaskStatusEnum;
import com.africinvest.erp.repository.workflow.ProcessInstanceReachedArtifactRepository;
import com.africinvest.erp.repository.workflow.ValidationArtifactTaskRepository;
import com.africinvest.erp.service.process.IProcessArtifactValidationTasksService;
import com.africinvest.erp.service.process.IProcessInstanceService;
import com.africinvest.erp.service.process.IProcessTasksService;
import com.africinvest.erp.service.process.IProcessUploadTasksService;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Service
public class ProcessArtifactValidationTasksServiceImpl implements IProcessArtifactValidationTasksService {

  private final SessionBean sessionBean;
  private final ProcessTasksMapper processTasksMapper;
  private final ValidationArtifactTaskRepository validationArtifactTaskRepository;
  private final IProcessInstanceService processInstanceService;
  private final IProcessTasksService processTasksService;
  private final IProcessUploadTasksService processUploadTasksService;
  private final ProcessInstanceReachedArtifactRepository processInstanceReachedArtifactRepository;

  @Override
  public List<ValidationArtifactTaskDto> getProcessValidationArtifactTasksHeaderByUser() {
    AIUser user = sessionBean.getUser();
    List<ValidationArtifactTask> validationArtifactTaskList = validationArtifactTaskRepository
        .findActiveByUser(user);
    return processTasksMapper.validationArtifactTaskListToValidationArtifactTaskDtoList(
        validationArtifactTaskList);
  }

  @Override
  @Transactional
  public void respondToProcessValidationArtifactTask(
      ValidationArtifactTaskResponseDto taskResponse) {
    ValidationArtifactTask validationArtifactTask = validationArtifactTaskRepository.findById(
        taskResponse.getId()).orElse(null);
    validationArtifactTask.setStatus(
        taskResponse.isValid() ? TaskStatusEnum.VALIDATED : TaskStatusEnum.REJECTED);
    validationArtifactTaskRepository.save(validationArtifactTask);
    UploadArtifactTask uploadArtifactTask = validationArtifactTask.getUploadArtifactTask();
    if (validationArtifactTask.getStatus().equals(TaskStatusEnum.VALIDATED)) {
      if (isRequiredValidationsAttempted(uploadArtifactTask)) {
        processUploadTasksService.validateArtifactAndStartNextOperation(uploadArtifactTask);
      }
    } else {
      uploadArtifactTask.setStatus(TaskStatusEnum.REJECTED);
      processTasksService.deleteUselessValidationRequest(uploadArtifactTask);
      ProcessInstanceReachedArtifact processInstanceReachedArtifact = uploadArtifactTask
          .getProcessInstanceReachedArtifact();
      processInstanceReachedArtifact.setState(ProcessInstanceArtifactStateEnum.REFUSED);
      processInstanceReachedArtifactRepository.save(processInstanceReachedArtifact);
      List<ProcessInstanceReachedStep> reachedStepsToKill = new ArrayList<>();
      reachedStepsToKill.add(processInstanceReachedArtifact.getProcessInstanceReachedStep());
      processInstanceService.killReachedStepAndProcess(reachedStepsToKill);
    }
  }

  @Override
  public ValidationArtifactTaskBodyDto getArtifactValidationTaskBodyById(Long id) {
    ValidationArtifactTask validationArtifactTask = validationArtifactTaskRepository.findById(id)
        .orElse(null);
    return processTasksMapper.validationArtifactTaskToValidationArtifactTaskBodyDto(
        validationArtifactTask);
  }

  public boolean isRequiredValidationsAttempted(UploadArtifactTask uploadArtifactTask) {
    List<ValidationArtifactTask> validatedTask = new ArrayList<>();
    for (ValidationArtifactTask aValidationArtifactTask : uploadArtifactTask.getValidationArtifactTasks()) {
      if (aValidationArtifactTask.getStatus().equals(TaskStatusEnum.VALIDATED)) {
        validatedTask.add(aValidationArtifactTask);
      }
    }
    return validatedTask.size() >= uploadArtifactTask.getProcessInstanceReachedArtifact()
        .getProcessArtifactDefinition().getRequiredValidations();
  }
}
