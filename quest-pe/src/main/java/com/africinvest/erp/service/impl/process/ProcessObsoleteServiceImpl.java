package com.africinvest.erp.service.impl.process;

import static com.africinvest.erp.enumerations.ProcessInstanceFieldsFormStateEnum.PENDING;
import static java.util.stream.Collectors.toList;

import com.africinvest.erp.domain.workflow.*;
import com.africinvest.erp.dto.workflow.ProcessObsoleteDto;
import com.africinvest.erp.dto.workflow.ProcessRejectionInfoDto;
import com.africinvest.erp.enumerations.ProcessInstanceArtifactStateEnum;
import com.africinvest.erp.enumerations.ProcessInstanceChecklistStateEnum;
import com.africinvest.erp.enumerations.ProcessInstanceStepStateEnum;
import com.africinvest.erp.enumerations.TaskStatusEnum;
import com.africinvest.erp.repository.task.ChecklistTaskRepository;
import com.africinvest.erp.repository.task.FillFieldsFormTaskRepository;
import com.africinvest.erp.repository.task.ValidationChecklistTaskRepository;
import com.africinvest.erp.repository.task.ValidationStepTaskRepository;
import com.africinvest.erp.repository.workflow.*;
import com.africinvest.erp.service.process.IProcessInstanceService;
import com.africinvest.erp.service.process.IProcessObsoleteService;
import com.africinvest.erp.service.process.IProcessTasksService;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
public class ProcessObsoleteServiceImpl implements IProcessObsoleteService {

  private final ProcessInstanceRepository processInstanceRepository;
  private final ProcessInstanceReachedStepRepository processInstanceReachedStepRepository;
  private final ProcessInstanceReachedFieldsFormRepository processInstanceReachedFieldsFormRepository;
  private final ProcessInstanceReachedChecklistRepository processInstanceReachedChecklistRepository;
  private final ProcessInstanceReachedArtifactRepository processInstanceReachedArtifactRepository;
  private final UploadArtifactTaskRepository uploadArtifactTaskRepository;
  private final ValidationStepTaskRepository validationStepTaskRepository;
  private final FillFieldsFormTaskRepository fillFieldsFormTaskRepository;
  private final ChecklistTaskRepository checklistTaskRepository;
  private final ValidationFieldsFormTaskRepository validationFieldsFormTaskRepository;
  private final ValidationChecklistTaskRepository validationChecklistTaskRepository;
  private final ValidationArtifactTaskRepository validationArtifactTaskRepository;
  private final ProcessUtilsService processUtilsService;
  private final IProcessTasksService processTasksService;
  private final IProcessInstanceService processInstanceService;

  @Override
  @Transactional
  public void startObsoletes(Long processInstanceId, ProcessObsoleteDto processObsoleteReq) {
    ProcessInstance processInstance = processInstanceRepository.findById(processInstanceId)
        .orElse(null);
    boolean hasObsoleteStep = !processObsoleteReq.getObsoleteSteps().isEmpty()
        || !processObsoleteReq.getObsoleteArtifacts().isEmpty();
    ProcessInstanceReachedStep rejectedReachedStep = markObsolete(processObsoleteReq,
        processInstance);
    ProcessRejectionInfoDto processRejectionInfoDto = reject(processInstance, processObsoleteReq);
    processInstanceReachedStepRepository.save(rejectedReachedStep);

    if (hasObsoleteStep) {
      processInstanceService.pauseProcessInstance(processInstanceId, true);
      changePendingToWaiting(rejectedReachedStep);
      processUtilsService.launchNextObsoleteStepByReachedStep(rejectedReachedStep, rejectedReachedStep,
          processInstance);
    } else {
      launchRejectedElement(processInstance, processRejectionInfoDto, processObsoleteReq,
          processObsoleteReq.getReasonOfRejection());
    }

  }

  private void launchRejectedElement(ProcessInstance processInstance,
      ProcessRejectionInfoDto processRejectionInfoDto, ProcessObsoleteDto processObsoleteReq,
      String reasonOfRejection) {
    if (processRejectionInfoDto.isRejectedArtifact()) {
      ProcessInstanceReachedArtifact reachedArtifact = processInstanceReachedArtifactRepository
          .findById(processRejectionInfoDto.getId()).orElse(null);
      reachedArtifact.setState(ProcessInstanceArtifactStateEnum.PENDING);
      reachedArtifact.getProcessInstanceReachedStep()
          .setState(ProcessInstanceStepStateEnum.PENDING);
      ValidationArtifactTask rejectedValidationArtifactTask = validationArtifactTaskRepository.findById(
          processObsoleteReq.getRejectedValidationArtifactId()).orElse(null);
      TeamMemberInstance concernedUser = rejectedValidationArtifactTask.getUploadArtifactTask()
          .getConcernedUser();
      List<UploadArtifactTask> uploadArtifactTaskList = processTasksService.createUploadArtifactTasks(
          processInstance.getDeal(),
          reachedArtifact);
      uploadArtifactTaskList = uploadArtifactTaskList.stream().filter(
          uploadArtifactTask -> uploadArtifactTask.getConcernedUser().getId()
              .equals(concernedUser.getId())).collect(toList());
      uploadArtifactTaskRepository.saveAll(uploadArtifactTaskList);
    } else if (processRejectionInfoDto.isRejectedStepId()) {
      ProcessInstanceReachedStep reachedStep = processInstanceReachedStepRepository
          .findById(processRejectionInfoDto.getId()).orElse(null);
      reachedStep.setState(ProcessInstanceStepStateEnum.PENDING);
      List<ValidationStepTask> validationStepTaskList = processTasksService.createValidationStepTasks(reachedStep,
          processInstance.getDeal(), reachedStep.getProcessStepDefinition());

      validationStepTaskRepository.saveAll(validationStepTaskList);
      reachedStep.addAllValidationStepTask(validationStepTaskList);
      processInstanceReachedStepRepository.save(reachedStep);
    } else if (processRejectionInfoDto.isRejectedFormStepId()) {
      ValidationFieldsFormTask rejectedValidationFormTask = validationFieldsFormTaskRepository.findById(
          processObsoleteReq.getRejectedValidationFormStepId()).orElse(null);
      TeamMemberInstance concernedUser = rejectedValidationFormTask.getFieldsFormTask()
          .getConcernedUser();
      ProcessInstanceReachedStep reachedStep = processInstanceReachedStepRepository
          .findById(processRejectionInfoDto.getId()).orElse(null);
      reachedStep.setState(ProcessInstanceStepStateEnum.PENDING);
      List<FillFieldsFormTask> fillFieldsFormTasks = processTasksService.createFillFieldsFormTasks(reachedStep,
          processInstance.getDeal(), reachedStep.getProcessStepDefinition(), reasonOfRejection,
          true, rejectedValidationFormTask.getFieldsFormTask().getTaskFormFields());
      fillFieldsFormTasks = fillFieldsFormTasks.stream().filter(
          fillFieldsFormTask -> fillFieldsFormTask.getConcernedUser().getId()
              .equals(concernedUser.getId())).collect(toList());
      fillFieldsFormTaskRepository.saveAll(fillFieldsFormTasks);
      reachedStep.getProcessInstanceReachedFieldsForm()
          .addAllFieldsFormTasks(fillFieldsFormTasks);
      processInstanceReachedFieldsFormRepository.save(
          reachedStep.getProcessInstanceReachedFieldsForm());
    } else if (processRejectionInfoDto.isRejectedChecklistId()) {
      ChecklistData rejectedChecklistData = validationChecklistTaskRepository.findById(
              processObsoleteReq.getRejectedValidationChecklistId()).get().getChecklistTask()
          .getChecklistData();
      ProcessInstanceReachedStep reachedStep = processInstanceReachedStepRepository
          .findById(processRejectionInfoDto.getId()).orElse(null);
      reachedStep.setState(ProcessInstanceStepStateEnum.PENDING);
      List<ChecklistTask> checklistTasks = processTasksService.createChecklistTasks(reachedStep,
          processInstance.getDeal(), reachedStep.getProcessStepDefinition(), true,
          rejectedChecklistData, reasonOfRejection);
      checklistTaskRepository.saveAll(checklistTasks);
    }
  }

  private ProcessInstanceReachedStep markObsolete(ProcessObsoleteDto processObsoleteReq,
      ProcessInstance processInstance) {
    ProcessInstanceReachedStep result;
    List<ProcessInstanceReachedStep> obsoltes = new ArrayList<>();
    ProcessInstanceReachedStep rejectedStep = null;
    ProcessInstanceReachedArtifact rejectededArtifact = null;
    if (processObsoleteReq.getRejectedValidationChecklistId() != null) {
      ValidationChecklistTask validationChecklistTask = validationChecklistTaskRepository.findById(
          processObsoleteReq.getRejectedValidationChecklistId()).orElse(null);
      rejectedStep = validationChecklistTask.getChecklistTask().getProcessInstanceReachedCheckList()
          .getProcessInstanceReachedStep();
    }
    if (processObsoleteReq.getRejectedValidationFormStepId() != null) {
      ValidationFieldsFormTask validationFieldsFormTask = validationFieldsFormTaskRepository.findById(
          processObsoleteReq.getRejectedValidationFormStepId()).orElse(null);
      rejectedStep = validationFieldsFormTask.getFieldsFormTask().getProcessInstanceFieldsForm()
          .getProcessInstanceReachedStep();
    } else if (processObsoleteReq.getRejectedValidationStepId() != null) {
      ValidationStepTask validationStepTask = validationStepTaskRepository.findById(
          processObsoleteReq.getRejectedValidationStepId()).orElse(null);
      rejectedStep = validationStepTask.getProcessInstanceReachedStep();
    } else if (processObsoleteReq.getRejectedValidationArtifactId() != null) {
      ValidationArtifactTask validationArtifactTask = validationArtifactTaskRepository.findById(
          processObsoleteReq.getRejectedValidationArtifactId()).orElse(null);
      rejectededArtifact = validationArtifactTask.getUploadArtifactTask()
          .getProcessInstanceReachedArtifact();
      rejectedStep = rejectededArtifact.getProcessInstanceReachedStep();
    }
    for (ProcessInstanceReachedStep aReachedStep : processInstance.getProcessInstanceReachedSteps()) {
      result = markObsoleteByStep(processObsoleteReq, aReachedStep, rejectedStep,
          rejectededArtifact);
      if (result != null) {
        if (result.getId() == rejectedStep.getId()) {
          rejectedStep = result;
        } else {
          obsoltes.add(result);
        }
      }
    }
    rejectedStep.setObsoleteReachedSteps(obsoltes);

    return rejectedStep;
  }

  private void changePendingToWaiting(ProcessInstanceReachedStep reachedStep) {
    List<ProcessInstanceReachedStep> reachedSteps = reachedStep.getObsoleteReachedSteps();
    reachedSteps.add(reachedStep);
    for (ProcessInstanceReachedStep aReachedStep : reachedSteps) {
      for (ProcessInstanceReachedArtifact aReachedArtifact : aReachedStep.getProcessInstanceReachedArtifacts()) {
        if (aReachedArtifact.getState() == ProcessInstanceArtifactStateEnum.PENDING
            && aReachedStep.getState() == ProcessInstanceStepStateEnum.OBSOLETE) {
          if (processInstanceService.isUploadedArtifact(aReachedArtifact)) {
            aReachedArtifact.setState(ProcessInstanceArtifactStateEnum.WAITING_FOR_VALIDATION);
          } else {
            aReachedArtifact.setState(ProcessInstanceArtifactStateEnum.WAITING_FOR_UPLOAD);
          }

          processInstanceReachedArtifactRepository.save(aReachedArtifact);
        }
      }
      processInstanceReachedStepRepository.save(aReachedStep);

    }
  }

  private ProcessRejectionInfoDto reject(ProcessInstance processInstance,
      ProcessObsoleteDto processObsoleteReq) {
    ProcessRejectionInfoDto result = null;
    if (processObsoleteReq.getRejectedValidationChecklistId() != null) {
      result = rejectValidationChecklistStepTask(processObsoleteReq);
    }
    if (processObsoleteReq.getRejectedValidationFormStepId() != null) {
      result = rejectValidationFormStepTask(processObsoleteReq);
    } else if (processObsoleteReq.getRejectedValidationStepId() != null) {
      result = rejectValidationStepTask(processObsoleteReq);
    } else if (processObsoleteReq.getRejectedValidationArtifactId() != null) {
      result = rejectValidationArtifact(processObsoleteReq);
    }
    processInstanceReachedStepRepository.saveAll(processInstance.getProcessInstanceReachedSteps());
    return result;
  }

  private ProcessRejectionInfoDto rejectValidationChecklistStepTask(
      ProcessObsoleteDto processObsoleteReq) {

    ValidationChecklistTask validationChecklistTask;
    validationChecklistTask = validationChecklistTaskRepository.findById(
        processObsoleteReq.getRejectedValidationChecklistId()).orElse(null);
    validationChecklistTask.getChecklistTask().getProcessInstanceReachedCheckList()
        .getProcessInstanceReachedStep().setState(ProcessInstanceStepStateEnum.OBSOLETE);
    validationChecklistTask.setStatus(TaskStatusEnum.REJECTED);
    validationChecklistTask.getChecklistTask().setStatus(TaskStatusEnum.REJECTED);
    validationChecklistTaskRepository.save(validationChecklistTask);
    validationChecklistTask.getChecklistTask().getProcessInstanceReachedCheckList()
        .setState(ProcessInstanceChecklistStateEnum.PENDING);
    processInstanceReachedChecklistRepository.save(
        validationChecklistTask.getChecklistTask().getProcessInstanceReachedCheckList());
    validationChecklistTask.getChecklistTask().getProcessInstanceReachedCheckList()
        .getProcessInstanceReachedStep()
        .setReasonOfRejection(processObsoleteReq.getReasonOfRejection());
    processTasksService.deleteUselessValidationRequest(validationChecklistTask.getChecklistTask());
    return new ProcessRejectionInfoDto(
        validationChecklistTask.getChecklistTask().getProcessInstanceReachedCheckList()
            .getProcessInstanceReachedStep().getId(), false, false, false, true);
  }

  private ProcessRejectionInfoDto rejectValidationArtifact(ProcessObsoleteDto processObsoleteReq) {
    ValidationArtifactTask validationArtifactTask;
    validationArtifactTask = validationArtifactTaskRepository
        .findById(processObsoleteReq.getRejectedValidationArtifactId()).orElse(null);
    validationArtifactTask.getUploadArtifactTask().getProcessInstanceReachedArtifact()
        .setState(ProcessInstanceArtifactStateEnum.OBSOLETE);
    validationArtifactTask.getUploadArtifactTask().getProcessInstanceReachedArtifact()
        .getProcessInstanceReachedStep().setState(ProcessInstanceStepStateEnum.OBSOLETE);

    validationArtifactTask.setStatus(TaskStatusEnum.REJECTED);
    validationArtifactTask.getUploadArtifactTask().setStatus(TaskStatusEnum.REJECTED);
    validationArtifactTask.getUploadArtifactTask().getProcessArtifactInstanceVersion()
        .setReasonOfRejection(processObsoleteReq.getReasonOfRejection());
    processInstanceReachedArtifactRepository
        .save(validationArtifactTask.getUploadArtifactTask().getProcessInstanceReachedArtifact());
    processTasksService.deleteUselessValidationRequest(validationArtifactTask.getUploadArtifactTask());
    return new ProcessRejectionInfoDto(
        validationArtifactTask.getUploadArtifactTask().getProcessInstanceReachedArtifact().getId(),
        true, false, false, false);
  }

  private ProcessRejectionInfoDto rejectValidationStepTask(ProcessObsoleteDto processObsoleteReq) {
    ValidationStepTask validationStepTask;
    validationStepTask = validationStepTaskRepository.findById(
        processObsoleteReq.getRejectedValidationStepId()).orElse(null);
    validationStepTask.getProcessInstanceReachedStep()
        .setState(ProcessInstanceStepStateEnum.OBSOLETE);
    validationStepTask.setStatus(TaskStatusEnum.REJECTED);
    validationStepTask.getProcessInstanceReachedStep()
        .setReasonOfRejection(processObsoleteReq.getReasonOfRejection());
    processUtilsService.deleteUnansweredValidationTask(validationStepTask.getProcessInstanceReachedStep());
    return new ProcessRejectionInfoDto(validationStepTask.getProcessInstanceReachedStep().getId(),
        false, true, false, false);
  }

  private ProcessRejectionInfoDto rejectValidationFormStepTask(
      ProcessObsoleteDto processObsoleteReq) {
    ValidationFieldsFormTask validationFieldsFormTask;
    validationFieldsFormTask = validationFieldsFormTaskRepository.findById(
        processObsoleteReq.getRejectedValidationFormStepId()).orElse(null);
    validationFieldsFormTask.getFieldsFormTask().getProcessInstanceFieldsForm()
        .getProcessInstanceReachedStep().setState(ProcessInstanceStepStateEnum.OBSOLETE);
    validationFieldsFormTask.setStatus(TaskStatusEnum.REJECTED);
    validationFieldsFormTask.getFieldsFormTask().setStatus(TaskStatusEnum.REJECTED);
    validationFieldsFormTask.getFieldsFormTask().getProcessInstanceFieldsForm().setState(PENDING);
    processInstanceReachedFieldsFormRepository.save(
        validationFieldsFormTask.getFieldsFormTask().getProcessInstanceFieldsForm());
    processTasksService.deleteUselessValidationRequest(validationFieldsFormTask.getFieldsFormTask());
    return new ProcessRejectionInfoDto(
        validationFieldsFormTask.getFieldsFormTask().getProcessInstanceFieldsForm()
            .getProcessInstanceReachedStep().getId(), false, false, true, false);
  }

  private ProcessInstanceReachedStep markObsoleteByStep(ProcessObsoleteDto processObsoleteReq,
      ProcessInstanceReachedStep aReachedStep, ProcessInstanceReachedStep rejectedStep,
      ProcessInstanceReachedArtifact rejectedArtifact) {
    ProcessInstanceReachedStep result = null;
    if (processObsoleteReq.getObsoleteSteps()
        .contains(aReachedStep.getProcessStepDefinition().getId()) || (rejectedStep != null
        && rejectedStep.getId() == aReachedStep.getId())) {
      aReachedStep.setState(ProcessInstanceStepStateEnum.OBSOLETE);
      result = aReachedStep;
    }
    for (ProcessInstanceReachedArtifact aReachedArtifact : aReachedStep.getProcessInstanceReachedArtifacts()) {
      if (processObsoleteReq.getObsoleteArtifacts()
          .contains(aReachedArtifact.getProcessArtifactDefinition().getId()) || (
          rejectedArtifact != null && rejectedArtifact == aReachedArtifact)) {
        aReachedArtifact.setState(ProcessInstanceArtifactStateEnum.OBSOLETE);
        aReachedStep.setState(ProcessInstanceStepStateEnum.OBSOLETE);
        result = aReachedStep;
      }
    }
    processInstanceReachedStepRepository.save(aReachedStep);
    processInstanceReachedArtifactRepository.saveAll(
        aReachedStep.getProcessInstanceReachedArtifacts());
    return result;
  }


}
