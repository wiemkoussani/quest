import { AddDocumentComponent, LARGE } from 'utils-lib';
import { Component, ComponentFactoryResolver, OnInit, ViewChild, ViewContainerRef } from '@angular/core';
import { ConfirmationDialogService, Window, WindowConfigService, WindowService } from 'window-lib';
import { ModuleLoadService } from 'src/app/utils/services/module-load.service';
import { SpecificTaskTypeEnum } from '../../models/specific-task-type.enum';
import { DocumentsListComponent } from 'src/app/documents/components/documents-list/documents-list.component';
import { noop } from 'rxjs';
import { isNil } from 'lodash';
import { OperationByRoleComponent } from 'src/app/role-access-management/components/operation-by-role/operation-by-role.component';
import { DocumentRBACConfigComponent } from 'src/app/role-access-management/components/document-rbacconfig/document-rbacconfig.component';
import { DeliverableTasksPreValidationComponent } from '../deliverable-tasks-pre-validation/deliverable-tasks-pre-validation.component';
import { DeliverableTasksValidationComponent } from '../deliverable-tasks-validation/deliverable-tasks-validation.component';
import { ProcessUploadTaskGroupComponent } from '../process-tasks-notifications/instance-task-uploder/process-upload-task-group.component';
import { ProcessValidateArtifactTaskComponent } from '../process-tasks-notifications/instance-task-validator/process-validate-artifact-task.component';
import { ProcessValidateStepTaskComponent } from '../process-tasks-notifications/intance-step-task/process-validate-step-task.component';
import { ProcessUpdateDocumentTaskComponent } from '../process-tasks-notifications/upload-document-task/process-update-document-task.component';
import { TasksService } from '../../services/tasks.service';
import { DocumentLinkedToEnum, NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { ReasonOfRejectionComponent } from '../reason-of-rejection/reason-of-rejection.component';

import { REASON_OF_REJECTION_CONFIG } from 'src/app/pipeline/pipeline.config';
import { ChecklistComponent } from 'src/app/custom-checklist-builder/components/renderer/checklist/checklist.component';
import { ChecklistDataContext } from '../../models/checklist-data-context.enum';
import { ProcessInstanceService } from 'src/app/pipeline/services/process-instance.service';
import { FillMandatoryFieldsFormTaskComponent } from '../process-tasks-notifications/fill-mandatory-fields-form-task/fill-mandatory-fields-form-task.component';
import { ChecklistTaskComponent } from '../process-tasks-notifications/checklist-task/checklist-task.component';
import { DynamicDealLifeCycleService } from 'src/app/pipeline/services/dynamic-deal-life-cycle.service';
import { AddExpenseComponent } from 'src/app/mission-request/components/Expense/add-expense/add-expense.component';
import { MissionDetailsComponent } from 'src/app/mission-request/components/mission-details/mission-details.component';
import { GrantOrderComponent } from 'src/app/grant-management/components/grant-order/grant-order.component';
import { GrantProcessStepsComponent } from 'src/app/grant-management/components/grant-process-steps/grant-process-steps.component';
import { ReachedStep } from 'src/app/pipeline/models/reached-step';
import { GrantDocumentsVerificationChecklistComponent } from 'src/app/grant-management/components/grant-documents-verification-checklist/grant-documents-verification-checklist.component';
import { GrantStepValidationComponent } from 'src/app/grant-management/components/grant-step-validation/grant-step-validation.component';
import { GrantTaskUploadComponent } from '../../../grant-management/components/grant-task-upload/grant-task-upload.component';
import { DealAndCompanyValidationTaskComponent } from '../deal-and-company-validation-task/deal-and-company-validation-task.component';
import { DealAndCompanyEvaluationTaskComponent } from '../deal-and-company-evaluation-task/deal-and-company-evaluation-task.component';
import { AddMissionRequestComponent } from '../../../mission-request/components/add-mission-request/add-mission-request.component';

@Component({
  selector: 'app-task-details',
  templateUrl: './task-details.component.html',
  styleUrls: ['./task-details.component.css'],
})
export class TaskDetailsComponent extends Window implements OnInit {
  @ViewChild('MissionContainer', { read: ViewContainerRef }) missionContainer: ViewContainerRef;
  @ViewChild('ExpenseContainer', { read: ViewContainerRef }) expenseContainer: ViewContainerRef;
  @ViewChild('ChecklistContainer', { read: ViewContainerRef }) checklistContainer: ViewContainerRef;
  @ViewChild('DocumentsContainer', { read: ViewContainerRef }) documentContainer: ViewContainerRef;
  @ViewChild('RBACContainer', { read: ViewContainerRef }) rbacContainer: ViewContainerRef;
  @ViewChild('DispatchContainer', { read: ViewContainerRef }) dispatchContainer: ViewContainerRef;
  @ViewChild('InstanceContainer', { read: ViewContainerRef }) instanceContainer: ViewContainerRef;
  @ViewChild('UploadArtifactContainer', { read: ViewContainerRef }) uploadArtifactContainer: ViewContainerRef;
  @ViewChild('ValidationArtifactContainer', { read: ViewContainerRef }) validationArtifactContainer: ViewContainerRef;
  @ViewChild('ValidationStepContainer', { read: ViewContainerRef }) validationStepContainer: ViewContainerRef;
  @ViewChild('UpdateDocumentContainer', { read: ViewContainerRef }) updateDocumentContainer: ViewContainerRef;
  @ViewChild('UploadDocumentContainer', { read: ViewContainerRef }) uploadDocumentContainer: ViewContainerRef;
  @ViewChild('FillMandatoryFieldsFormContainer', { read: ViewContainerRef })
  fillMandatoryFieldsFormContainer: ViewContainerRef;
  @ViewChild('ChecklistTaskContainer', { read: ViewContainerRef }) checklistTaskContainer: ViewContainerRef;
  @ViewChild('GrantOrderContainer', { read: ViewContainerRef }) grantOrderContainer: ViewContainerRef;
  @ViewChild('GrantProcessStep', { read: ViewContainerRef }) grantProcessStepContainer: ViewContainerRef;
  // @ViewChild('GrantProcessForValidStep', {read: ViewContainerRef}) grantProcessStepForValidationContainer: ViewContainerRef;

  @ViewChild('GrantValidationStep', { read: ViewContainerRef }) grantValidationStepContainer: ViewContainerRef;
  @ViewChild('GrantDocumentsVerificationChecklist', { read: ViewContainerRef })
  grantDocumentsVerificationChecklistContainer: ViewContainerRef;
  @ViewChild('GrantDocumentsUploadContainer', { read: ViewContainerRef })
  grantDocumentsUploadContainer: ViewContainerRef;
  @ViewChild('dealAndCompanyEvaluationOrValidationTask', { read: ViewContainerRef })
  dealAndCompanyEvaluationOrValidationTaskContainer: ViewContainerRef;

  addMissionRequestComponent: AddMissionRequestComponent;
  missionDetailsComponent: MissionDetailsComponent;
  addExpenseComponent: AddExpenseComponent;
  deliverableTasksPreValidationComponent: DeliverableTasksPreValidationComponent;
  deliverableTasksValidationComponent: DeliverableTasksValidationComponent;
  processUploadTaskGroupComponent: ProcessUploadTaskGroupComponent;
  processValidateArtifactTaskComponent: ProcessValidateArtifactTaskComponent;
  processValidateStepTaskComponent: ProcessValidateStepTaskComponent;
  processFieldsFormTaskComponent: FillMandatoryFieldsFormTaskComponent;
  processChecklistComponent: ChecklistTaskComponent;
  processUpdateDocumentTaskComponent: ProcessUpdateDocumentTaskComponent;
  addDocumentComponent: AddDocumentComponent;
  grantDocumentsVerificationChecklistComponent: GrantDocumentsVerificationChecklistComponent;
  grantStepValidationComponent: GrantStepValidationComponent;
  grantOrderComponent: GrantOrderComponent;
  grantTaskUploadDocument: GrantTaskUploadComponent;
  dealAndCompanyValidationTask: DealAndCompanyValidationTaskComponent;
  dealAndCompanyEvaluationTask: DealAndCompanyEvaluationTaskComponent;

  task: any;
  uploadDocumentsDone: boolean = false;
  isUploadTask: boolean = false;
  reachedSteps: ReachedStep[] = [];
  lastReachedRank: number;

  constructor(
    private moduleLoadService: ModuleLoadService,
    private confirmationDialogService: ConfirmationDialogService,
    private taskService: TasksService,
    private globalMessageService: GlobalMessageService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private processInstanceService: ProcessInstanceService,
    private dynamicDealLifeCycleService: DynamicDealLifeCycleService,
    private cfr: ComponentFactoryResolver,
  ) {
    super();
  }

  ngOnInit() {
    if (this.isGrantStepXTasks()) {
      this.insertGrantProcessStepsViewComponent();
      this.insertGrantDocumentVerificationCheckListComponent();
    }

    if (this.isGrantOrderGenerationTasks()) {
      console.log('isGrantOrderGenerationTasks');
      this.insertGrantOrderComponent();
    }
    if (this.isGrantStepValidationTasks()) {
      this.insertGrantProcessStepsViewComponent();
      this.insertGrantValidationStepComponent();
    }
    if (this.isGrantStepUploadDocumentsTasks()) {
      this.insertGrantProcessStepsViewComponent();
      this.insertUploadDocumentStepComponent();
    }

    this.task = this.data;
    if (this.isWorkflowTasks()) {
      this.hasChecklistSection() ? this.insertChecklistComponent() : noop();
    }
    if (this.isManualTasks()) {
      this.data.task.documents.length != 0 && this.data.task.type == SpecificTaskTypeEnum.MANUAL
        ? this.insertDocumentComponent()
        : noop();
      this.data.task.type == SpecificTaskTypeEnum.RBAC ? this.insertRBACComponent() : noop();
    }
    if (this.isMissionTasks()) {
      this.data.task.type == SpecificTaskTypeEnum.MISSION_REQUEST_VALIDATION_TASK
        ? this.insertMissionRequestComponent()
        : noop();
    }
    if (this.isExpenseTasks()) {
      this.data.task.type == SpecificTaskTypeEnum.EXPENSE_TASK ? this.insertExpenseComponent() : noop();
    }
    if (this.isDeliverableTasks()) {
      this.data.task.type == SpecificTaskTypeEnum.DELIVERABLE_TASK_DISPATCH
        ? this.insertPreValidationComponent()
        : this.insertValidationComponent();
    }
    if (this.isProcessTasks()) {
      this.data.task.type == SpecificTaskTypeEnum.UPLOAD_ARTIFACT_TASK
        ? this.insertUploadArtifactComponent()
        : this.data.task.type == SpecificTaskTypeEnum.VALIDATION_ARTIFACT_TASK
        ? this.insertValidationArtifactComponent()
        : this.data.task.type == SpecificTaskTypeEnum.VALIDATION_STEP_TASK
        ? this.insertValidationStepComponent()
        : this.data.task.type == SpecificTaskTypeEnum.FILL_MANDATORY_FIELDS_FORM_TASK
        ? this.insertMandatoryFieldFormComponent()
        : this.data.task.type == SpecificTaskTypeEnum.VALIDATION_FORM_TASK
        ? this.insertMandatoryFieldFormValidationComponent()
        : this.data.task.type == SpecificTaskTypeEnum.CHECKLIST_TASK
        ? this.insertChecklistTaskComponent()
        : this.data.task.type == SpecificTaskTypeEnum.VALIDATION_CHECKLIST_TASK
        ? this.insertValidationChecklistTaskComponent()
        : this.insertUpdateDocumentComponent();
    }
    if (this.data.task.type == SpecificTaskTypeEnum.UPDATE_DOCUMENT) {
      this.insertUpdateDocumentTaskComponent();
    }
    if (this.isDealValidationTask()) {
      this.insertDealAndCompanyValidationTaskComponent();
    }
    if (this.isDealEvaluationTask()) {
      this.insertDealAndCompanyEvaluationTaskComponent();
    }

    console.log(this.data);
  }

  isWorkflowTasks(): boolean {
    return [
      SpecificTaskTypeEnum.DYNAMIC_VALIDATION_REQUEST,
      SpecificTaskTypeEnum.DYNAMIC_MORE_INFORMATION_REQUEST,
    ].includes(this.data.task['type']);
  }

  isDealValidationTask() {
    return this.data.task.type == SpecificTaskTypeEnum.DEAL_VALIDATION_TASK;
  }
  isDealEvaluationTask() {
    return this.data.task.type == SpecificTaskTypeEnum.DEAL_EVALUATION_TASK;
  }

  isUpdateDocumentTask(): boolean {
    return [SpecificTaskTypeEnum.UPDATE_DOCUMENT].includes(this.data.task['type']);
  }

  isManualTasks(): boolean {
    return [SpecificTaskTypeEnum.MANUAL, SpecificTaskTypeEnum.RBAC, SpecificTaskTypeEnum.DELETE].includes(
      this.data.task['type'],
    );
  }

  isMissionTasks(): boolean {
    return [SpecificTaskTypeEnum.MISSION_REQUEST_VALIDATION_TASK].includes(this.data.task['type']);
  }

  isExpenseTasks(): boolean {
    return [SpecificTaskTypeEnum.EXPENSE_TASK].includes(this.data.task['type']);
  }

  isGrantOrderGenerationTasks(): boolean {
    return [SpecificTaskTypeEnum.GRANT_ORDER_GENERATION_TASK].includes(this.data.task['type']);
  }

  isGrantStepValidationTasks(): boolean {
    return [SpecificTaskTypeEnum.GRANT_VALIDATION_TASK].includes(this.data.task['type']);
  }

  isGrantStepUploadDocumentsTasks(): boolean {
    return [SpecificTaskTypeEnum.GRANT_UPLOAD_DOCUMENT_TASK].includes(this.data.task['type']);
  }

  isGrantStepXTasks(): boolean {
    return [SpecificTaskTypeEnum.GRANT_CHECKLIST_TASK].includes(this.data.task['type']);
  }

  getRequestPlaceholder(): string {
    return this.data.task['type'] == SpecificTaskTypeEnum.DYNAMIC_VALIDATION_REQUEST
      ? 'More Information request here ...'
      : 'Answer to request here ...';
  }

  insertChecklistComponent() {
    this.moduleLoadService.loadModule(ChecklistComponent).then(() => {
      const checklistFactory = this.moduleLoadService.cfr.resolveComponentFactory(ChecklistComponent);
      const checklistComponent = checklistFactory.create(this.checklistContainer.parentInjector);
      var task =
        this.data.task.dynamicValidationRequest != null ? this.data.task.dynamicValidationRequest : this.data.task;
      const data = {
        checklistInstance: task.dynamicStatusModificationRequest.checkListData.checklistInstanceDto,
        workflowInstanceId: task.workflowInstance.id,
        dealId: task.dynamicStatusModificationRequest.deal.id,
        requestedStatusId: task.requestedStatus.id,
        transitionItemId: task.dynamicStatusModificationRequest.transitionItem.id,
        mode: ChecklistDataContext.ViewSubmission_Mode,
        checkListData: task.dynamicStatusModificationRequest.checkListData,
      };
      checklistComponent.instance.data = data;
      this.checklistContainer.insert(checklistComponent.hostView);
    });
  }

  insertUpdateDocumentTaskComponent() {
    this.moduleLoadService.loadModule(AddDocumentComponent).then(() => {
      console.log(`M here :) :${this.data.task}`);
      const addDocListFactory = this.moduleLoadService.cfr.resolveComponentFactory(AddDocumentComponent);
      // let data = {isUpdateTaskDocument: true, relatedDocument: this.data.task.relatedDocument}
      const addDocComponent = addDocListFactory.create(this.uploadDocumentContainer.parentInjector);
      addDocComponent.instance.data = this.data.task;
      addDocComponent.instance.dataChangeEvent.subscribe(() => {
        this.processInstanceService.emitRefreshProcess();
        this.dataChangeEvent.emit();
        this.closeEvent.emit();
        this.dynamicDealLifeCycleService.taskIsSubmitted.emit();
      });
      this.addDocumentComponent = addDocComponent.instance;
      this.uploadDocumentContainer.insert(addDocComponent.hostView);
    });
  }

  insertDealAndCompanyEvaluationTaskComponent() {
    this.moduleLoadService.loadModule(DealAndCompanyEvaluationTaskComponent).then(() => {
      const dealAndCompanyFactory = this.moduleLoadService.cfr.resolveComponentFactory(
        DealAndCompanyEvaluationTaskComponent,
      );
      let data = { task: this.data.task };
      const dealAndCompanyEvaluationComponent = dealAndCompanyFactory.create(
        this.dealAndCompanyEvaluationOrValidationTaskContainer.parentInjector,
      );
      dealAndCompanyEvaluationComponent.instance.data = data;
      dealAndCompanyEvaluationComponent.instance.dataChangeEvent.subscribe(() => {
        this.dataChangeEvent.emit();
        this.closeEvent.emit();
      });
      dealAndCompanyEvaluationComponent.instance.closeEvent.subscribe(() => {
        this.closeEvent.emit();
      });
      this.dealAndCompanyEvaluationTask = dealAndCompanyEvaluationComponent.instance;
      this.dealAndCompanyEvaluationOrValidationTaskContainer.insert(dealAndCompanyEvaluationComponent.hostView);
    });
  }
  insertDealAndCompanyValidationTaskComponent() {
    this.moduleLoadService.loadModule(DealAndCompanyValidationTaskComponent).then(() => {
      const dealAndCompanyFactory = this.moduleLoadService.cfr.resolveComponentFactory(
        DealAndCompanyValidationTaskComponent,
      );
      let data = { task: this.data.task };
      const dealAndCompanyValidationComponent = dealAndCompanyFactory.create(
        this.dealAndCompanyEvaluationOrValidationTaskContainer.parentInjector,
      );
      dealAndCompanyValidationComponent.instance.data = data;
      dealAndCompanyValidationComponent.instance.dataChangeEvent.subscribe(() => {
        this.dataChangeEvent.emit();
        this.closeEvent.emit();
      });
      dealAndCompanyValidationComponent.instance.closeEvent.subscribe(() => {
        this.closeEvent.emit();
      });
      this.dealAndCompanyValidationTask = dealAndCompanyValidationComponent.instance;
      this.dealAndCompanyEvaluationOrValidationTaskContainer.insert(dealAndCompanyValidationComponent.hostView);
    });
  }

  insertGrantOrderComponent() {
    this.moduleLoadService.loadModule(GrantOrderComponent).then(() => {
      const grantOrderFactory = this.moduleLoadService.cfr.resolveComponentFactory(GrantOrderComponent);
      const grantOrderComponent = grantOrderFactory.create(this.grantOrderContainer.parentInjector);
      let data = {
        ...this.data,
        taskRelated: true,
      };
      grantOrderComponent.instance.data = data;
      grantOrderComponent.instance.dataChangeEvent.subscribe(() => {
        this.dataChangeEvent.emit();
        this.closeEvent.emit();
      });
      this.grantOrderContainer.insert(grantOrderComponent.hostView);
      this.grantOrderComponent = grantOrderComponent.instance;
    });
  }

  insertGrantValidationStepComponent() {
    this.moduleLoadService.loadModule(GrantStepValidationComponent).then(() => {
      const grantValidationStepFactory =
        this.moduleLoadService.cfr.resolveComponentFactory(GrantStepValidationComponent);
      const grantValidationStepComponent = grantValidationStepFactory.create(
        this.grantValidationStepContainer.parentInjector,
      );
      grantValidationStepComponent.instance.data = this.data.task;
      grantValidationStepComponent.instance.dataChangeEvent.subscribe((msg) => {
        this.displayNotificationByMessage(msg);
        this.dataChangeEvent.emit();
        this.closeEvent.emit();
      });
      this.grantValidationStepContainer.insert(grantValidationStepComponent.hostView);
      this.grantStepValidationComponent = grantValidationStepComponent.instance;
    });
  }

  insertGrantProcessStepsViewComponent() {
    this.moduleLoadService.loadModule(GrantProcessStepsComponent).then(() => {
      const grantProcessStepsFactory = this.moduleLoadService.cfr.resolveComponentFactory(GrantProcessStepsComponent);
      const grantProcessStepsComponent = grantProcessStepsFactory.create(this.grantProcessStepContainer.parentInjector);
      let list = [];
      list.push(this.data.task.unlockRequestHistory);
      let data = {
        unlockRequestHistory: list,
        requestId: this.data.task.unlockRequestHistory.id,
        benefitName: this.data.task.benefitName,
      };
      console.log('from taks detail component  dataa valuee ');
      console.log(this.data);

      grantProcessStepsComponent.instance.idReadOnlyModeView = true;
      grantProcessStepsComponent.instance.data = data;
      grantProcessStepsComponent.instance.isTask = true;
      this.grantProcessStepContainer.insert(grantProcessStepsComponent.hostView);
    });
  }

  insertGrantDocumentVerificationCheckListComponent() {
    this.moduleLoadService.loadModule(GrantDocumentsVerificationChecklistComponent).then(() => {
      const grantDocumentsVerificationChecklistFactory = this.moduleLoadService.cfr.resolveComponentFactory(
        GrantDocumentsVerificationChecklistComponent,
      );
      const grantDocumentsVerificationChecklistComponent = grantDocumentsVerificationChecklistFactory.create(
        this.grantDocumentsVerificationChecklistContainer.parentInjector,
      );
      grantDocumentsVerificationChecklistComponent.instance.data = this.data.task;
      grantDocumentsVerificationChecklistComponent.instance.dataChangeEvent.subscribe(() => {
        this.dataChangeEvent.emit();
        this.closeEvent.emit();
      });
      this.grantDocumentsVerificationChecklistContainer.insert(grantDocumentsVerificationChecklistComponent.hostView);
      this.grantDocumentsVerificationChecklistComponent = grantDocumentsVerificationChecklistComponent.instance;
    });
  }

  insertDocumentComponent() {
    this.moduleLoadService.loadModule(DocumentsListComponent).then(() => {
      const docListFactory = this.moduleLoadService.cfr.resolveComponentFactory(DocumentsListComponent);
      const docListComponent = docListFactory.create(this.documentContainer.parentInjector);
      let data = { documentLinkedToEnums: [DocumentLinkedToEnum.TASK], documents: this.data.task.documents };
      docListComponent.instance.data = data;
      this.documentContainer.insert(docListComponent.hostView);
    });
  }

  insertRBACComponent() {
    if (!isNil(this.data.task.relatedAccessRightConfiguration)) {
      this.moduleLoadService.loadModule(OperationByRoleComponent).then(() => {
        const rbacFactory = this.moduleLoadService.cfr.resolveComponentFactory(OperationByRoleComponent);
        const rbacComponent = rbacFactory.create(this.rbacContainer.parentInjector);
        let data = {
          displayMode: true,
          configuration: this.data.task.relatedAccessRightConfiguration,
          currentConfiguration: this.data.task.currentAccessRightConfiguration,
        };
        rbacComponent.instance.data = data;
        this.rbacContainer.insert(rbacComponent.hostView);
      });
    } else if (!isNil(this.data.task.fundDocumentAccessConfigDto)) {
      this.moduleLoadService.loadModule(DocumentRBACConfigComponent).then(() => {
        const rbacFactory = this.moduleLoadService.cfr.resolveComponentFactory(DocumentRBACConfigComponent);
        const rbacComponent = rbacFactory.create(this.rbacContainer.parentInjector);
        let data = { fundDocumentAccessConfig: this.data.task.fundDocumentAccessConfigDto };
        rbacComponent.instance.data = data;
        this.rbacContainer.insert(rbacComponent.hostView);
      });
    }
  }

  insertMissionRequestComponent() {
    if (this.data.task.missionRequestDto != null) {
      this.moduleLoadService.loadModule(AddMissionRequestComponent).then(() => {
        const missionFactory = this.moduleLoadService.cfr.resolveComponentFactory(AddMissionRequestComponent);
        const missionComponent = missionFactory.create(this.missionContainer.parentInjector);
        let data = { missionReq: this.data.task.missionRequestDto };
        missionComponent.instance.data = data.missionReq;
        missionComponent.instance.isFromTask = true;
        missionComponent.instance.dataChangeEvent.subscribe((msg) => {
          this.displayNotificationByMessage(msg);
          this.dataChangeEvent.emit();
          this.closeEvent.emit();
        });
        this.addMissionRequestComponent = missionComponent.instance;
        this.missionContainer.insert(missionComponent.hostView);
      });
    } else {
      this.insertMissionComponent();
    }
  }

  insertMissionComponent() {
    this.moduleLoadService.loadModule(MissionDetailsComponent).then(() => {
      const missionFactory = this.moduleLoadService.cfr.resolveComponentFactory(MissionDetailsComponent);
      const missionComponent = missionFactory.create(this.missionContainer.parentInjector);
      let data = { mission: this.data.task.missionDto };
      missionComponent.instance.data = data.mission;
      missionComponent.instance.dataChangeEvent.subscribe((msg) => {
        this.displayNotificationByMessage(msg);
        this.dataChangeEvent.emit();
        this.closeEvent.emit();
      });
      this.missionDetailsComponent = missionComponent.instance;
      this.missionContainer.insert(missionComponent.hostView);
    });
  }

  insertExpenseComponent() {
    this.moduleLoadService.loadModule(AddExpenseComponent).then(() => {
      const expenseFactory = this.moduleLoadService.cfr.resolveComponentFactory(AddExpenseComponent);
      const expenseComponent = expenseFactory.create(this.expenseContainer.parentInjector);
      let data = { expense: this.data.task.expenseDto };
      console.log(data);
      expenseComponent.instance.data = data;
      expenseComponent.instance.dataChangeEvent.subscribe((msg) => {
        this.displayNotificationByMessage(msg);
        this.dataChangeEvent.emit();
        this.closeEvent.emit();
      });
      this.addExpenseComponent = expenseComponent.instance;
      this.expenseContainer.insert(expenseComponent.hostView);
    });
  }

  insertPreValidationComponent() {
    this.moduleLoadService.loadModule(DeliverableTasksPreValidationComponent).then(() => {
      const dispatchFactory = this.moduleLoadService.cfr.resolveComponentFactory(
        DeliverableTasksPreValidationComponent,
      );
      const dispatchComponent = dispatchFactory.create(this.dispatchContainer.parentInjector);
      let data = { taskId: this.data.task.id };
      dispatchComponent.instance.data = data;
      dispatchComponent.instance.dataChangeEvent.subscribe((msg) => {
        this.displayNotificationByMessage(msg);
        this.dataChangeEvent.emit();
        this.closeEvent.emit();
      });
      this.deliverableTasksPreValidationComponent = dispatchComponent.instance;
      this.dispatchContainer.insert(dispatchComponent.hostView);
    });
  }

  insertValidationComponent() {
    this.moduleLoadService.loadModule(DeliverableTasksValidationComponent).then(() => {
      const instanceFactory = this.moduleLoadService.cfr.resolveComponentFactory(DeliverableTasksValidationComponent);
      const instanceComponent = instanceFactory.create(this.instanceContainer.parentInjector);
      let data = {
        taskId: this.data.task.id,
        company: this.data.task.companyValidator,
        step:
          this.data.task['type'] == SpecificTaskTypeEnum.DELIVERABLE_TASK_INSTANCE ? 'Validation' : 'After Validation',
        period:
          this.data.task['type'] == SpecificTaskTypeEnum.DELIVERABLE_TASK_INSTANCE
            ? this.data.task.scenarioPeriod
            : null,
        taskInstanceValidationRequestId: this.data.task.taskInstanceValidationRequestId,
        deliverableTemplateList: this.data.task.deliverableTemplateList,
      };
      instanceComponent.instance.data = data;
      instanceComponent.instance.footerShown = false;
      instanceComponent.instance.dataChangeEvent.subscribe((msg) => {
        this.displayNotificationByMessage(msg);
        this.dataChangeEvent.emit();
        this.closeEvent.emit();
      });
      this.deliverableTasksValidationComponent = instanceComponent.instance;
      this.instanceContainer.insert(instanceComponent.hostView);
    });
  }

  isDeliverableTasks(): boolean {
    return [
      SpecificTaskTypeEnum.DELIVERABLE_TASK_DISPATCH,
      SpecificTaskTypeEnum.DELIVERABLE_TASK_INSTANCE,
      SpecificTaskTypeEnum.DELIVERABLE_TASK_INSTANCE_VALIDATION,
    ].includes(this.data.task['type']);
  }

  isProcessTasks(): boolean {
    return [
      SpecificTaskTypeEnum.UPLOAD_ARTIFACT_TASK,
      SpecificTaskTypeEnum.VALIDATION_ARTIFACT_TASK,
      SpecificTaskTypeEnum.VALIDATION_STEP_TASK,
      SpecificTaskTypeEnum.UPDATE_DOCUMENT_REQUEST,
      SpecificTaskTypeEnum.FILL_MANDATORY_FIELDS_FORM_TASK,
      SpecificTaskTypeEnum.VALIDATION_FORM_TASK,
      SpecificTaskTypeEnum.CHECKLIST_TASK,
      SpecificTaskTypeEnum.VALIDATION_CHECKLIST_TASK,
    ].includes(this.data.task['type']);
  }

  taskTypeToString(taskType: SpecificTaskTypeEnum): string {
    return SpecificTaskTypeEnum.toString(taskType);
  }

  insertUploadArtifactComponent() {
    this.isUploadTask = true;
    this.moduleLoadService.loadModule(ProcessUploadTaskGroupComponent).then(() => {
      const uploadArtifactFactory = this.moduleLoadService.cfr.resolveComponentFactory(ProcessUploadTaskGroupComponent);
      const uploadArtifactComponent = uploadArtifactFactory.create(this.uploadArtifactContainer.parentInjector);
      let data = { uploadArtifactTaskIdList: this.data.task.uploadArtifactTaskIdList };
      uploadArtifactComponent.instance.data = data;
      uploadArtifactComponent.instance.footerShown = false;
      uploadArtifactComponent.instance.dataChangeEvent.subscribe(() => {
        this.processInstanceService.emitRefreshProcess();
        this.dataChangeEvent.emit();
        this.closeEvent.emit();
        this.dynamicDealLifeCycleService.taskIsSubmitted.emit();
      });
      uploadArtifactComponent.instance.onUploadFinished.subscribe((val) => {
        this.uploadDocumentsDone = val;
      });
      this.processUploadTaskGroupComponent = uploadArtifactComponent.instance;
      this.uploadArtifactContainer.insert(uploadArtifactComponent.hostView);
    });
  }

  insertValidationArtifactComponent() {
    this.moduleLoadService.loadModule(ProcessValidateArtifactTaskComponent).then(() => {
      const validationArtifactFactory = this.moduleLoadService.cfr.resolveComponentFactory(
        ProcessValidateArtifactTaskComponent,
      );
      const validationArtifactComponent = validationArtifactFactory.create(
        this.validationArtifactContainer.parentInjector,
      );
      let data = { validationArtifactTaskId: this.data.task.validationArtifactTaskId };
      validationArtifactComponent.instance.data = data;
      validationArtifactComponent.instance.footerShown = false;
      validationArtifactComponent.instance.dataChangeEvent.subscribe(() => {
        this.processInstanceService.emitRefreshProcess();
        this.dataChangeEvent.emit();
        this.closeEvent.emit();
        this.dynamicDealLifeCycleService.taskIsSubmitted.emit();
      });
      this.processValidateArtifactTaskComponent = validationArtifactComponent.instance;
      this.validationArtifactContainer.insert(validationArtifactComponent.hostView);
    });
  }

  insertValidationStepComponent() {
    this.moduleLoadService.loadModule(ProcessValidateStepTaskComponent).then(() => {
      const validationStepFactory = this.moduleLoadService.cfr.resolveComponentFactory(
        ProcessValidateStepTaskComponent,
      );
      const validationStepComponent = validationStepFactory.create(this.validationStepContainer.parentInjector);
      let data = { validationStepTaskId: this.data.task.validationStepTaskId };
      validationStepComponent.instance.data = data;
      validationStepComponent.instance.footerShown = false;
      validationStepComponent.instance.dataChangeEvent.subscribe(() => {
        this.processInstanceService.emitRefreshProcess();
        this.dataChangeEvent.emit();
        this.closeEvent.emit();
        this.dynamicDealLifeCycleService.taskIsSubmitted.emit();
      });
      this.processValidateStepTaskComponent = validationStepComponent.instance;
      this.validationStepContainer.insert(validationStepComponent.hostView);
    });
  }

  insertMandatoryFieldFormComponent() {
    console.log(this.data.task);

    this.moduleLoadService.loadModule(FillMandatoryFieldsFormTaskComponent).then(() => {
      const windowData = {
        dealDetails: null,
        unFilledList: this.data.task.missingMandatoryFields,
        iCAproval: this.data.task.icApprovalInstrumentTypeDtos,
        subICApproval: this.data.task.subICApprovalInstrumentTypeDtos,
        dynamicCompanyKeyDateDto: this.data.task.dynamicCompanyKeyDateDto,
        dynamicDealMainTermDto: this.data.task.dynamicDealMainTermDto,
        customKeyFigureFields: this.data.task.customKeyFigureFields,
        customOtherDealInfoFields: this.data.task.customOtherDealInfoFields,
        customValuationAtEntryFields: this.data.task.customValuationAtEntryFields,
        customDealOverviewFields: this.data.task.customDealOverviewFields,
      };
      const fillMandatoryFieldsFormFactory = this.cfr.resolveComponentFactory(FillMandatoryFieldsFormTaskComponent);
      const fillMandatoryFieldsFormComponent = fillMandatoryFieldsFormFactory.create(
        this.fillMandatoryFieldsFormContainer.parentInjector,
      );
      let data = {
        taskType: this.data.task.type,
        fillMandatoryFieldsFormTaskId: this.data.task.fillFieldsFormStepTaskId,
        formFields: windowData,
      };
      fillMandatoryFieldsFormComponent.instance.data = data;
      fillMandatoryFieldsFormComponent.instance.footerShown = false;
      fillMandatoryFieldsFormComponent.instance.dataChangeEvent.subscribe(() => {
        this.processInstanceService.emitRefreshProcess();
        this.dynamicDealLifeCycleService.taskIsSubmitted.emit();
        this.dataChangeEvent.emit();
        this.closeEvent.emit();
      });
      this.processFieldsFormTaskComponent = fillMandatoryFieldsFormComponent.instance;
      this.fillMandatoryFieldsFormContainer.insert(fillMandatoryFieldsFormComponent.hostView);
    });
  }

  insertMandatoryFieldFormValidationComponent() {
    console.log(this.data.task);

    this.moduleLoadService.loadModule(FillMandatoryFieldsFormTaskComponent).then(() => {
      const windowData = {
        dealDetails: this.data.task.dealDetails,
        companyDetails: this.data.task.companyDetails,
        unFilledList: this.data.task.processMandatoryFieldsDefinition.mandatoryFields,
        iCAproval: this.data.task.processMandatoryFieldsDefinition.dynamicICApprovalMandatoryFields,
        subICApproval: this.data.task.processMandatoryFieldsDefinition.dynamicSubICApprovalMandatoryFields,
        dynamicCompanyKeyDateDto: this.data.task.processMandatoryFieldsDefinition.dynamicCompanyKeyDatesMandatoryFields,
        dynamicDealMainTermDto: this.data.task.processMandatoryFieldsDefinition.dynamicDealMainTermMandatoryFields,
        customKeyFigureFields: this.data.task.processMandatoryFieldsDefinition.customKeyFigureFields,
        customOtherDealInfoFields: this.data.task.processMandatoryFieldsDefinition.customOtherDealInfoFields,
        customValuationAtEntryFields: this.data.task.processMandatoryFieldsDefinition.customValuationAtEntryFields,
        customDealOverviewFields: this.data.task.processMandatoryFieldsDefinition.customDealOverviewFields,
      };
      console.log(windowData);

      const fillMandatoryFieldsFormFactory = this.moduleLoadService.cfr.resolveComponentFactory(
        FillMandatoryFieldsFormTaskComponent,
      );
      const fillMandatoryFieldsFormComponent = fillMandatoryFieldsFormFactory.create(
        this.fillMandatoryFieldsFormContainer.parentInjector,
      );
      let data = {
        taskType: this.data.task.type,
        validationFormTaskId: this.data.task.validationFormTaskId,
        formFields: windowData,
      };
      fillMandatoryFieldsFormComponent.instance.data = data;
      fillMandatoryFieldsFormComponent.instance.footerShown = false;
      fillMandatoryFieldsFormComponent.instance.dataChangeEvent.subscribe(() => {
        console.log('insertMandatoryFieldFormValidationComponent');

        this.processInstanceService.emitRefreshProcess();
        this.dataChangeEvent.emit();
        this.closeEvent.emit();
        this.dynamicDealLifeCycleService.taskIsSubmitted.emit();
      });
      this.processFieldsFormTaskComponent = fillMandatoryFieldsFormComponent.instance;
      this.fillMandatoryFieldsFormContainer.insert(fillMandatoryFieldsFormComponent.hostView);
    });
  }

  insertChecklistTaskComponent() {
    this.moduleLoadService.loadModule(ChecklistTaskComponent).then(() => {
      const checklistFactory = this.moduleLoadService.cfr.resolveComponentFactory(ChecklistTaskComponent);
      const checklistComponent = checklistFactory.create(this.checklistTaskContainer.parentInjector);
      const data = {
        checklistTaskId: this.data.task.id,
        deal: this.data.task.dealDetails,
        checklistData: this.data.task.checklistDataDto,
        validation: this.data.task.validationRequired,
      };
      checklistComponent.instance.data = data;
      checklistComponent.instance.dataChangeEvent.subscribe(() => {
        this.processInstanceService.emitRefreshProcess();
        this.dynamicDealLifeCycleService.taskIsSubmitted.emit();
        this.dataChangeEvent.emit();
        this.closeEvent.emit();
      });
      this.processChecklistComponent = checklistComponent.instance;
      this.checklistTaskContainer.insert(checklistComponent.hostView);
    });
  }

  insertValidationChecklistTaskComponent() {
    console.log('validation !!');

    this.moduleLoadService.loadModule(ChecklistTaskComponent).then(() => {
      const checklistFactory = this.moduleLoadService.cfr.resolveComponentFactory(ChecklistTaskComponent);
      const checklistComponent = checklistFactory.create(this.checklistTaskContainer.parentInjector);
      const data = { validationChecklistTaskId: this.data.task.id, deal: this.data.task.dealDetails };
      checklistComponent.instance.data = data;
      checklistComponent.instance.dataChangeEvent.subscribe(() => {
        this.processInstanceService.emitRefreshProcess();
        this.dynamicDealLifeCycleService.taskIsSubmitted.emit();
        this.dataChangeEvent.emit();
        this.closeEvent.emit();
      });
      this.processChecklistComponent = checklistComponent.instance;
      this.checklistTaskContainer.insert(checklistComponent.hostView);
    });
  }

  insertUpdateDocumentComponent() {
    this.moduleLoadService.loadModule(ProcessUpdateDocumentTaskComponent).then(() => {
      const updateTaskFactory = this.moduleLoadService.cfr.resolveComponentFactory(ProcessUpdateDocumentTaskComponent);
      const updateTaskComponent = updateTaskFactory.create(this.updateDocumentContainer.parentInjector);
      updateTaskComponent.instance.data = { editDocumentTaskId: this.data.task.editDocumentTaskId };
      updateTaskComponent.instance.footerShown = false;
      updateTaskComponent.instance.dataChangeEvent.subscribe(() => {
        this.processInstanceService.emitRefreshProcess();
        this.dataChangeEvent.emit();
        this.closeEvent.emit();
        this.dynamicDealLifeCycleService.taskIsSubmitted.emit();
      });
      this.processUpdateDocumentTaskComponent = updateTaskComponent.instance;
      this.updateDocumentContainer.insert(updateTaskComponent.hostView);
    });
  }

  validateWorkflowTask() {
    let id: number =
      this.data.task.dynamicValidationRequest != null ? this.data.task.dynamicValidationRequest.id : this.data.task.id;
    this.confirmationDialogService.displayConfirmModal('Would you really to validate this task ?').subscribe(() => {
      this.taskService.validateDynamicRequest(id).subscribe((res) => {
        this.dataChangeEvent.emit();
        this.closeEvent.emit();
        this.dynamicDealLifeCycleService.taskIsSubmitted.emit();
      });
    });
  }

  validateManualTask() {
    let id: number = this.data.task.id;
    this.confirmationDialogService.displayConfirmModal('Would you really to validate this task ?').subscribe(() => {
      this.taskService.validateManualTask(id).subscribe(
        (res) => {
          this.dataChangeEvent.emit();
          this.closeEvent.emit();
        },
        (err) => {
          if (err.status == 400) {
            this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Error,
              'Task already processed',
              'Error',
            );
          }
        },
      );
    });
  }

  rejectWorkflowTask() {
    let taskId: number =
      this.data.task['type'] == SpecificTaskTypeEnum.DYNAMIC_MORE_INFORMATION_REQUEST && this.data.task.answer != null
        ? this.data.task.dynamicValidationRequest.id
        : this.data.task.id;
    this.confirmationDialogService.displayConfirmModal('Would you really to reject this task ?').subscribe(() => {
      this.windowService
        .openWindowDeprecated(
          ReasonOfRejectionComponent,
          { taskId, taskType: 'WORKFLOW_TASK' },
          this.windowConfigService.createConfig(LARGE, 'Reason of rejection'),
          REASON_OF_REJECTION_CONFIG,
        )
        .then((window) =>
          window.onDataChange.subscribe((res) => {
            this.dataChangeEvent.emit();
            this.closeEvent.emit();
          }),
        );
    });
  }

  rejectManualTask() {
    let id: number;
    id = this.data.task.id;
    this.confirmationDialogService.displayConfirmModal('Would you really to reject this task ?').subscribe(() => {
      this.taskService.rejectManualTask(id).subscribe((res) => {
        this.dataChangeEvent.emit();
        this.closeEvent.emit();
      });
    });
  }

  hasRejectOption(): boolean {
    return (
      this.isManualTasks() ||
      this.isMissionTasks() ||
      (this.data.task['type'] == SpecificTaskTypeEnum.DYNAMIC_MORE_INFORMATION_REQUEST &&
        !isNil(this.data.task.answer)) ||
      [
        SpecificTaskTypeEnum.DEAL_VALIDATION_TASK,
        SpecificTaskTypeEnum,
        SpecificTaskTypeEnum.DYNAMIC_VALIDATION_REQUEST,
        SpecificTaskTypeEnum.DELIVERABLE_TASK_INSTANCE_VALIDATION,
        SpecificTaskTypeEnum.VALIDATION_ARTIFACT_TASK,
        SpecificTaskTypeEnum.VALIDATION_STEP_TASK,
        SpecificTaskTypeEnum.UPDATE_DOCUMENT_REQUEST,
        SpecificTaskTypeEnum.VALIDATION_FORM_TASK,
        SpecificTaskTypeEnum.VALIDATION_CHECKLIST_TASK,
        SpecificTaskTypeEnum.GRANT_VALIDATION_TASK,
      ].includes(this.data.task['type'])
    );
  }

  hasValidationOption(): boolean {
    return (
      (this.data.task.type != SpecificTaskTypeEnum.DYNAMIC_MORE_INFORMATION_REQUEST &&
        this.data.task.type != SpecificTaskTypeEnum.UPLOAD_ARTIFACT_TASK &&
        this.data.task.type != SpecificTaskTypeEnum.FILL_MANDATORY_FIELDS_FORM_TASK &&
        this.data.task.type != SpecificTaskTypeEnum.CHECKLIST_TASK) ||
      (this.data.task.type == SpecificTaskTypeEnum.DYNAMIC_MORE_INFORMATION_REQUEST && !isNil(this.data.task.answer))
    );
  }

  hasMissionOption(): boolean {
    return this.data.task.type == SpecificTaskTypeEnum.EXPENSE_TASK;
  }

  isMoreInformationRequest(): boolean {
    return this.data.task.type == SpecificTaskTypeEnum.DYNAMIC_MORE_INFORMATION_REQUEST;
  }

  getRequestText() {
    return isNil(this.data.task.answer) ? this.data.task.requestText : this.data.task.answer;
  }

  rejectTask() {
    if (this.isWorkflowTasks()) this.rejectWorkflowTask();
    else if (this.isManualTasks()) this.rejectManualTask();
    else if (this.data.task['type'] == SpecificTaskTypeEnum.DELIVERABLE_TASK_INSTANCE_VALIDATION)
      this.deliverableTasksValidationComponent.rejectTask();
    else if (this.data.task['type'] == SpecificTaskTypeEnum.VALIDATION_ARTIFACT_TASK)
      this.processValidateArtifactTaskComponent.reject();
    else if (this.data.task['type'] == SpecificTaskTypeEnum.VALIDATION_STEP_TASK)
      this.processValidateStepTaskComponent.reject();
    else if (this.data.task['type'] == SpecificTaskTypeEnum.UPDATE_DOCUMENT_REQUEST)
      this.processUpdateDocumentTaskComponent.reject();
    else if (this.data.task['type'] == SpecificTaskTypeEnum.VALIDATION_FORM_TASK)
      this.processFieldsFormTaskComponent.reject();
    else if (this.data.task['type'] == SpecificTaskTypeEnum.VALIDATION_CHECKLIST_TASK)
      this.processChecklistComponent.reject();
    else if (this.data.task['type'] == SpecificTaskTypeEnum.GRANT_VALIDATION_TASK)
      this.grantStepValidationComponent.reject();
    else if (this.isDealValidationTask()) this.dealAndCompanyValidationTask.reject();
    else if (this.isMissionTasks()) this.addMissionRequestComponent.reject();
  }

  validateTask() {
    console.log(this.data);
    if (this.isWorkflowTasks()) this.validateWorkflowTask();
    else if (this.isManualTasks()) this.validateManualTask();
    else if (this.data.task['type'] == SpecificTaskTypeEnum.DELIVERABLE_TASK_DISPATCH)
      this.deliverableTasksPreValidationComponent.sendTask();
    else if (this.data.task['type'] == SpecificTaskTypeEnum.DELIVERABLE_TASK_INSTANCE)
      this.deliverableTasksValidationComponent.excelLikeStates.next('request excel-like states');
    else if (this.data.task['type'] == SpecificTaskTypeEnum.DELIVERABLE_TASK_INSTANCE_VALIDATION) {
      this.deliverableTasksValidationComponent.validationStep = 'post-validation';
      this.deliverableTasksValidationComponent.excelLikeStates.next('request excel-like states');
      //this.deliverableTasksValidationComponent.confirmTask();
    } else if (this.data.task['type'] == SpecificTaskTypeEnum.UPLOAD_ARTIFACT_TASK)
      this.processUploadTaskGroupComponent.save();
    else if (this.data.task['type'] == SpecificTaskTypeEnum.VALIDATION_ARTIFACT_TASK)
      this.processValidateArtifactTaskComponent.validate();
    else if (this.data.task['type'] == SpecificTaskTypeEnum.VALIDATION_STEP_TASK)
      this.processValidateStepTaskComponent.validate();
    else if (this.data.task['type'] == SpecificTaskTypeEnum.UPDATE_DOCUMENT_REQUEST)
      this.processUpdateDocumentTaskComponent.validate();
    else if (this.data.task['type'] == SpecificTaskTypeEnum.UPDATE_DOCUMENT) {
      this.addDocumentComponent.validate(this.task);
    } else if (
      this.data.task['type'] == SpecificTaskTypeEnum.FILL_MANDATORY_FIELDS_FORM_TASK ||
      this.data.task['type'] == SpecificTaskTypeEnum.VALIDATION_FORM_TASK
    ) {
      this.processFieldsFormTaskComponent.save();
    } else if (this.data.task['type'] == SpecificTaskTypeEnum.CHECKLIST_TASK) {
      this.processChecklistComponent.processChecklistComponent.rendererComponent.submit();
      this.dataChangeEvent.emit();
    } else if (this.data.task['type'] == SpecificTaskTypeEnum.VALIDATION_CHECKLIST_TASK) {
      this.processChecklistComponent.save();
    } else if (this.data.task['type'] == SpecificTaskTypeEnum.GRANT_CHECKLIST_TASK) {
      this.grantDocumentsVerificationChecklistComponent.submit();
    } else if (this.data.task['type'] == SpecificTaskTypeEnum.GRANT_VALIDATION_TASK) {
      this.grantStepValidationComponent.submit();
    } else if (this.data.task['type'] == SpecificTaskTypeEnum.GRANT_ORDER_GENERATION_TASK) {
      this.grantOrderComponent.submit();
    } else if (this.data.task['type'] == SpecificTaskTypeEnum.GRANT_UPLOAD_DOCUMENT_TASK) {
      this.grantTaskUploadDocument.save();
    } else if (this.isDealValidationTask()) {
      this.dealAndCompanyValidationTask.save();
    } else if (this.isDealEvaluationTask()) {
      this.dealAndCompanyEvaluationTask.submit();
    } else if (this.isMissionTasks()) this.addMissionRequestComponent.accept();
  }

  saveChecklist() {
    this.processChecklistComponent.processChecklistComponent.rendererComponent.saveChecklistTask();
  }

  handleRequestInfo() {
    this.data.task['type'] == SpecificTaskTypeEnum.DYNAMIC_MORE_INFORMATION_REQUEST
      ? this.answerToRequest()
      : this.moreInformationRequest();
  }

  moreInformationRequest() {
    const reqId = !isNil(this.data.task.answer) ? this.data.task.dynamicValidationRequest.id : this.data.task.id;
    const mirId = !isNil(this.data.task.answer) ? this.data.task.id : null;
    this.taskService.postDynamicMoreInformationRequest(reqId, mirId, this.data.task.comment).subscribe((res) => {
      this.dataChangeEvent.emit();
      this.closeEvent.emit();
    });
  }

  answerToRequest() {
    this.taskService
      .answerToDynamicMoreInformationRequest(this.data.task.id, this.data.task.comment)
      .subscribe((res) => {
        this.dataChangeEvent.emit();
        this.closeEvent.emit();
      });
  }

  hasChecklistSection(): boolean {
    return (
      (this.data.task['type'] == SpecificTaskTypeEnum.DYNAMIC_VALIDATION_REQUEST &&
        !isNil(this.data.task.dynamicStatusModificationRequest.checkListData)) ||
      (this.data.task['type'] == SpecificTaskTypeEnum.DYNAMIC_MORE_INFORMATION_REQUEST &&
        this.data.task.answer != null &&
        !isNil(this.data.task.dynamicValidationRequest.dynamicStatusModificationRequest.checkListData))
    );
  }

  displayNotificationByMessage(message: string) {
    if (message == 'Rejection') {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Success,
        'Task rejected successfully',
        'Success',
      );
    }
    if (message == 'Validation') {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Success,
        'Task validated successfully',
        'Success',
      );
    }
    if (message == 'Unauthorized') {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Task already submitted',
        'Error',
      );
    }
    if (message == 'Unspecified Period') {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Please specify the period',
        'Period Required',
      );
    }
  }

  getCompanyNames(task: any): string {
    if (task.companyValidator) {
      return task.companyValidator.name;
    }
    if (task.companiesValidators && task.companiesValidators.length > 0) {
      return task.companiesValidators.map((c) => c.name).join(', ');
    }
    return '';
  }

  isChecklist(): boolean {
    return this.data.task['type'] == SpecificTaskTypeEnum.CHECKLIST_TASK;
  }

  private insertUploadDocumentStepComponent() {
    this.isUploadTask = true;
    this.moduleLoadService.loadModule(GrantTaskUploadComponent).then(() => {
      const grantDocumentsUploadFactory = this.moduleLoadService.cfr.resolveComponentFactory(GrantTaskUploadComponent);
      const grantUploadTaskComponent = grantDocumentsUploadFactory.create(
        this.grantDocumentsUploadContainer.parentInjector,
      );
      if (this.data.task.documents == null) this.data.task.documents = [];
      this.data.grantRelated = true;
      grantUploadTaskComponent.instance.data = this.data;
      grantUploadTaskComponent.instance.dataChangeEvent.subscribe(() => {
        this.dataChangeEvent.emit();
        this.closeEvent.emit();
      });
      grantUploadTaskComponent.instance.onUploadFinished.subscribe((val) => {
        this.uploadDocumentsDone = val;
      });
      this.grantDocumentsUploadContainer.insert(grantUploadTaskComponent.hostView);
      this.grantTaskUploadDocument = grantUploadTaskComponent.instance;
    });
  }
}
