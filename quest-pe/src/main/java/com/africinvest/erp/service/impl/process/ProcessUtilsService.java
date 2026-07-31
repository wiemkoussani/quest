package com.africinvest.erp.service.impl.process;

import static java.util.stream.Collectors.toList;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.TaskFormFieldsMapper;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.workflow.*;
import com.africinvest.erp.dto.company.CompanyDetailsDto;
import com.africinvest.erp.dto.deal.DealDetailsDto;
import com.africinvest.erp.enumerations.*;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.repository.task.ValidationStepTaskRepository;
import com.africinvest.erp.repository.workflow.*;
import com.africinvest.erp.service.Commons.IPushNotificationService;
import com.africinvest.erp.service.Deal.IDealLifeCycleMailSenderFacadeService;
import com.africinvest.erp.service.Deal.IDynamicDealLifeCycleService;
import com.africinvest.erp.service.process.IProcessInstanceService;
import com.africinvest.erp.service.process.IProcessTasksService;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

@SuppressWarnings("unused")
@Service
@RequiredArgsConstructor
public class ProcessUtilsService {

  final WorkflowInstanceRepository workflowInstanceRepository;
  private final SessionBean sessionBean;
  private final ProcessInstanceRepository processInstanceRepository;
  private final ProcessInstanceReachedStepRepository processInstanceReachedStepRepository;
  private final ProcessInstanceReachedArtifactRepository processInstanceReachedArtifactRepository;
  private final ValidationStepTaskRepository validationStepTaskRepository;
  private final DynamicStatusModificationRequestRepository dynamicStatusModificationRequestRepository;
  private final IDealLifeCycleMailSenderFacadeService iMailSender;
  private final IPushNotificationService pushNotificationService;
  private final IDynamicDealLifeCycleService dynamicDealLifeCycleService;
  private final DocumentRepository documentRepository;
  private final ProcessArtifactInstanceVersionRepository processArtifactInstanceVersionRepository;
  private final TaskFormFieldsMapper taskFormFieldsMapper;
  private final IProcessTasksService processTasksService;
  @Lazy
  private final IProcessInstanceService processInstanceService;


  public static void getPendingReachedArtifacts(ProcessInstanceReachedStep step,
      List<ProcessInstanceReachedStep> result) {
    for (ProcessInstanceReachedArtifact reachedArtifact : step.getProcessInstanceReachedArtifacts()) {
      if (reachedArtifact.getState() == ProcessInstanceArtifactStateEnum.WAITING_FOR_VALIDATION
          || reachedArtifact.getState()
          == ProcessInstanceArtifactStateEnum.WAITING_FOR_UPLOAD) {
        result.add(step);
        break;
      }
    }
  }


  public void sortStepArrayByRank(List<ProcessInstanceReachedStep> reachedSteps) {
    Collections.sort(reachedSteps, (step1, step2) ->
        step1.getProcessStepDefinition().getRank() < step2.getProcessStepDefinition()
            .getRank() ? -1 : 1);
  }

  public void sortStepDefinitionArrayByRank(List<ProcessStepDefinition> stepDefs) {
    Collections.sort(stepDefs, (step1, step2) -> step1.getRank() < step2.getRank() ? -1 : 1);
  }

  public void next(ProcessInstanceReachedStep processInstanceReachedStep) {
    if (hasNeighborArtifactWaiting(processInstanceReachedStep)) {
      unlockWaitingArtifactsByReachedStep(processInstanceReachedStep,
          processInstanceReachedStep.getProcessInstance());
    } else if (allArtifactsAreValidatedOrSkipped(processInstanceReachedStep)) {
      finishStepAndMoveOn(processInstanceReachedStep);
    }
  }

  public boolean hasNeighborArtifactWaiting(
      ProcessInstanceReachedStep processInstanceReachedStep) {
    for (ProcessInstanceReachedArtifact aReachedArtifact : processInstanceReachedStep
        .getProcessInstanceReachedArtifacts()) {
      if (aReachedArtifact.getState() == ProcessInstanceArtifactStateEnum.WAITING_FOR_VALIDATION
          || aReachedArtifact.getState() == ProcessInstanceArtifactStateEnum.WAITING_FOR_UPLOAD) {
        return true;
      }
    }
    return false;
  }

  public void unlockWaitingArtifactsByReachedStep(ProcessInstanceReachedStep reachedStep,
      ProcessInstance processInstance) {
    processInstanceService.resumeProcessInstance(processInstance.getId());
    List<ProcessInstanceReachedStep> firstStepsHasWaitingArtifacts = getFirstWaitingArtifactsFromObsoleteRootStep(
        obsoleteStepsBranchRoot(processInstance, reachedStep));
    if (!firstStepsHasWaitingArtifacts.isEmpty()) {
      for (ProcessInstanceReachedStep step : firstStepsHasWaitingArtifacts) {
        for (ProcessInstanceReachedArtifact aReachedArtifact : step.getProcessInstanceReachedArtifacts()) {

          if (aReachedArtifact.getState() == ProcessInstanceArtifactStateEnum.WAITING_FOR_UPLOAD
              || aReachedArtifact.getState()
              == ProcessInstanceArtifactStateEnum.WAITING_FOR_VALIDATION) {
            aReachedArtifact.setState(ProcessInstanceArtifactStateEnum.PENDING);
            processInstanceReachedArtifactRepository.save(aReachedArtifact);
          }
        }
      }
      processInstanceReachedStepRepository.saveAll(firstStepsHasWaitingArtifacts);
    }
  }

  List<ProcessInstanceReachedStep> getFirstWaitingArtifactsFromObsoleteRootStep(
      ProcessInstanceReachedStep step) {
    List<ProcessInstanceReachedStep> result = new ArrayList<>();
    if (step != null) {
      for (ProcessInstanceReachedStep reachedStep : step.getObsoleteReachedSteps()) {
        getPendingReachedArtifacts(reachedStep, result);
      }
      if (result.isEmpty()) {
        getPendingReachedArtifacts(step, result);
      }
    }
    return result;
  }

  public boolean allArtifactsAreValidatedOrSkipped(
      ProcessInstanceReachedStep processInstanceReachedStep) {
    for (ProcessInstanceReachedArtifact reachedArtifact : processInstanceReachedStep
        .getProcessInstanceReachedArtifacts()) {
      if ((reachedArtifact.getState() != ProcessInstanceArtifactStateEnum.VALIDATED)
          && (reachedArtifact.getState() != ProcessInstanceArtifactStateEnum.SKIPPED)) {
        return false;
      }
    }
    return true;
  }

  public void finishStepAndMoveOn(ProcessInstanceReachedStep reachedStep) {
    reachedStep.setState(ProcessInstanceStepStateEnum.FINISHED);
    processInstanceReachedStepRepository.save(reachedStep);
    ProcessInstance processInstance = reachedStep.getProcessInstance();
    if (allProcessStepAreFinished(processInstance)) {
      processInstance.setState(ProcessInstanceStateEnum.FINISHED);
      if (processInstance.getDynamicStatusModificationRequest() != null) {
        acceptDealStatusModificationRequest(processInstance);
      }
    } else {
      Deal deal = reachedStep.getProcessInstance().getDeal();
      ProcessInstanceReachedStep obsoleteStep = obsoleteStepsBranchRoot(processInstance,
          reachedStep);
      if (hasObsoleteStep(processInstance) && obsoleteStep != null) {
        launchNextObsoleteStepByReachedStep(obsoleteStep, reachedStep, processInstance);
        if (obsoleteBranchFinished(obsoleteStep)) {
          obsoleteStep.getObsoleteReachedSteps().clear();
          processInstanceReachedStepRepository.save(obsoleteStep);
        }

      } else {
        launchNextStepByReachedStep(processInstance, deal, reachedStep);
      }
    }
    this.pushNotificationService.broadcastAfterTransactionCommit(sessionBean.getUser(),
        "refreshProcess");
  }

  ProcessInstanceReachedStep obsoleteStepsBranchRoot(ProcessInstance processInstance,
      ProcessInstanceReachedStep reachedStep) {
    for (ProcessInstanceReachedStep reachedStp : processInstance.getProcessInstanceReachedSteps()) {
      if (reachedStp.getObsoleteReachedSteps() != null) {
        for (ProcessInstanceReachedStep obsoleteReachedStep : reachedStp.getObsoleteReachedSteps()) {
          if (Objects.equals(obsoleteReachedStep.getProcessStepDefinition().getId(),
              reachedStep.getProcessStepDefinition().getId()) && !obsoleteBranchFinished(
              reachedStp)) {
            return reachedStp;
          }
        }
      }

    }
    return null;
  }

  boolean obsoleteBranchFinished(ProcessInstanceReachedStep reachedStep) {
    return !(reachedStep.getState() == ProcessInstanceStepStateEnum.OBSOLETE
        || reachedStep.getState() == ProcessInstanceStepStateEnum.PENDING);

  }

  public boolean allProcessStepAreFinished(ProcessInstance processInstance) {
    if (processInstance.getProcessInstanceReachedSteps().size()
        != processInstance.getProcessDefinition().getSteps()
        .size()) {
      return false;
    }
    for (ProcessInstanceReachedStep reachedStep : processInstance.getProcessInstanceReachedSteps()) {
      if (reachedStep.getState() != ProcessInstanceStepStateEnum.FINISHED) {
        return false;
      }
    }
    return true;
  }

  public void acceptDealStatusModificationRequest(ProcessInstance processInstance) {
    DynamicStatusModificationRequest dynamicStatusModificationRequest = dynamicStatusModificationRequestRepository
        .findById(processInstance.getDynamicStatusModificationRequest().getId()).orElse(null);
    Deal deal = processInstance.getDeal();
    WorkflowInstance workflowInstance = deal.getDynamicLifeCycle().getWorkflowInstance();
    workflowInstance.setCurrentStatus(
        processInstance.getDynamicStatusModificationRequest().getTransitionItem().getDestination());
    workflowInstance.getHistory().put(
        processInstance.getDynamicStatusModificationRequest().getTransitionItem().getDestination()
            .getLabel(),
        new Date());
    dynamicStatusModificationRequest.setValidated(true);
    dynamicStatusModificationRequestRepository.save(dynamicStatusModificationRequest);
    workflowInstanceRepository.save(workflowInstance);
    iMailSender.sendEmailDealStatusChanged(deal.getId(),
        processInstance.getDynamicStatusModificationRequest().getTransitionItem().getDestination()
            .getLabel());
    dynamicDealLifeCycleService.manageCompanyStatus(deal);
    dynamicDealLifeCycleService.manageCoinvDeal(deal, workflowInstance);
  }

  public boolean hasObsoleteStep(ProcessInstance processInstance) {
    for (ProcessInstanceReachedStep aReachedStep : processInstance.getProcessInstanceReachedSteps()) {
      if ((aReachedStep.getState() == ProcessInstanceStepStateEnum.OBSOLETE)) {
        return true;
      }
    }
    return false;
  }

  public void launchNextObsoleteStepByReachedStep(ProcessInstanceReachedStep rejectedStep,
      ProcessInstanceReachedStep reachedStep, ProcessInstance processInstance) {
    List<ProcessInstanceReachedStep> reachedSteps;
    if (reachedStep.equals(rejectedStep)) {
      reachedSteps = fetchFirstObsoleteStepsToLaunch(rejectedStep.getObsoleteReachedSteps(),
          processInstance).stream().filter(
          reachedStep1 -> !Objects.equals(reachedStep1.getProcessStepDefinition().getId(),
              rejectedStep.getProcessStepDefinition().getId())).collect(toList());
    } else {
      reachedSteps = fetchFirstObsoleteStepFromReachedStep(rejectedStep, reachedStep);
    }
    if (reachedSteps.isEmpty()) {
      unlockWaitingArtifactsByReachedStep(reachedStep, processInstance);
    } else {
      for (ProcessInstanceReachedStep aReachedStep : reachedSteps) {
        if (allPreviousObsoleteStepsAreValidated(aReachedStep, rejectedStep)) {
          aReachedStep.setState(ProcessInstanceStepStateEnum.PENDING);
          processInstance.setState(ProcessInstanceStateEnum.IN_PROGRESS);
          processTasksService.launchObsoleteTasks(aReachedStep, processInstance.getDeal());

          boolean noObsoleteStepRemaining = fetchFirstObsoleteStepFromReachedStep(rejectedStep,
              reachedStep).isEmpty();
          if (noObsoleteStepRemaining) {
            unlockWaitingArtifactsByReachedStep(reachedStep, processInstance);
          }
        }

      }
    }
  }

  public void launchNextStepByReachedStep(ProcessInstance processInstance, Deal deal,
      ProcessInstanceReachedStep reachedStep) {
    List<ProcessStepDefinition> nextSteps = fetchNextStepDefinitionToLaunchByReachedStep(
        processInstance, reachedStep);
    List<ProcessInstanceReachedStep> reachedSteps = moveProcessToNextSteps(processInstance,
        nextSteps);
    sortStepArrayByRank(reachedSteps);
    processTasksService.launchTasks(reachedSteps, deal);
  }

  List<ProcessInstanceReachedStep> fetchFirstObsoleteStepsToLaunch(
      List<ProcessInstanceReachedStep> obsoleteSteps, ProcessInstance processInstance) {
    Set<ProcessInstanceReachedStep> result;
    List<ProcessStepDefinition> firstStepsDefs = getFirstStepsDefs(
        processInstance.getProcessDefinition()).stream().collect(toList());
    result = fetchFirstObsoleteStepOfBranch(firstStepsDefs, obsoleteSteps);
    return result.stream().collect(toList());
  }

  Set<ProcessInstanceReachedStep> fetchFirstObsoleteStepOfBranch(
      List<ProcessStepDefinition> stepsDefs, List<ProcessInstanceReachedStep> obsoleteSteps) {
    Set<ProcessInstanceReachedStep> result = new HashSet<>();
    for (ProcessStepDefinition stepDefinition : stepsDefs) {
      for (ProcessInstanceReachedStep obsoleteStep : obsoleteSteps) {
        if (obsoleteStep.getProcessStepDefinition().getId().equals(stepDefinition.getId())) {
          result.add(obsoleteStep);
          break;
        } else {
          result.addAll(fetchFirstObsoleteStepOfBranch(stepDefinition.getNextStepDefinitions(),
              obsoleteSteps));
        }

      }

    }
    return result;
  }

  public List<ProcessInstanceReachedStep> fetchFirstObsoleteStepFromReachedStep(
      ProcessInstanceReachedStep rejectedStep, ProcessInstanceReachedStep reachedStep) {
    Set<ProcessInstanceReachedStep> result = new HashSet<>();

    if (reachedStep.getState() == ProcessInstanceStepStateEnum.OBSOLETE) {
      result.add(reachedStep);
      return result.stream().collect(toList());
    } else {
      result.addAll(nextObsoleteStepByRejectedStepAndReachedStep(rejectedStep,
          reachedStep.getProcessStepDefinition()));
    }
    return result.stream().collect(toList());
  }

  boolean allPreviousObsoleteStepsAreValidated(ProcessInstanceReachedStep aReachedStep,
      ProcessInstanceReachedStep rejectedStep) {
    Set<ProcessStepDefinition> previousSteps = getAllPreviousSteps(
        aReachedStep.getProcessStepDefinition());
    for (ProcessStepDefinition processStepDefinition : previousSteps) {
      for (ProcessInstanceReachedStep obsoleteStep : rejectedStep.getObsoleteReachedSteps()) {
        if (obsoleteStep.getProcessStepDefinition().getId().equals(processStepDefinition.getId())
            && obsoleteStep.getState() != ProcessInstanceStepStateEnum.FINISHED) {
          return false;
        }
      }
    }
    return true;
  }

  public List<ProcessStepDefinition> fetchNextStepDefinitionToLaunchByReachedStep(
      ProcessInstance processInstance, ProcessInstanceReachedStep reachedStep) {
    Set<ProcessStepDefinition> result = new HashSet<>();
    result.addAll(getFirstStepsDefs(processInstance.getProcessDefinition()));
    result = new HashSet<>();
    for (ProcessStepDefinition aProcessStepDefinition : processInstance.getProcessDefinition()
        .getSteps()) {
      if (Objects.equals(aProcessStepDefinition.getId(), reachedStep.getProcessStepDefinition().getId())) {
        for (ProcessStepDefinition nextStep : aProcessStepDefinition.getNextStepDefinitions()) {
          if (allPreviousStepsAreValidated(nextStep, processInstance)) {
            result.add(nextStep);
          }
        }
      }
    }

    return result.stream().collect(toList());
  }

  public List<ProcessInstanceReachedStep> moveProcessToNextSteps(ProcessInstance processInstance,
      List<ProcessStepDefinition> nextStepsDefinition) {
    List<ProcessInstanceReachedStep> reachedSteps = new ArrayList<>();
    for (ProcessStepDefinition nextStepDefinition : nextStepsDefinition) {
      ProcessInstanceReachedStep reachedStep = new ProcessInstanceReachedStep();

      reachedStep.setProcessStepDefinition(nextStepDefinition);
      reachedStep.setProcessInstance(processInstance);
      if (nextStepDefinition.getType().equals(StepTypeEnum.DOCUMENTS)) {
        for (ProcessArtifactDefinition aProcessArtifactDefinition : nextStepDefinition
            .getProcessArtifactDefinitions()) {
          ProcessInstanceReachedArtifact reachedArtifact = new ProcessInstanceReachedArtifact();
          reachedArtifact.setProcessArtifactDefinition(aProcessArtifactDefinition);
          reachedArtifact.setProcessInstanceReachedStep(reachedStep);
          reachedStep.addProcessInstanceReachedArtifact(reachedArtifact);
        }
        processInstanceReachedArtifactRepository.saveAll(
            reachedStep.getProcessInstanceReachedArtifacts());

      } else if (nextStepDefinition.getType().equals(StepTypeEnum.MANDATORY_FIELDS_fORM)) {
        ProcessInstanceReachedFieldsForm reachedFieldsForm = new ProcessInstanceReachedFieldsForm();
        reachedFieldsForm.setProcessMandatoryFieldsDefinition(
            nextStepDefinition.getProcessMandatoryFieldsDefinition());
        reachedFieldsForm.setProcessInstanceReachedStep(reachedStep);
        reachedStep.setProcessInstanceReachedFieldsForm(reachedFieldsForm);

      } else if (nextStepDefinition.getType().equals(StepTypeEnum.CHECKLIST)) {
        ProcessInstanceReachedCheckList reachedCheckList = new ProcessInstanceReachedCheckList();
        reachedCheckList.setProcessChecklistDefinition(
            nextStepDefinition.getProcessChecklistDefinition());
        reachedCheckList.setProcessInstanceReachedStep(reachedStep);
        reachedStep.setProcessInstanceReachedCheckList(reachedCheckList);

      }
      processInstanceReachedStepRepository.save(reachedStep);
      processInstance.addProcessInstanceReachedStep(reachedStep);
      reachedSteps.add(reachedStep);
      if (processInstance.getState() != ProcessInstanceStateEnum.IN_PROGRESS) {
        processInstance.setState(ProcessInstanceStateEnum.IN_PROGRESS);
      }
      processInstanceRepository.save(processInstance);
    }
    return reachedSteps;
  }


  public Set<ProcessStepDefinition> getFirstStepsDefs(ProcessDefinition processDefinition) {
    Set<ProcessStepDefinition> result = new HashSet<>();
    for (ProcessStepDefinition processStepDefinition : processDefinition.getSteps()) {
      List<ProcessStepDefinition> previousSteps = getPreviousSteps(processStepDefinition);
      if (previousSteps.isEmpty()) {
        result.add(processStepDefinition);
      }
    }
    return result;
  }

  List<ProcessInstanceReachedStep> nextObsoleteStepByRejectedStepAndReachedStep(
      ProcessInstanceReachedStep rejectedStep, ProcessStepDefinition stepDefinition) {
    Set<ProcessInstanceReachedStep> result = new HashSet<>();
    for (ProcessStepDefinition nextStep : stepDefinition.getNextStepDefinitions()) {
      if (nextStep.getId().equals(rejectedStep.getProcessStepDefinition().getId())
          && rejectedStep.getState() == ProcessInstanceStepStateEnum.OBSOLETE) {
        result.add(rejectedStep);
      } else {
        for (ProcessInstanceReachedStep stepObsolete : rejectedStep.getObsoleteReachedSteps()) {

          if (stepObsolete.getProcessStepDefinition().getId().equals(nextStep.getId())
              && stepObsolete.getState() == ProcessInstanceStepStateEnum.OBSOLETE) {
            result.add(stepObsolete);
            break;
          } else {
            result.addAll(nextObsoleteStepByRejectedStepAndReachedStep(rejectedStep, nextStep));
          }
        }
      }
    }
    return result.stream().collect(toList());
  }

  public Set<ProcessStepDefinition> getAllPreviousSteps(ProcessStepDefinition step) {
    Set<ProcessStepDefinition> result = new HashSet<>();
    List<ProcessStepDefinition> prevousSteps = getPreviousSteps(step);
    result.addAll(prevousSteps);
    for (ProcessStepDefinition prevStep : prevousSteps) {
      result.addAll(getAllPreviousSteps(prevStep));
    }

    return result;

  }

  public List<ProcessStepDefinition> getPreviousSteps(ProcessStepDefinition step) {
    List<ProcessStepDefinition> result = new ArrayList<>();
    List<ProcessStepDefinition> allSteps = step.getProcessDefinition().getSteps();
    for (ProcessStepDefinition stp : allSteps) {
      if (stp.getNextStepDefinitions().contains(step)) {
        result.add(stp);
      }
    }
    return result;
  }

  public TaskFormFields toTaskFormFields(DealDetailsDto relatedDealInfos, CompanyDetailsDto relatedCompanyInfos) {
    TaskFormFields taskFormFields = new TaskFormFields();
    taskFormFields.setDealFields(taskFormFieldsMapper.dealDetailsDtoToTaskFormDealFields(relatedDealInfos));
    taskFormFields.setCompanyFields(taskFormFieldsMapper.companyDetailsDtoToTaskFormCompanyFields(relatedCompanyInfos));
    return taskFormFields;
  }

  public boolean allPreviousStepsAreValidated(ProcessStepDefinition step,
      ProcessInstance processInstance) {

    List<ProcessStepDefinition> previousSteps = getPreviousSteps(step);
    for (ProcessStepDefinition previousStep : previousSteps) {
      ProcessInstanceReachedStep reachedStep = processInstanceReachedStepRepository.findProcessInstanceReachedStepByProcessStepDefinitionAndProcessInstance(
          previousStep, processInstance);
      if (reachedStep == null || !reachedStep.getState()
          .equals(ProcessInstanceStepStateEnum.FINISHED)) {
        return false;
      }
    }
    return true;
  }

  public void deleteUnansweredValidationTask(
      ProcessInstanceReachedStep processInstanceReachedStep) {
    List<ValidationStepTask> validationStepTasks = new ArrayList<>(
        processInstanceReachedStep.getValidationStepTasks().
            stream().filter(validationStepTask -> validationStepTask.getStatus()
                .equals(TaskStatusEnum.NOT_ANSWERED)).collect(toList()));
    processInstanceReachedStep.getValidationStepTasks().removeAll(validationStepTasks);
    validationStepTaskRepository.deleteAll(validationStepTasks);
  }

  public void update(Long id, List<Long> recentVersionsIdList) {
    List<Document> recentList = (List<Document>) documentRepository.findAllById(
        recentVersionsIdList);
    Document replaced = documentRepository.findById(id).orElse(null);
    replaced.setObsolete(true);
    ProcessArtifactInstanceVersion version = processArtifactInstanceVersionRepository.findByDocument(
        replaced);
    version.getDocumentList().addAll(recentList);
  }

  public ProcessInstanceReachedArtifact getReachedArtifactByDocument(Document replaced) {
    ProcessArtifactInstanceVersion version = processArtifactInstanceVersionRepository.findByDocument(
        replaced);
    return processInstanceReachedArtifactRepository.findByVersion(version);
  }
}
