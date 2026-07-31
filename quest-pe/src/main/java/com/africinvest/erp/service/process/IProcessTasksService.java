package com.africinvest.erp.service.process;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.workflow.*;
import java.util.List;

public interface IProcessTasksService {

  void launchTasks(List<ProcessInstanceReachedStep> reachedSteps, Deal deal);

  List<UploadArtifactTask> createUploadArtifactTasks(Deal deal,
      ProcessInstanceReachedArtifact aReachedArtifact);

  List<ValidationStepTask> createValidationStepTasks(ProcessInstanceReachedStep reachedStep,
      Deal deal,
      ProcessStepDefinition stepDefinition);

  List<FillFieldsFormTask> createFillFieldsFormTasks(ProcessInstanceReachedStep reachedStep,
      Deal deal,
      ProcessStepDefinition stepDefinition, String reasonOfRejection, Boolean fromRejection,
      TaskFormFields taskFormFields);

  List<ChecklistTask> createChecklistTasks(ProcessInstanceReachedStep reachedStep,
      Deal deal, ProcessStepDefinition stepDefinition, Boolean fromRejection,
      ChecklistData rejectedCheckListData, String reasonOfRejection);

  void launchObsoleteTasks(ProcessInstanceReachedStep reachedStep, Deal deal);

  void deleteUselessValidationRequest(FillFieldsFormTask fillFieldsFormTask);

  void deleteUselessValidationRequest(UploadArtifactTask uploadArtifactTask);

  void deleteUselessValidationRequest(ChecklistTask checklistTask);
}
