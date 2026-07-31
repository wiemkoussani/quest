package com.africinvest.erp.service.impl.process;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.ProcessMapper;
import com.africinvest.erp.converters.mappers.ProcessTasksMapper;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.*;
import com.africinvest.erp.dto.process.UploadArtifactTaskGroupHeaderDto;
import com.africinvest.erp.dto.task.ValidationArtifactTaskFactoryWrapper;
import com.africinvest.erp.dto.workflow.ProcessLaunchedInstanceDto;
import com.africinvest.erp.dto.workflow.UploadArtifactTaskDto;
import com.africinvest.erp.dto.workflow.UploadArtifactTaskGroupDto;
import com.africinvest.erp.enumerations.ProcessInstanceArtifactStateEnum;
import com.africinvest.erp.enumerations.ProcessInstanceStepStateEnum;
import com.africinvest.erp.enumerations.SpecificTaskTypeEnum;
import com.africinvest.erp.enumerations.TaskStatusEnum;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.repository.workflow.*;
import com.africinvest.erp.service.document.IDocumentService;
import com.africinvest.erp.service.impl.Commons.TaskFactory;
import com.africinvest.erp.service.impl.Commons.TaskFactoryService;
import com.africinvest.erp.service.process.IProcessTasksService;
import com.africinvest.erp.service.process.IProcessUploadTasksService;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Service
public class ProcessUploadTasksServiceImpl implements IProcessUploadTasksService {

  private final SessionBean sessionBean;
  private final ProcessMapper processMapper;
  private final ProcessTasksMapper processTasksMapper;
  private final DealRepository dealRepository;
  private final ProcessInstanceRepository processInstanceRepository;
  private final ProcessInstanceReachedArtifactRepository processInstanceReachedArtifactRepository;
  private final UploadArtifactTaskRepository uploadArtifactTaskRepository;
  private final DocumentRepository documentRepository;
  private final TeamMemberInstanceRepository teamMemberInstanceRepository;
  private final ProcessArtifactInstanceVersionRepository processArtifactInstanceVersionRepository;
  private final ValidationArtifactTaskRepository validationArtifactTaskRepository;
  private final TaskFactoryService taskFactoryService;
  private final ProcessUtilsService processUtilsService;
  private final IDocumentService documentService;
  private final IProcessTasksService processTasksService;

  @Override
  public List<UploadArtifactTaskGroupHeaderDto> getProcessUploadTasksHeaderByUser() {
    AIUser user = sessionBean.getUser();
    List<UploadArtifactTask> uploadArtifactTaskList = uploadArtifactTaskRepository.findActiveByUser(
        user);
    return processTasksMapper.uploadArtifactTaskListToUploadArtifactTaskGroupHeaderDtoList(
        uploadArtifactTaskList);
  }

  @Override
  @Transactional
  public void respondUploadArtifactTask(UploadArtifactTaskDto uploadArtifactTaskDto) {
    UploadArtifactTask uploadArtifactTask = uploadArtifactTaskRepository
        .findById(uploadArtifactTaskDto.getUploadArtifactTaskId()).orElse(null);
    if (!uploadArtifactTaskDto.isSkipped()) {
      ProcessArtifactInstanceVersion artifactVersion = new ProcessArtifactInstanceVersion();
      List<Document> documentList = (List<Document>) documentRepository
          .findAllById(uploadArtifactTaskDto.getDocumentIdList());
      documentList.forEach(documentService::removeStagingTagFromDocument);
      artifactVersion.setDocumentList(documentList);
      artifactVersion.setComment(uploadArtifactTaskDto.getComment());
      artifactVersion.setUploadDate(new Date());
      TeamMemberInstance teamMemberInstance = teamMemberInstanceRepository
          .findById(uploadArtifactTaskDto.getUploaderId()).orElse(null);
      artifactVersion.setUploader(teamMemberInstance);
      processArtifactInstanceVersionRepository.save(artifactVersion);
      uploadArtifactTask.setProcessArtifactInstanceVersion(artifactVersion);
      uploadArtifactTask.getProcessInstanceReachedArtifact()
          .addValidatedVersions(uploadArtifactTask.getProcessArtifactInstanceVersion());
      uploadArtifactTaskRepository.save(uploadArtifactTask);
      Deal deal = dealRepository.findById(uploadArtifactTaskDto.getDealId()).orElse(null);
      deleteOtherUploadArtifactTasks(uploadArtifactTask);
      List<ValidationArtifactTask> validationTaskList = createValidationArtifactTask(deal,
          uploadArtifactTask);
      if (!validationTaskList.isEmpty()) {
        uploadArtifactTask.addAllValidationArtifactsTasks(validationTaskList);
        validationArtifactTaskRepository.saveAll(validationTaskList);
        uploadArtifactTaskRepository.save(uploadArtifactTask);
      } else {
        validateArtifactAndStartNextOperation(uploadArtifactTask);
      }
    } else {
      skipArtifactAndStartNextOperation(uploadArtifactTask);
    }
  }

  @Override
  public UploadArtifactTaskGroupDto getProcessUploadTaskBodyByIdList(List<Long> idList) {
    List<UploadArtifactTask> uploadTaskList = uploadArtifactTaskRepository.findAllByIdIn(idList);
    return processTasksMapper.uploadArtifactTaskListToUploadArtifactTaskGroupDto(uploadTaskList);
  }


  @Override
  public ProcessLaunchedInstanceDto getProcessStepsStateByUploadTaskId(Long id) {
    UploadArtifactTask uploadArtifactTask = uploadArtifactTaskRepository.findById(id).orElse(null);
    Long processId = uploadArtifactTask.getProcessInstanceReachedArtifact()
        .getProcessInstanceReachedStep()
        .getProcessInstance().getId();
    ProcessInstance processInstance = processInstanceRepository.findById(processId).orElse(null);
    processUtilsService.sortStepArrayByRank(processInstance.getProcessInstanceReachedSteps());
    processUtilsService.sortStepDefinitionArrayByRank(processInstance.getProcessDefinition().getSteps());
    return processMapper.processInstanceToStepsStateSummary(
        processInstance);
  }

  private void deleteOtherUploadArtifactTasks(UploadArtifactTask uploadArtifactTask) {
    List<UploadArtifactTask> uploadTasksToDelete = new ArrayList<>();
    List<ValidationArtifactTask> validateTasksToDelete = new ArrayList<>();
    for (UploadArtifactTask anUploadTask : uploadArtifactTask.getProcessInstanceReachedArtifact()
        .getUploadArtifactTasks()) {
      if (!anUploadTask.equals(uploadArtifactTask)
          && anUploadTask.getProcessArtifactInstanceVersion() == null) {
        uploadTasksToDelete.add(anUploadTask);
        validateTasksToDelete.addAll(anUploadTask.getValidationArtifactTasks());
        anUploadTask.getValidationArtifactTasks().clear();
      }
    }
    uploadArtifactTask.getProcessInstanceReachedArtifact().getUploadArtifactTasks()
        .removeAll(uploadTasksToDelete);
    validationArtifactTaskRepository.deleteAll(validateTasksToDelete);
    uploadArtifactTaskRepository.deleteAll(uploadTasksToDelete);
    processInstanceReachedArtifactRepository.save(
        uploadArtifactTask.getProcessInstanceReachedArtifact());

  }

  private List<ValidationArtifactTask> createValidationArtifactTask(Deal deal,
      UploadArtifactTask uploadArtifactTask) {
    TaskFactory<ValidationArtifactTaskFactoryWrapper> taskFactory = new TaskFactory<>(
        taskFactoryService);
    ValidationArtifactTask validationArtifactTask;
    ValidationArtifactTaskFactoryWrapper validationArtifactTaskWrapper;
    List<ValidationArtifactTask> result = new ArrayList<>();
    for (TeamMemberInstance aDealTeamAffectation : deal.getDynamicDealTeam().getTeamMembers()) {
      if (uploadArtifactTask.getProcessInstanceReachedArtifact().getProcessArtifactDefinition()
          .getValidators()
          .contains(aDealTeamAffectation.getTeamMember())) {
        validationArtifactTaskWrapper = new ValidationArtifactTaskFactoryWrapper(uploadArtifactTask,
            aDealTeamAffectation);
        validationArtifactTask = (ValidationArtifactTask) taskFactory
            .createTask(SpecificTaskTypeEnum.VALIDATION_ARTIFACT_TASK,
                validationArtifactTaskWrapper);
        result.add(validationArtifactTask);
      }
    }
    return result;
  }

  @Override
  public void validateArtifactAndStartNextOperation(UploadArtifactTask uploadArtifactTask) {
    uploadArtifactTask.setStatus(TaskStatusEnum.VALIDATED);
    processTasksService.deleteUselessValidationRequest(uploadArtifactTask);
    ProcessInstanceReachedArtifact processInstanceReachedArtifact = uploadArtifactTask
        .getProcessInstanceReachedArtifact();
    processInstanceReachedArtifact.setState(ProcessInstanceArtifactStateEnum.VALIDATED);
    processInstanceReachedArtifactRepository.save(processInstanceReachedArtifact);
    if (uploadArtifactTask.getProcessInstanceReachedArtifact().getProcessInstanceReachedStep()
        .getState() != ProcessInstanceStepStateEnum.FINISHED) {
      processUtilsService.next(processInstanceReachedArtifact.getProcessInstanceReachedStep());
    }
  }

  private void skipArtifactAndStartNextOperation(UploadArtifactTask uploadArtifactTask) {
    ProcessInstanceReachedArtifact processInstanceReachedArtifact = uploadArtifactTask
        .getProcessInstanceReachedArtifact();
    processInstanceReachedArtifact.setState(ProcessInstanceArtifactStateEnum.SKIPPED);
    uploadArtifactTaskRepository.deleteByProcessInstanceReachedArtifactAndStatus(
        uploadArtifactTask.getProcessInstanceReachedArtifact(), TaskStatusEnum.NOT_ANSWERED);
    processInstanceReachedArtifact.getUploadArtifactTasks().clear();
    processInstanceReachedArtifactRepository.save(processInstanceReachedArtifact);
    if (uploadArtifactTask.getProcessInstanceReachedArtifact().getProcessInstanceReachedStep()
        .getState() != ProcessInstanceStepStateEnum.FINISHED) {
      processUtilsService.next(processInstanceReachedArtifact.getProcessInstanceReachedStep());
    }
  }

  @Override
  public Map<ProcessInstanceReachedStep, List<UploadArtifactTask>> getProcessInstanceReachedStepToUploadArtifactMap(
      List<UploadArtifactTask> uploadArtifactTaskList) {
    Map<ProcessInstanceReachedStep, List<UploadArtifactTask>> stepToArtifacts = new HashMap<>();
    for (UploadArtifactTask anUploadArtifactTask : uploadArtifactTaskList) {
      stepToArtifacts.computeIfAbsent(
          anUploadArtifactTask.getProcessInstanceReachedArtifact()
              .getProcessInstanceReachedStep(),
          k -> new ArrayList<UploadArtifactTask>());
      List<UploadArtifactTask> artifactTasksByReachedStep = stepToArtifacts
          .get(anUploadArtifactTask.getProcessInstanceReachedArtifact()
              .getProcessInstanceReachedStep());
      boolean newArtifactTask = true;
      for (UploadArtifactTask addedUploadTask : artifactTasksByReachedStep) {
        if (addedUploadTask.getProcessInstanceReachedArtifact().getId()
            .equals(anUploadArtifactTask.getProcessInstanceReachedArtifact().getId())) {
          newArtifactTask = false;
          break;
        }
      }
      if (newArtifactTask) {
        artifactTasksByReachedStep.add(anUploadArtifactTask);
      }
    }
    return stepToArtifacts;
  }


}
