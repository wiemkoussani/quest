package com.africinvest.erp.service.impl.Commons;

import com.africinvest.erp.domain.task.DeliverableTaskRequest;
import com.africinvest.erp.domain.task.Task;
import com.africinvest.erp.dto.task.*;
import com.africinvest.erp.enumerations.GenericTaskTypeEnum;
import com.africinvest.erp.enumerations.SpecificTaskTypeEnum;
import com.africinvest.erp.enumerations.TaskStatusEnum;
import java.lang.reflect.InvocationTargetException;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;


@RequiredArgsConstructor
public class TaskFactory<T> {

  private final TaskFactoryService taskFactoryService;


  @Transactional
  public Task createTask(SpecificTaskTypeEnum taskType, T wrapper) {
    Task task = null;
    if (taskType.getGenericType().equals(GenericTaskTypeEnum.MANUAL_TASK)) {
      task = (taskType.equals(SpecificTaskTypeEnum.MANUAL))
          ? taskFactoryService.toManualTask((ManualTaskDto) wrapper)
          : taskFactoryService.toManualTask((ManualTaskFactoryWrapper) wrapper);
    } else if (taskType.getGenericType().equals(GenericTaskTypeEnum.WORKFLOW_TASK)) {
      try {
        task = (taskType.equals(SpecificTaskTypeEnum.DYNAMIC_VALIDATION_REQUEST))
            ? taskFactoryService
            .toDynamicValidationRequest((DynamicValidationRequestFactoryWrapper) wrapper)
            : taskFactoryService
                .toDynamicMoreInformationRequest(
                    (DynamicMoreInformationRequestFactoryWrapper) wrapper);
      } catch (IllegalAccessException | InstantiationException | NoSuchMethodException
               | InvocationTargetException ex) {
        throw new NullPointerException();
      }
    } else if (taskType.equals(SpecificTaskTypeEnum.DELIVERABLE_TASK_DISPATCH)) {
      task = taskFactoryService.toDeliverableTaskDispatch((DeliverableTaskRequest) wrapper);
    } else if (taskType.equals(SpecificTaskTypeEnum.DELIVERABLE_TASK_INSTANCE)) {
      task = (wrapper instanceof DeliverableTaskRequest dtr)
          ? taskFactoryService.toDeliverableTaskInstance(dtr)
          : taskFactoryService.toDeliverableTaskInstance((TaskInstanceFactoryWrapper) wrapper);
    } else if (taskType.equals(SpecificTaskTypeEnum.DELIVERABLE_TASK_INSTANCE_VALIDATION)) {
      task = taskFactoryService.toDeliverableTaskInstanceValidation(
          (TaskInstanceValidationFactoryWrapper) wrapper);
    } else if (taskType.equals(SpecificTaskTypeEnum.UPLOAD_ARTIFACT_TASK)) {
      task = taskFactoryService.toUploadArtifactTask((UploadArtifactTaskFactoryWrapper) wrapper);
    } else if (taskType.equals(SpecificTaskTypeEnum.VALIDATION_ARTIFACT_TASK)) {
      task = taskFactoryService.toValidationArtifactTask(
          (ValidationArtifactTaskFactoryWrapper) wrapper);
    } else if (taskType.equals(SpecificTaskTypeEnum.VALIDATION_STEP_TASK)) {
      task = taskFactoryService.toValidationStepTask((ValidationStepTaskFactoryWrapper) wrapper);
    } else if (taskType.equals(SpecificTaskTypeEnum.UPDATE_DOCUMENT_REQUEST)) {
      task = taskFactoryService.toUpdateDocumentRequest(
          (UpdateDocumentRequestFactoryWrapper) wrapper);
    } else if (taskType.equals(SpecificTaskTypeEnum.VALIDATION_FORM_TASK)) {
      task = taskFactoryService.toValidationFormTask(
          (ValidationFieldsFormTaskFactoryWrapper) wrapper);
    } else if (taskType.equals(SpecificTaskTypeEnum.FILL_MANDATORY_FIELDS_FORM_TASK)) {
      task = taskFactoryService.toFillMandatoryFieldsFormTask(
          (FillFieldsFormTaskFactoryWrapper) wrapper);
    } else if (taskType.equals(SpecificTaskTypeEnum.CHECKLIST_TASK)) {
      task = taskFactoryService.toChecklistTask((ChecklistTaskFactoryWrapper) wrapper);

    } else if (taskType.equals(SpecificTaskTypeEnum.VALIDATION_CHECKLIST_TASK)) {
      task = taskFactoryService.toValidationChecklistTask(
          (ValidationChecklistTaskFactoryWrapper) wrapper);

    } else if (taskType.equals(SpecificTaskTypeEnum.MISSION_REQUEST_VALIDATION_TASK)) {
      task = taskFactoryService.toMissionTask((MissionTaskWrapper) wrapper);
    } else if (taskType.equals(SpecificTaskTypeEnum.EXPENSE_TASK)) {
      task = taskFactoryService.toExpenseTask((ExpenseTaskWrapper) wrapper);
    } else if (taskType.equals(SpecificTaskTypeEnum.DEAL_VALIDATION_TASK)) {
      task = taskFactoryService.toValidationTaskOpportunity((TaskOpportunityFactoryWrapper) wrapper);
    } else if (taskType.equals(SpecificTaskTypeEnum.DEAL_EVALUATION_TASK)) {
      task = taskFactoryService.toEvaluationTaskOpportunity((TaskOpportunityFactoryWrapper) wrapper);
    }
    task.setStatus(TaskStatusEnum.NOT_ANSWERED);
    task.setSpecificType(taskType);
    return task;
  }
}
