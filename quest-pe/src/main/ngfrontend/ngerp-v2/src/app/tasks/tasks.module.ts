import { NgModule } from '@angular/core';
import { CommonModule, TitleCasePipe } from '@angular/common';
import { TasksComponent } from './components/tasks/tasks.component';
import { CardModule } from 'primeng/card';
import { InputTextModule } from 'primeng/inputtext';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { ConfirmDialogModule } from 'primeng/confirmdialog';
import { ConfirmationService } from 'primeng/api';
import { DialogModule } from 'primeng/dialog';
import { OverlayPanelModule } from 'primeng/overlaypanel';
import { ReasonOfRejectionComponent } from './components/reason-of-rejection/reason-of-rejection.component';
import { TabViewModule } from 'primeng/tabview';
import { TooltipModule } from 'primeng/tooltip';
import { DeliverableTasksValidationComponent } from './components/deliverable-tasks-validation/deliverable-tasks-validation.component';
import { ToastModule } from 'primeng/toast';
import { TableModule } from 'primeng/table';
import { AccordionModule } from 'primeng/accordion';
import { CheckboxModule } from 'primeng/checkbox';
import { DeliverableTasksPreValidationComponent } from './components/deliverable-tasks-pre-validation/deliverable-tasks-pre-validation.component';
import { LimitToPipeModule } from 'window-lib';
import { FroalaViewModule } from 'angular-froala-wysiwyg';
import { ScenarioPeriodModule } from '../deliverables/components/scenario-period/scenario-period.component';
import { ObsoleteSelectionComponent } from './components/process-tasks-notifications/obsolete-selection/obsolete-selection.component';
import { ProcessValidateArtifactTaskComponent } from './components/process-tasks-notifications/instance-task-validator/process-validate-artifact-task.component';
import { UploadArtifactComponent } from './components/process-tasks-notifications/instance-task-uploder/process-upload-task/upload-artifact.component';
import { ProcessValidateStepTaskComponent } from './components/process-tasks-notifications/intance-step-task/process-validate-step-task.component';
import { ProcessUploadTaskGroupComponent } from './components/process-tasks-notifications/instance-task-uploder/process-upload-task-group.component';
import { ProcessTasksNotificationsComponent } from './components/process-tasks-notifications/process-tasks-notifications.component';
import { ProcessItemsModule } from '../utils/components/process-items/ordered-items.component';
import { PeriodIdentifierInputModule } from '../deliverables/components/period-identifier-input/period-identifier-input.component';
import { MetricExcelLikeModule } from '../deliverables/components/metric-excel-like/metric-excel-like.component';
import { ManualTaskComponent } from './components/manual-task/manual-task.component';
import { AddManualTaskComponent } from './components/add-manual-task/add-manual-task.component';
import {
  FroalaDirectiveModule,
  MultipleValuesGridColumnDirectiveModule,
  SearchDirectiveModule,
  SectorsTreeDirectiveModule,
  UploadFileModule,
  QuestTableModule,
  GlobalSearchModule,
} from 'utils-lib';
import { AddDelegationComponent } from './components/add-delegation/add-delegation.component';
import { DocumentRBACConfigComponent } from '../role-access-management/components/document-rbacconfig/document-rbacconfig.component';
import { ProcessUpdateDocumentTaskComponent } from './components/process-tasks-notifications/upload-document-task/process-update-document-task.component';
import { FieldsetModule } from 'primeng/fieldset';
import { InputSwitchModule } from 'primeng/inputswitch';
import { TreeModule } from 'primeng/tree';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { CalendarModule } from 'primeng/calendar';
import { TaskDetailsComponent } from './components/task-details/task-details.component';
import { FirstLetterUppercasePipeModule } from '../utils/pipes/first-letter-upper-case.pipe';
import { TranslateModule } from '@ngx-translate/core';
import { FillMandatoryFieldsFormTaskComponent } from './components/process-tasks-notifications/fill-mandatory-fields-form-task/fill-mandatory-fields-form-task.component';
import { ChecklistTaskComponent } from './components/process-tasks-notifications/checklist-task/checklist-task.component';
import { CompanyAndDealModule } from 'company-deal-lib';
import { PipelineModule } from '../pipeline/pipeline.module';
import { DealAndCompanyEvaluationTaskComponent } from './components/deal-and-company-evaluation-task/deal-and-company-evaluation-task.component';
import { DealAndCompanyValidationTaskComponent } from './components/deal-and-company-validation-task/deal-and-company-validation-task.component';
import { RadioButtonModule } from 'primeng/radiobutton';

@NgModule({
  imports: [
    CommonModule,
    CardModule,
    InputTextModule,
    ConfirmDialogModule,
    FormsModule,
    DialogModule,
    OverlayPanelModule,
    FroalaDirectiveModule,
    TabViewModule,
    TooltipModule,
    ToastModule,
    TableModule,
    AccordionModule,
    CheckboxModule,
    FieldsetModule,
    UploadFileModule,
    LimitToPipeModule,
    FroalaViewModule,
    InputSwitchModule,
    TreeModule,
    SectorsTreeDirectiveModule,
    AutoCompleteModule,
    CalendarModule,
    SearchDirectiveModule,
    ReactiveFormsModule,
    ScenarioPeriodModule,
    ProcessItemsModule,
    PeriodIdentifierInputModule,
    MetricExcelLikeModule,
    QuestTableModule,
    MultipleValuesGridColumnDirectiveModule,
    FirstLetterUppercasePipeModule,
    TranslateModule,
    CompanyAndDealModule,
    RadioButtonModule,
    PipelineModule,
    GlobalSearchModule,
  ],
  declarations: [
    DealAndCompanyEvaluationTaskComponent,
    TasksComponent,
    ReasonOfRejectionComponent,
    DeliverableTasksValidationComponent,
    DeliverableTasksPreValidationComponent,
    // ScenarioPeriodComponent
    ObsoleteSelectionComponent,
    ProcessValidateArtifactTaskComponent,
    UploadArtifactComponent,
    ProcessValidateStepTaskComponent,
    ProcessUploadTaskGroupComponent,
    ProcessTasksNotificationsComponent,
    ManualTaskComponent,
    AddManualTaskComponent,
    AddDelegationComponent,
    DocumentRBACConfigComponent,
    ProcessUpdateDocumentTaskComponent,
    TaskDetailsComponent,
    FillMandatoryFieldsFormTaskComponent,
    ChecklistTaskComponent,
    DealAndCompanyValidationTaskComponent,
  ],
  providers: [ConfirmationService, TitleCasePipe],
  exports: [
    TasksComponent,
    ReasonOfRejectionComponent,
    DeliverableTasksValidationComponent,
    DeliverableTasksPreValidationComponent,
    ProcessTasksNotificationsComponent,
    ProcessUploadTaskGroupComponent,
    ProcessValidateStepTaskComponent,
    UploadArtifactComponent,
    ProcessValidateArtifactTaskComponent,
    ObsoleteSelectionComponent,
    ManualTaskComponent,
    AddManualTaskComponent,
    AddDelegationComponent,
    DocumentRBACConfigComponent,
    ProcessUpdateDocumentTaskComponent,
    TaskDetailsComponent,
  ],
})
export class TasksModule {}
