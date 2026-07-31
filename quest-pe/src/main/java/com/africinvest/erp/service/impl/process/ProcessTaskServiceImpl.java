package com.africinvest.erp.service.impl.process;

import static java.util.stream.Collectors.toSet;

import com.africinvest.erp.converters.mappers.CompanyMapper;
import com.africinvest.erp.converters.mappers.DealOverviewMapper;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.*;
import com.africinvest.erp.dto.task.*;
import com.africinvest.erp.enumerations.*;
import com.africinvest.erp.exception.AfricinvestEntitySummaryNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.task.*;
import com.africinvest.erp.repository.workflow.*;
import com.africinvest.erp.service.Commons.IPushNotificationService;
import com.africinvest.erp.service.impl.Commons.TaskFactory;
import com.africinvest.erp.service.impl.Commons.TaskFactoryService;
import com.africinvest.erp.service.process.IProcessDealDataIntegrityService;
import com.africinvest.erp.service.process.IProcessDealStaticFieldsDataIntegrityService;
import com.africinvest.erp.service.process.IProcessFieldsFormTasksService;
import com.africinvest.erp.service.process.IProcessTasksService;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class ProcessTaskServiceImpl implements IProcessTasksService {

  private final DealRepository dealRepository;
  private final ProcessInstanceReachedStepRepository processInstanceReachedStepRepository;
  private final ProcessInstanceReachedFieldsFormRepository processInstanceReachedFieldsFormRepository;
  private final ProcessInstanceReachedChecklistRepository processInstanceReachedChecklistRepository;
  private final ProcessInstanceReachedArtifactRepository processInstanceReachedArtifactRepository;
  private final UploadArtifactTaskRepository uploadArtifactTaskRepository;
  private final ValidationStepTaskRepository validationStepTaskRepository;
  private final FillFieldsFormTaskRepository fillFieldsFormTaskRepository;
  private final ChecklistTaskRepository checklistTaskRepository;
  private final ChecklistDataRepository checklistDataRepository;
  private final TaskFactoryService taskFactoryService;
  private final CompanyMapper companyMapper;
  private final DealOverviewMapper dealOverviewMapper;
  @Lazy
  private final IProcessFieldsFormTasksService processFieldsFormTasksService;
  private final IPushNotificationService pushNotificationService;
  @Lazy
  private final ProcessUtilsService processUtilsService;
  private final IProcessDealDataIntegrityService processDealDataIntegrityService;
  private final IProcessDealStaticFieldsDataIntegrityService processDealStaticFieldsDataIntegrityService;
  private final ValidationFieldsFormTaskRepository validationFieldsFormTaskRepository;
  private final ValidationChecklistTaskRepository validationChecklistTaskRepository;
  private final ValidationArtifactTaskRepository validationArtifactTaskRepository;
  private final TaskFormFieldsRepository taskFormFieldsRepository;


  @Override
  public void launchTasks(List<ProcessInstanceReachedStep> reachedSteps, Deal deal) {
    for (ProcessInstanceReachedStep reachedStep : reachedSteps) {
      ProcessStepDefinition stepDefinition = reachedStep.getProcessStepDefinition();
      if (stepDefinition.getType() == StepTypeEnum.DOCUMENTS) {
        List<UploadArtifactTask> uploadArtifactTaskList = new ArrayList<>();
        for (ProcessInstanceReachedArtifact aReachedArtifact : reachedStep.getProcessInstanceReachedArtifacts()) {
          uploadArtifactTaskList.addAll(createUploadArtifactTasks(deal, aReachedArtifact));
        }
        uploadArtifactTaskRepository.saveAll(uploadArtifactTaskList);
        notify(uploadArtifactTaskList);
        processInstanceReachedArtifactRepository.saveAll(
            reachedStep.getProcessInstanceReachedArtifacts());
      } else if (stepDefinition.getType() == StepTypeEnum.VALIDATION) {
        List<ValidationStepTask> validationStepTaskList = createValidationStepTasks(reachedStep,
            deal, stepDefinition);
        validationStepTaskRepository.saveAll(validationStepTaskList);
        reachedStep.addAllValidationStepTask(validationStepTaskList);
        processInstanceReachedStepRepository.save(reachedStep);
      } else if (stepDefinition.getType() == StepTypeEnum.MANDATORY_FIELDS_fORM) {
        List<FillFieldsFormTask> fillFieldsFormTasks = createFillFieldsFormTasks(reachedStep, deal,
            stepDefinition, null, false,
            null);
        fillFieldsFormTaskRepository.saveAll(fillFieldsFormTasks);
        reachedStep.getProcessInstanceReachedFieldsForm()
            .addAllFieldsFormTasks(fillFieldsFormTasks);
        processInstanceReachedFieldsFormRepository.save(
            reachedStep.getProcessInstanceReachedFieldsForm());
        if (!fillFieldsFormTasks.isEmpty()) {
          fillFieldsFormTasks.forEach(fillFieldsFormTask -> {
            if (!fillFieldsFormTask.isActive()) {
              TaskFormFieldsDto taskFormFieldsDto = new TaskFormFieldsDto();
              taskFormFieldsDto.setDealDetails(dealOverviewMapper.dealToDealDetailsDto(deal));
              taskFormFieldsDto.setCompanyDetails(
                  companyMapper.companyToCompanyDetailsDto(deal.getCompany()));
              try {
                processFieldsFormTasksService.respondFieldsFormTask(fillFieldsFormTask.getId(), taskFormFieldsDto);
              } catch (AfricinvestEntitySummaryNotFoundException | DealNotFoundException e) {
                throw new RuntimeException(e);
              }
            }
          });
        }
      } else if (stepDefinition.getType() == StepTypeEnum.CHECKLIST) {
        List<ChecklistTask> checklistTasks = createChecklistTasks(reachedStep, deal,
            stepDefinition, false, null, null);
        checklistTaskRepository.saveAll(checklistTasks);
        reachedStep.getProcessInstanceReachedCheckList().addAllChecklistTasks(checklistTasks);
        processInstanceReachedChecklistRepository.save(
            reachedStep.getProcessInstanceReachedCheckList());

      }
    }
  }

  @Override
  public List<UploadArtifactTask> createUploadArtifactTasks(Deal deal,
      ProcessInstanceReachedArtifact aReachedArtifact) {
    TaskFactory<UploadArtifactTaskFactoryWrapper> taskFactory = new TaskFactory<>(
        taskFactoryService);
    UploadArtifactTask uploadArtifactTask;
    UploadArtifactTaskFactoryWrapper uploadTaskWrapper;
    List<UploadArtifactTask> result = new ArrayList<>();
    for (TeamMemberInstance aDealTeamAffectation : deal.getDynamicDealTeam().getTeamMembers()) {
      if (aReachedArtifact.getProcessArtifactDefinition().getUploaders()
          .contains(aDealTeamAffectation.getTeamMember())) {
        uploadTaskWrapper = new UploadArtifactTaskFactoryWrapper(aReachedArtifact,
            aDealTeamAffectation);
        uploadArtifactTask = (UploadArtifactTask) taskFactory
            .createTask(SpecificTaskTypeEnum.UPLOAD_ARTIFACT_TASK, uploadTaskWrapper);
        aReachedArtifact.addUploadArtifactTask(uploadArtifactTask);

        UploadArtifactTask finalUploadArtifactTask = uploadArtifactTask;
        Optional<UploadArtifactTask> uploadTask = result.stream().filter(task ->
            task.getConcernedUser().getConcreteUser().getId()
                .equals(finalUploadArtifactTask.getConcernedUser().getConcreteUser().getId())
                &&
                task.getProcessInstanceReachedArtifact().getProcessArtifactDefinition().getId()
                    .equals(finalUploadArtifactTask.getProcessInstanceReachedArtifact()
                        .getProcessArtifactDefinition().getId())).findFirst();
        if (uploadTask.isEmpty()) {
          result.add(uploadArtifactTask);
        }
      }
    }
    return result;
  }

  @Override
  public List<ValidationStepTask> createValidationStepTasks(ProcessInstanceReachedStep reachedStep,
      Deal deal,
      ProcessStepDefinition stepDefinition) {
    TaskFactory<ValidationStepTaskFactoryWrapper> taskFactory = new TaskFactory<>(
        taskFactoryService);
    ValidationStepTask validationStepTask;
    ValidationStepTaskFactoryWrapper validationStepTaskWrapper;
    List<ValidationStepTask> result = new ArrayList<>();
    for (TeamMemberInstance aDealTeamAffectation : deal.getDynamicDealTeam().getTeamMembers()) {
      if (stepDefinition.getValidators().contains(aDealTeamAffectation.getTeamMember())) {
        validationStepTaskWrapper = new ValidationStepTaskFactoryWrapper(reachedStep,
            aDealTeamAffectation);
        validationStepTask = (ValidationStepTask) taskFactory
            .createTask(SpecificTaskTypeEnum.VALIDATION_STEP_TASK, validationStepTaskWrapper);
        ValidationStepTask finalValidationStepTask = validationStepTask;
        Optional<ValidationStepTask> validationTaskOptional = result.stream().filter(task ->
            task.getValidator().getConcreteUser().getId()
                .equals(finalValidationStepTask.getValidator().getConcreteUser().getId())
                &&
                task.getProcessInstanceReachedStep().getProcessStepDefinition().getId().equals(
                    finalValidationStepTask.getProcessInstanceReachedStep()
                        .getProcessStepDefinition().getId())).findFirst();
        if (validationTaskOptional.isEmpty()) {
          result.add(validationStepTask);
        }
      }
    }
    return result;
  }

  @Override
  public List<FillFieldsFormTask> createFillFieldsFormTasks(ProcessInstanceReachedStep reachedStep,
      Deal deal,
      ProcessStepDefinition stepDefinition, String reasonOfRejection, Boolean fromRejection,
      TaskFormFields taskFormFields) {
    TaskFactory<FillFieldsFormTaskFactoryWrapper> taskFactory = new TaskFactory<>(
        taskFactoryService);
    FillFieldsFormTask fillFieldsFormTask;
    FillFieldsFormTaskFactoryWrapper fillFieldsFormTaskFactoryWrapper;
    List<FillFieldsFormTask> result = new ArrayList<>();
    Deal domDeal = dealRepository.findById(deal.getId()).orElse(null);
    FillFieldsFormTask formTask = new FillFieldsFormTask();
    formTask.setProcessInstanceFieldsForm(reachedStep.getProcessInstanceReachedFieldsForm());
    if (!processDealStaticFieldsDataIntegrityService.getNotFilledMandatoryFields(formTask, null, domDeal).isEmpty() ||
        !processDealDataIntegrityService.getNotFilledCompanyKeyDates(formTask, null, domDeal).isEmpty() ||
        !processDealDataIntegrityService.getNotFilledDealMainTerms(formTask, null, domDeal).isEmpty() ||
        !processDealDataIntegrityService.getNotFilledDynamicICApprovalMandatoryFields(formTask, null, domDeal).isEmpty() ||
        !processDealDataIntegrityService.getNotFilledDynamicSubICApprovalMandatoryFields(formTask, null, domDeal).isEmpty() ||
        !processDealDataIntegrityService.areMandatoryCustomKeyFiguresFilled(formTask, domDeal, null) ||
        !processDealDataIntegrityService.areMandatoryCustomValuationFilled(formTask, domDeal, null) ||
        !processDealDataIntegrityService.areMandatoryCustomDealOverviewFilled(formTask, domDeal, null) ||
        !processDealDataIntegrityService.areMandatoryCustomDealInfoFilled(formTask, domDeal, null)
    ) {
      for (TeamMemberInstance aDealTeamAffectation : deal.getDynamicDealTeam().getTeamMembers()) {
        if (stepDefinition.getProcessMandatoryFieldsDefinition().getAssignees()
            .contains(aDealTeamAffectation.getTeamMember())) {
          fillFieldsFormTaskFactoryWrapper = new FillFieldsFormTaskFactoryWrapper(reachedStep,
              aDealTeamAffectation);
          fillFieldsFormTask = (FillFieldsFormTask) taskFactory
              .createTask(SpecificTaskTypeEnum.FILL_MANDATORY_FIELDS_FORM_TASK,
                  fillFieldsFormTaskFactoryWrapper);
          fillFieldsFormTask.setFromRejection(fromRejection);
          fillFieldsFormTask.setReasonOfRejection(reasonOfRejection);
          fillFieldsFormTask.setTaskFormFields(taskFormFields);
          FillFieldsFormTask finalFillFieldsFormTask = fillFieldsFormTask;
          Optional<FillFieldsFormTask> fieldsFormTask = result.stream().filter(task ->
              task.getConcernedUser().getConcreteUser().getId()
                  .equals(finalFillFieldsFormTask.getConcernedUser().getConcreteUser().getId()) &&
                  task.getProcessInstanceFieldsForm().getProcessMandatoryFieldsDefinition().getId()
                      .equals(finalFillFieldsFormTask.getProcessInstanceFieldsForm()
                          .getProcessMandatoryFieldsDefinition().getId())).findFirst();
          if (fieldsFormTask.isEmpty()) {
            result.add(fillFieldsFormTask);
          }
        }
      }
    } else {
      for (TeamMemberInstance aDealTeamAffectation : deal.getDynamicDealTeam().getTeamMembers()) {
        if (stepDefinition.getProcessMandatoryFieldsDefinition().getAssignees()
            .contains(aDealTeamAffectation.getTeamMember())) {
          fillFieldsFormTaskFactoryWrapper = new FillFieldsFormTaskFactoryWrapper(reachedStep,
              aDealTeamAffectation);
          fillFieldsFormTask = (FillFieldsFormTask) taskFactory
              .createTask(SpecificTaskTypeEnum.FILL_MANDATORY_FIELDS_FORM_TASK,
                  fillFieldsFormTaskFactoryWrapper);
          fillFieldsFormTask.setFromRejection(fromRejection);
          fillFieldsFormTask.setReasonOfRejection(reasonOfRejection);
          if (!fromRejection) {
            fillFieldsFormTask.setActive(false);
          } else if (taskFormFields != null) {
            fillFieldsFormTask.setTaskFormFields(taskFormFields);
          }

          FillFieldsFormTask finalFillFieldsFormTask = fillFieldsFormTask;
          Optional<FillFieldsFormTask> fieldsFormTask = result.stream().filter(task ->
              task.getConcernedUser().getConcreteUser().getId()
                  .equals(finalFillFieldsFormTask.getConcernedUser().getConcreteUser().getId()) &&
                  task.getProcessInstanceFieldsForm().getProcessMandatoryFieldsDefinition().getId()
                      .equals(finalFillFieldsFormTask.getProcessInstanceFieldsForm()
                          .getProcessMandatoryFieldsDefinition().getId())).findFirst();
          if (fieldsFormTask.isEmpty()) {
            result.add(fillFieldsFormTask);
          }
        }
      }

    }
    return result;
  }

  @Override
  public List<ChecklistTask> createChecklistTasks(ProcessInstanceReachedStep reachedStep,
      Deal deal, ProcessStepDefinition stepDefinition, Boolean fromRejection,
      ChecklistData rejectedCheckListData, String reasonOfRejection) {

    TaskFactory<ChecklistTaskFactoryWrapper> taskFactory = new TaskFactory<>(
        taskFactoryService);
    ChecklistTask checklistTask;
    ChecklistTaskFactoryWrapper checklistTaskFactoryWrapper;
    List<ChecklistTask> result = new ArrayList<>();
    for (TeamMemberInstance aDealTeamAffectation : deal.getDynamicDealTeam().getTeamMembers()) {
      if (stepDefinition.getProcessChecklistDefinition().getAssignees()
          .contains(aDealTeamAffectation.getTeamMember())) {
        checklistTaskFactoryWrapper = new ChecklistTaskFactoryWrapper(reachedStep,
            aDealTeamAffectation);
        checklistTask = (ChecklistTask) taskFactory
            .createTask(SpecificTaskTypeEnum.CHECKLIST_TASK, checklistTaskFactoryWrapper);

        checklistTask.setFromRejection(fromRejection);
        if (rejectedCheckListData != null) {
          checklistTask.setChecklistData(rejectedCheckListData);
        } else {
          List<ChecklistData> checklistDataList = checklistDataRepository.findAllByChecklistInstance_IdAndWorkflowInstance_IdOrderById(
              stepDefinition.getProcessChecklistDefinition().getChecklistInstance().getId(),
              deal.getDynamicLifeCycle().getWorkflowInstance().getId()
          );
          if (!checklistDataList.isEmpty()) {
            checklistTask.setChecklistData(checklistDataList.get(0));
          }
        }

        checklistTask.setReasonOfRejection(reasonOfRejection);
        ChecklistTask finalChecklistTask = checklistTask;
        Optional<ChecklistTask> checklistTaskOptional = result.stream().filter(task ->
            task.getConcernedUser().getConcreteUser().getId()
                .equals(finalChecklistTask.getConcernedUser().getConcreteUser().getId())
                &&
                task.getProcessInstanceReachedCheckList().getProcessChecklistDefinition().getId()
                    .equals(finalChecklistTask.getProcessInstanceReachedCheckList()
                        .getProcessChecklistDefinition().getId())).findFirst();
        if (checklistTaskOptional.isEmpty()) {
          result.add(checklistTask);
        }

      }
    }
    return result;
  }

  @Override
  public void launchObsoleteTasks(ProcessInstanceReachedStep reachedStep, Deal deal) {
    ProcessStepDefinition stepDefinition = reachedStep.getProcessStepDefinition();

    if (stepDefinition.getType().equals(StepTypeEnum.DOCUMENTS)) {
      for (ProcessInstanceReachedArtifact aReachedArtifact : reachedStep.getProcessInstanceReachedArtifacts()) {
        if (aReachedArtifact.getState() == ProcessInstanceArtifactStateEnum.OBSOLETE) {
          aReachedArtifact.setState(ProcessInstanceArtifactStateEnum.PENDING);

          List<UploadArtifactTask> uploadArtifactTaskList = createUploadArtifactTasks(deal,
              aReachedArtifact);
          uploadArtifactTaskRepository.saveAll(uploadArtifactTaskList);
        }
      }
      processInstanceReachedArtifactRepository.saveAll(
          reachedStep.getProcessInstanceReachedArtifacts());
    } else if (stepDefinition.getType().equals(StepTypeEnum.VALIDATION)) {
      List<ValidationStepTask> validationStepTaskList = createValidationStepTasks(reachedStep, deal,
          stepDefinition);
      validationStepTaskRepository.saveAll(validationStepTaskList);
      reachedStep.addAllValidationStepTask(validationStepTaskList);
    } else if (stepDefinition.getType().equals(StepTypeEnum.MANDATORY_FIELDS_fORM)) {
      TaskFormFields taskFormFields = processUtilsService.toTaskFormFields(
          dealOverviewMapper.dealToDealDetailsDto(deal),
          companyMapper.companyToCompanyDetailsDto(deal.getCompany()));
      taskFormFields = taskFormFieldsRepository.save(taskFormFields);
      List<FillFieldsFormTask> fillFieldsFormTasks = createFillFieldsFormTasks(reachedStep, deal,
          stepDefinition, null, true,
          taskFormFields);
      fillFieldsFormTaskRepository.saveAll(fillFieldsFormTasks);
      reachedStep.getProcessInstanceReachedFieldsForm().addAllFieldsFormTasks(fillFieldsFormTasks);
      processInstanceReachedFieldsFormRepository.save(
          reachedStep.getProcessInstanceReachedFieldsForm());
      fillFieldsFormTasks.forEach(fillFieldsFormTask -> {
        if (!fillFieldsFormTask.isActive()) {
          fillFieldsFormTask.setActive(true);

        }
      });
    } else if (stepDefinition.getType() == StepTypeEnum.CHECKLIST) {
      List<ChecklistTask> checklistTasks = createChecklistTasks(reachedStep, deal, stepDefinition,
          false, null, null);
      checklistTaskRepository.saveAll(checklistTasks);
      reachedStep.getProcessInstanceReachedCheckList().addAllChecklistTasks(checklistTasks);
      processInstanceReachedChecklistRepository.save(
          reachedStep.getProcessInstanceReachedCheckList());

    }
    processInstanceReachedStepRepository.save(reachedStep);


  }

  public void notify(List<UploadArtifactTask> uploadArtifactTaskList) {
    Set<AIUser> usersToNotify = uploadArtifactTaskList.stream()
        .map(uploadArtifactTask -> uploadArtifactTask.getConcernedUser().getConcreteUser())
        .collect(toSet());
    usersToNotify.forEach(user ->
        this.pushNotificationService.pushToUserAfterTransactionCommit(user.getId() + QuestAppTypeEnum.ERP.toString(), "newTask",
            "New Task Received"));
  }

  @Override
  public void deleteUselessValidationRequest(FillFieldsFormTask fillFieldsFormTask) {
    List<ValidationFieldsFormTask> tasksToDelete = new ArrayList<>();
    for (ValidationFieldsFormTask aValidationTask : fillFieldsFormTask.getValidationFieldsFormTasks()) {
      if (aValidationTask.getStatus().equals(TaskStatusEnum.NOT_ANSWERED)) {
        tasksToDelete.add(aValidationTask);
      }
    }
    fillFieldsFormTask.getValidationFieldsFormTasks().removeAll(tasksToDelete);
    validationFieldsFormTaskRepository.deleteAll(tasksToDelete);
  }

  @Override
  public void deleteUselessValidationRequest(UploadArtifactTask uploadArtifactTask) {
    List<ValidationArtifactTask> tasksToDelete = new ArrayList<>();
    for (ValidationArtifactTask aValidationTask : uploadArtifactTask.getValidationArtifactTasks()) {
      if (aValidationTask.getStatus().equals(TaskStatusEnum.NOT_ANSWERED)) {
        tasksToDelete.add(aValidationTask);
      }
    }
    uploadArtifactTask.getValidationArtifactTasks().removeAll(tasksToDelete);
    validationArtifactTaskRepository.deleteAll(tasksToDelete);
  }

  @Override
  public void deleteUselessValidationRequest(ChecklistTask checklistTask) {
    List<ValidationChecklistTask> tasksToDelete = new ArrayList<>();
    for (ValidationChecklistTask aValidationTask : checklistTask.getValidationChecklistTasks()) {
      if (aValidationTask.getStatus().equals(TaskStatusEnum.NOT_ANSWERED)) {
        tasksToDelete.add(aValidationTask);
      }
    }
    checklistTask.getValidationChecklistTasks().removeAll(tasksToDelete);
    validationChecklistTaskRepository.deleteAll(tasksToDelete);
  }


}
