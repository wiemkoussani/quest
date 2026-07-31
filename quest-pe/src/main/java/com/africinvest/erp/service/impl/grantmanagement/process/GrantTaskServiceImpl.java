package com.africinvest.erp.service.impl.grantmanagement.process;

import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.converters.mappers.grantmanagement.GrantTaskMapper;
import com.africinvest.erp.converters.mappers.grantmanagement.UnlockRequestHistoryMapper;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.grantManagement.FtiGrant;
import com.africinvest.erp.domain.grantManagement.GrantTask;
import com.africinvest.erp.domain.grantManagement.UnlockRequestHistory;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.grantmanagement.GrantTaskDetailsDto;
import com.africinvest.erp.enumerations.QuestAppTypeEnum;
import com.africinvest.erp.enumerations.SpecificTaskTypeEnum;
import com.africinvest.erp.enumerations.TaskStatusEnum;
import com.africinvest.erp.enumerations.grantmanagement.GrantProcessStepNameEnum;
import com.africinvest.erp.enumerations.grantmanagement.GrantStatusEnum;
import com.africinvest.erp.enumerations.grantmanagement.GrantTeamRoleEnum;
import com.africinvest.erp.enumerations.grantmanagement.GrantTypeEnum;
import com.africinvest.erp.repository.grantmanagement.GrantRepository;
import com.africinvest.erp.repository.grantmanagement.GrantTaskRepository;
import com.africinvest.erp.repository.grantmanagement.IUnlockRequestRepository;
import com.africinvest.erp.service.Commons.IPushNotificationService;
import com.africinvest.erp.service.grantmanagement.IGrantTaskService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toSet;

@Service
@AllArgsConstructor
public class GrantTaskServiceImpl implements IGrantTaskService {

  private final GrantTaskRepository grantTaskRepository;
  private final IPushNotificationService pushNotificationService;
  private final GrantRepository grantRepository;
  private final DocumentMapper documentMapper;
  private final UnlockRequestHistoryMapper unlockRequestHistoryMapper;
  private final IUnlockRequestRepository iUnlockRequestRepository;
  private final GrantTaskMapper grantTaskMapper;

  @Override
  public List<GrantTask> createCheckListTasks(FtiGrant ftiGrant) {
    List<GrantTask> tasks = new ArrayList<>();
    List<GrantTask> launchedTasks = new ArrayList<>();
    if (ftiGrant != null) {
      Set<AIUser> assignees = getRelatedInvestmentSupportManager(ftiGrant);
      if (assignees != null) {
        for (AIUser assignee : assignees) {
          GrantTask task = new GrantTask();
          task.setConcernedUser(assignee);
          task.setStatus(TaskStatusEnum.NOT_ANSWERED);
          task.setCreationDate(new Date());
          task.setSpecificType(SpecificTaskTypeEnum.GRANT_CHECKLIST_TASK);
          task.setSubject("Checklist de vérification des documents de demande de déblocage");
          task.setRole(GrantTeamRoleEnum.INVESTMENT_SUPPORT_MANAGER);
          tasks.add(task);
        }
        launchedTasks = grantTaskRepository.saveAll(tasks);
        notify(launchedTasks);
      }

      return launchedTasks;
    }
    return null;

  }

  @Override
  public List<GrantTask> createValidationTasks(FtiGrant ftiGrant, GrantTeamRoleEnum role) {
    List<GrantTask> tasks = new ArrayList<>();
    Set<AIUser> assignees = new HashSet<>();
    if (ftiGrant != null) {
      if (role.equals(GrantTeamRoleEnum.FINANCIAL_DIRECTION))
        assignees = getRelatedFinancialDirectors(ftiGrant);
      else if (role.equals(GrantTeamRoleEnum.INVESTMENT_SUPPORT_MANAGER))
        assignees = getRelatedInvestmentSupportManager(ftiGrant);
      else if (role.equals(GrantTeamRoleEnum.GENERAL_MANAGER))
        assignees = getRelatedInvestmentSupportManager(ftiGrant);
      if (assignees != null) {
        for (AIUser assignee : assignees) {
          GrantTask task = new GrantTask();
          task.setConcernedUser(assignee);
          task.setStatus(TaskStatusEnum.NOT_ANSWERED);
          task.setCreationDate(new Date());
          task.setSpecificType(SpecificTaskTypeEnum.GRANT_VALIDATION_TASK);
          task.setSubject(getSubjectByRole(role));
          task.setRole(role);
          tasks.add(task);
        }
      }
      List<GrantTask> launchedTasks = grantTaskRepository.saveAll(tasks);
      notify(launchedTasks);
      return launchedTasks;
    }
    return null;
  }

  private String getSubjectByRole(GrantTeamRoleEnum role) {
    return switch (role) {
      case INVESTMENT_SUPPORT_MANAGER -> "Vérification de la conformité des données";
      case FINANCIAL_DIRECTION -> "Vérification du dossier par la direction financière";
      case GENERAL_MANAGER -> "Validation de l'ordre de virement";
      default -> null;
    };
  }

  @Override
  public List<GrantTask> createOrderGenerationTasks(FtiGrant ftiGrant) {
    List<GrantTask> tasks = new ArrayList<>();
    if (ftiGrant != null) {
      Set<AIUser> assignees = getRelatedFinancialDirectors(ftiGrant);
      for (AIUser assignee : assignees) {
        GrantTask task = new GrantTask();
        task.setConcernedUser(assignee);
        task.setStatus(TaskStatusEnum.NOT_ANSWERED);
        task.setCreationDate(new Date());
        task.setSpecificType(SpecificTaskTypeEnum.GRANT_ORDER_GENERATION_TASK);
        task.setSubject("Génération de l'ordre de virement");
        task.setRole(GrantTeamRoleEnum.FINANCIAL_DIRECTION);
        tasks.add(task);
      }
      List<GrantTask> launchedTasks = grantTaskRepository.saveAll(tasks);
      notify(launchedTasks);
      return launchedTasks;
    }
    return null;
  }

  private void notify(List<GrantTask> grantTasks) {
    Set<AIUser> usersToNotify = grantTasks.stream()
        .map(GrantTask::getConcernedUser)
        .collect(toSet());
    usersToNotify.forEach(user ->
        this.pushNotificationService.pushToUserAfterTransactionCommit(user.getId() + QuestAppTypeEnum.ERP.toString(), "newTask",
            "New Task Received"));
  }


  private Set<AIUser> getRelatedInvestmentSupportManager(FtiGrant grant) {
    return grant.getTeam() != null ? grant.getTeam().getInvestmentSupportManager() : null;
  }

  private Set<AIUser> getRelatedFinancialDirectors(FtiGrant grant) {
    return grant.getTeam().getFinancialDirector();
  }


  @Override
  public FtiGrant getGrantFromMap(Map<FtiGrant, GrantTypeEnum> map) {
    Set<Map.Entry<FtiGrant, GrantTypeEnum>> entrySet = map.entrySet();
    if (!entrySet.isEmpty()) {
      Map.Entry<FtiGrant, GrantTypeEnum> firstEntry = entrySet.iterator().next();
      return firstEntry.getKey();
    }
    return null;
  }

  @Override
  public List<GrantTask> createUploadDocumentTasks(FtiGrant ftiGrant) {
    List<GrantTask> tasks = new ArrayList<>();
    List<GrantTask> launchedTasks = new ArrayList<>();
    if (ftiGrant != null) {
      Set<AIUser> assignees = getRelatedInvestmentSupportManager(ftiGrant);
      if (assignees != null) {
        for (AIUser assignee : assignees) {
          GrantTask task = new GrantTask();
          task.setConcernedUser(assignee);
          task.setStatus(TaskStatusEnum.NOT_ANSWERED);
          task.setCreationDate(new Date());
          task.setSpecificType(SpecificTaskTypeEnum.GRANT_UPLOAD_DOCUMENT_TASK);
          task.setSubject("Improtation des documents");
          task.setRole(GrantTeamRoleEnum.INVESTMENT_SUPPORT_MANAGER);
          tasks.add(task);
        }
        launchedTasks = grantTaskRepository.saveAll(tasks);
        notify(launchedTasks);
      }

      return launchedTasks;
    }
    return null;
  }

  @Override
  public GrantTaskDetailsDto getGrantTaskDetails(Long id) {
    GrantTaskDetailsDto grantTaskDetailsDto = new GrantTaskDetailsDto();
    String projectDecisionNumber = grantRepository.findBenefitGrantDecisionNumberByUnlockRequestHistory_Steps_Tasks_Id(id);
    int unlockRequestStatus = grantTaskRepository.findUnlockRequestStatusByTaskId(id);
    int stepEnumId = grantTaskRepository.findStepNameByTaskId(id);
    GrantProcessStepNameEnum stepName = GrantProcessStepNameEnum.values()[stepEnumId];
    Long stepId = grantTaskRepository.findStepIdByTaskId(id);
    GrantTask task = grantTaskRepository.findById(id).orElse(null);
    List<FtiGrant> grant = grantRepository.findGrantFromTaskId(id);
    grantTaskDetailsDto.setTaskCreationDate(task.getCreationDate());
    grantTaskDetailsDto.setProjectBenefitGrantDecisionNumber(projectDecisionNumber);
    grantTaskDetailsDto.setRequestStatus(unlockRequestStatus);
    grantTaskDetailsDto.setStepName(stepName);
    grantTaskDetailsDto.setTeam(task.getRole().getValue());
    grantTaskDetailsDto.setType(task.getSpecificType());
    if (stepName.equals(GrantProcessStepNameEnum.CHECKLIST_DOCUMENT_VERIFICATION) && unlockRequestStatus == 1) {
      grantTaskDetailsDto.setDocuments(documentMapper.documentListToDocumentDtoList(getCheckListDocuments(grant.get(0), 1)));
    } else if (stepName.equals(GrantProcessStepNameEnum.CHECKLIST_DOCUMENT_VERIFICATION) && unlockRequestStatus == 2)
      grantTaskDetailsDto.setDocuments(documentMapper.documentListToDocumentDtoList(getCheckListDocuments(grant.get(0), 2)));
    grantTaskDetailsDto.setGrantTask(grantTaskMapper.grantTaskToGrantTaskDto(task));

    grantTaskDetailsDto.setIdStep(stepId);
    if (!grant.isEmpty()) {
      grantTaskDetailsDto.setBenefitName(grant.get(0).getBenefitName());
      grantTaskDetailsDto.setGrantId(grant.get(0).getId());
      grantTaskDetailsDto.setBenificiaryName(grant.get(0).getProject().getCompany().getName());
      grantTaskDetailsDto.setRib(grant.get(0).getProject().getCompany().getRib());
      grantTaskDetailsDto.setAmount(grant.get(0).getAmount());
      grantTaskDetailsDto.setFirstSliceAmount(grant.get(0).getFirstSliceAmount());
      grantTaskDetailsDto.setSecondSliceAmount(grant.get(0).getSecondSliceAmount());
      grantTaskDetailsDto.setDoa(grant.get(0).getBenefitGrantDecisionNumber());

    }
    List<UnlockRequestHistory> unlockRequestHistory = iUnlockRequestRepository.findUnlockRequestByTaskId(id);
    grantTaskDetailsDto.setUnlockRequestHistory(unlockRequestHistoryMapper.unlockRequestHistorytoUnlockRequestHistoryDto(unlockRequestHistory.get(0)));
    return grantTaskDetailsDto;
  }

  private List<Document> getCheckListDocuments(FtiGrant grant, int i) {
    List<Document> unlockRequestDocuments = new ArrayList<>();
    if (i == 1) {
      unlockRequestDocuments = grant.getDocuments().stream()
          .filter(document -> document.getFtiGrantStatus().equals(GrantStatusEnum.FIRST_UNLOCK_REQUEST))
          .collect(Collectors.groupingBy(Document::getName, Collectors.maxBy(Comparator.comparing(Document::getUploadDate))))
          .values().stream()
          .flatMap(Optional::stream)
          .collect(Collectors.toCollection(ArrayList::new));
    } else if (i == 2) {
      unlockRequestDocuments = grant.getDocuments().stream()
          .filter(document -> document.getFtiGrantStatus().equals(GrantStatusEnum.SECOND_UNLOCK_REQUEST))
          .collect(Collectors.groupingBy(Document::getName, Collectors.maxBy(Comparator.comparing(Document::getUploadDate))))
          .values().stream()
          .flatMap(Optional::stream)
          .collect(Collectors.toCollection(ArrayList::new));
    }
    Document decisionDocument = grant.getDocuments().stream().filter(document -> document.getFtiGrantStatus().equals(GrantStatusEnum.DECISION)).filter(document -> document.getName().startsWith("DEC")).max(Comparator.comparing(Document::getUploadDate)).get();

    unlockRequestDocuments.add(decisionDocument);
    return unlockRequestDocuments;
  }

}