package com.africinvest.erp.service.impl.process;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.ProcessMapper;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.ProcessInstanceReachedArtifact;
import com.africinvest.erp.domain.workflow.TeamMember;
import com.africinvest.erp.domain.workflow.TeamMemberInstance;
import com.africinvest.erp.domain.workflow.UpdateDocumentRequest;
import com.africinvest.erp.dto.ResultMessageDto;
import com.africinvest.erp.dto.task.UpdateDocumentRequestFactoryWrapper;
import com.africinvest.erp.dto.workflow.ProcessArtifactInstanceVersionDto;
import com.africinvest.erp.dto.workflow.ProcessDocumentDto;
import com.africinvest.erp.enumerations.SpecificTaskTypeEnum;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.repository.workflow.ProcessInstanceReachedArtifactRepository;
import com.africinvest.erp.repository.workflow.UpdateDocumentRequestRepository;
import com.africinvest.erp.service.Commons.IPushNotificationService;
import com.africinvest.erp.service.impl.Commons.TaskFactory;
import com.africinvest.erp.service.impl.Commons.TaskFactoryService;
import com.africinvest.erp.service.process.IProcessService;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProcessServiceImpl implements IProcessService {

  private final SessionBean sessionBean;
  private final ProcessMapper processMapper;
  private final ProcessInstanceReachedArtifactRepository processInstanceReachedArtifactRepository;
  private final DocumentRepository documentRepository;
  private final IPushNotificationService pushNotificationService;
  private final AIUserRepository aiUserRepository;
  private final UpdateDocumentRequestRepository updateDocumentRequestRepository;
  private final TaskFactoryService taskFactoryService;
  private final ProcessUtilsService processUtilsService;

  private static boolean isPermitted(AIUser user, List<TeamMember> members,
      Deal deal) {
    boolean permitted = false;
    for (TeamMemberInstance aDealTeamAffectation : deal.getDynamicDealTeam().getTeamMembers()) {
      if (members
          .contains(aDealTeamAffectation.getTeamMember()) && aDealTeamAffectation.getConcreteUser()
          .equals(user)) {
        permitted = true;
        break;

      }
    }
    return permitted;
  }

  @Override
  public List<ProcessArtifactInstanceVersionDto> getProcessArtifactVersions(Long id) {
    ProcessInstanceReachedArtifact processInstanceReachedArtifact = processInstanceReachedArtifactRepository
        .findById(id).orElse(null);
    return processMapper.processInstanceReachedArtifactToProcessArtifactInstanceVersionDtoList(
        processInstanceReachedArtifact,
        isUploadPermittedForThisUser(sessionBean.getUser(), processInstanceReachedArtifact));

  }

  @Override
  @Transactional
  public ResultMessageDto updateDocument(Long id, List<Long> recentVersionsIdList) {
    String notificationMessage;
    List<ProcessDocumentDto> responseData = new ArrayList<>();
    List<Document> recentList = (List<Document>) documentRepository.findAllById(
        recentVersionsIdList);
    AIUser requestedBy = sessionBean.getUser();
    if (isValidationRequiredForThisUser(sessionBean.getUser(), id)) {
      sendUpdateTasks(requestedBy, id, recentList);
      notificationMessage = "Validation tasks has been sent successfully";
    } else {
      processUtilsService.update(id, recentVersionsIdList);
      notificationMessage = "Operation has been validated successfully";
      recentList.forEach(document -> {
        responseData.add(processMapper.documentToValidatedProcessDocumentDto(document));
      });
    }
    this.pushNotificationService.broadcastAfterTransactionCommit(this.sessionBean.getUser(),
        "refreshProcess");
    return new ResultMessageDto(notificationMessage, responseData);
  }

  private boolean isUploadPermittedForThisUser(AIUser user,
      ProcessInstanceReachedArtifact reachedArtifact) {
    boolean permitted = false;
    Deal deal = reachedArtifact.getProcessInstanceReachedStep().getProcessInstance().getDeal();
    if (reachedArtifact.getProcessArtifactDefinition().isSuperAdminsIncludedAsValidators()) {
      List<AIUser> superAdminUserList = aiUserRepository.findBySuperAdminTrueAndDisabledFalse();
      if (superAdminUserList.contains(user)) {
        permitted = true;
      }
    }
    if (!permitted) {
      permitted = isPermitted(user, reachedArtifact.getProcessArtifactDefinition().getUploaders(),
          deal);
    }
    if (!permitted) {
      permitted = isPermitted(user, reachedArtifact.getProcessArtifactDefinition().getValidators(),
          deal);
    }
    return permitted;
  }

  private boolean isValidationRequiredForThisUser(AIUser user, Long documentId) {
    Document replaced = documentRepository.findById(documentId).orElse(null);
    ProcessInstanceReachedArtifact reachedArtifact = processUtilsService.getReachedArtifactByDocument(replaced);
    if (isSuperAdminFalseAndValidatorsIsEmpty(reachedArtifact)) {
      return false;
    }
    boolean isRequired = true;
    Deal deal = reachedArtifact.getProcessInstanceReachedStep().getProcessInstance().getDeal();

    if (reachedArtifact.getProcessArtifactDefinition().isSuperAdminsIncludedAsValidators()) {
      List<AIUser> superAdminUserList = aiUserRepository.findBySuperAdminTrueAndDisabledFalse();
      if (superAdminUserList.contains(user)) {
        isRequired = false;
      }
    }
    if (isRequired) {
      for (TeamMemberInstance aDealTeamAffectation : deal.getDynamicDealTeam().getTeamMembers()) {
        if (reachedArtifact.getProcessArtifactDefinition().getValidators()
            .contains(aDealTeamAffectation.getTeamMember())
            && aDealTeamAffectation.getConcreteUser().equals(user)) {
          isRequired = false;
          break;

        }
      }
    }
    return isRequired;
  }

  private boolean isSuperAdminFalseAndValidatorsIsEmpty(
      ProcessInstanceReachedArtifact reachedArtifact) {
    return (!reachedArtifact.getProcessArtifactDefinition().isSuperAdminsIncludedAsValidators()
        && reachedArtifact.getProcessArtifactDefinition().getValidators().isEmpty());
  }

  private void sendUpdateTasks(AIUser requestedBy, Long documentId, List<Document> recentList) {
    Document replaced = documentRepository.findById(documentId).orElse(null);
    ProcessInstanceReachedArtifact reachedArtifact = processUtilsService.getReachedArtifactByDocument(replaced);
    UpdateDocumentRequestFactoryWrapper wrapper = new UpdateDocumentRequestFactoryWrapper(
        requestedBy, replaced,
        recentList, reachedArtifact);
    TaskFactory<UpdateDocumentRequestFactoryWrapper> taskFactory = new TaskFactory<>(
        taskFactoryService);
    UpdateDocumentRequest updateDocumentRequest = (UpdateDocumentRequest) taskFactory
        .createTask(SpecificTaskTypeEnum.UPDATE_DOCUMENT_REQUEST, wrapper);
    updateDocumentRequestRepository.save(updateDocumentRequest);
  }


}
