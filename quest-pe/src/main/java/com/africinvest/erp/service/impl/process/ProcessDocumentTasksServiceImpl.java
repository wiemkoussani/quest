package com.africinvest.erp.service.impl.process;

import static java.util.stream.Collectors.toList;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.ProcessTasksMapper;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.ProcessDefinition;
import com.africinvest.erp.domain.workflow.ProcessInstanceReachedArtifact;
import com.africinvest.erp.domain.workflow.ProcessStepDefinition;
import com.africinvest.erp.domain.workflow.UpdateDocumentRequest;
import com.africinvest.erp.dto.process.UpdateDocumentTaskDto;
import com.africinvest.erp.repository.workflow.UpdateDocumentRequestRepository;
import com.africinvest.erp.service.Commons.IPushNotificationService;
import com.africinvest.erp.service.process.IProcessDocumentTasksService;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProcessDocumentTasksServiceImpl implements IProcessDocumentTasksService {


  private final SessionBean sessionBean;
  private final ProcessTasksMapper processTasksMapper;

  private final IPushNotificationService pushNotificationService;
  private final UpdateDocumentRequestRepository updateDocumentRequestRepository;
  private final ProcessUtilsService processUtilsService;

  @Override
  @Transactional
  public void respondToUpdateDocumentTask(Long id, boolean response) {
    UpdateDocumentRequest task = updateDocumentRequestRepository.findById(id).orElse(null);
    task.setValidated(response);
    task.setValidationDate(new Date());
    if (response) {
      processUtilsService.update(task.getToBeObsolete().getId(),
          task.getRecentVersionList().stream().map(Document::getId).collect(toList()));
    }
    this.pushNotificationService.broadcastAfterTransactionCommit(sessionBean.getUser(),
        "refreshProcess");
  }

  @Override
  public List<UpdateDocumentTaskDto> getProcessUpdateDocumentHeadersByUser() {
    AIUser user = sessionBean.getUser();
    List<UpdateDocumentRequest> uploadArtifactTaskList = updateDocumentRequestRepository.findActiveByUser(
        user);
    return toUpdateDocumentRequestDtoList(uploadArtifactTaskList);
  }

  @Override
  @Transactional
  public void removeUpdateDocumentTask(Long id) {
    UpdateDocumentRequest toBeDeleted = updateDocumentRequestRepository.findById(id).orElse(null);
    toBeDeleted.getProcessInstanceReachedArtifact().removeUpdateDocumentRequest(toBeDeleted);
    updateDocumentRequestRepository.deleteById(id);
    this.pushNotificationService.broadcastAfterTransactionCommit(sessionBean.getUser(),
        "refreshProcess");
  }

  @Override
  public UpdateDocumentTaskDto getUpdateDocumentTaskBodyById(Long id) {
    UpdateDocumentRequest updateDocumentRequest = updateDocumentRequestRepository.findById(id)
        .orElse(null);
    ProcessInstanceReachedArtifact reachedArtifact = processUtilsService.getReachedArtifactByDocument(
        updateDocumentRequest.getToBeObsolete());
    String dealName = reachedArtifact.getProcessInstanceReachedStep().getProcessInstance().getDeal()
        .getDealName();
    ProcessStepDefinition stepDefinition = reachedArtifact.getProcessInstanceReachedStep()
        .getProcessStepDefinition();
    ProcessDefinition processDefinition = reachedArtifact.getProcessInstanceReachedStep()
        .getProcessStepDefinition()
        .getProcessDefinition();
    return processTasksMapper.updateDocumentRequestToUpdateDocumentRequestDtoVerbose(
        updateDocumentRequest, dealName,
        processDefinition,
        stepDefinition);
  }


  @Override
  public List<UpdateDocumentTaskDto> toUpdateDocumentRequestDtoList(
      List<UpdateDocumentRequest> uploadArtifactTaskList) {
    List<UpdateDocumentTaskDto> result = new ArrayList<>();
    uploadArtifactTaskList.forEach(updateDocumentRequest -> {
      ProcessInstanceReachedArtifact reachedArtifact = processUtilsService.getReachedArtifactByDocument(
          updateDocumentRequest.getToBeObsolete());
      String dealName = reachedArtifact.getProcessInstanceReachedStep().getProcessInstance()
          .getDeal()
          .getDealName();
      String stepName = reachedArtifact.getProcessInstanceReachedStep().getProcessStepDefinition()
          .getLabel();
      String processName = reachedArtifact.getProcessInstanceReachedStep()
          .getProcessStepDefinition()
          .getProcessDefinition().getName();
      result.add(
          processTasksMapper.updateDocumentRequestToUpdateDocumentRequestDto(updateDocumentRequest,
              dealName, processName,
              stepName));
    });
    return result;
  }
}
