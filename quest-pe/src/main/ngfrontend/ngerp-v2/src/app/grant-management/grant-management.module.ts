import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { GrantListComponent } from './components/grant-list/grant-list.component';
import { GrantProjectListComponent } from './components/grant-project-list/grant-project-list.component';
import { GrantProjectWindowComponent } from './components/grant-project-window/grant-project-window.component';
import { GrantProjectDetailsComponent } from './components/grant-project-window/grant-project-details/grant-project-details.component';
import { GrantStatusComponent } from './components/grant-status/grant-status.component';
import { PromoterDetailsComponent } from './components/promoter-details/promoter-details.component';
import { MenubarModule } from 'primeng/menubar';
import { FormsModule } from '@angular/forms';
import { TranslateModule } from '@ngx-translate/core';
import { AutoCompleteModule } from 'primeng/autocomplete';
import {
  FroalaDirectiveModule,
  InputValidationDirectiveModule,
  SearchDirectiveModule,
  UploadFileModule,
  NumberFormatPipeModule,
  CategoriesTreeDirectiveModule
} from 'utils-lib';
import { FieldsetModule } from 'primeng/fieldset';
import { InputTextModule } from 'primeng/inputtext';
import { GrantCompanyDetailsComponent } from './components/grant-company-details/grant-company-details.component';
import { CalendarModule } from 'primeng/calendar';
import { TreeTableModule } from 'primeng/treetable';
import { ProjectDetailsComponent } from './components/project-details/project-details.component';
import { GrantDetailsComponent } from './components/grant-details/grant-details.component';
import { GrantProfileComponent } from './components/grant-profile/grant-profile.component';
import { GrantInvestmentPlanComponent } from './components/grant-investment-plan/grant-investment-plan.component';
import { GrantFinancialPlanComponent } from './components/grant-financial-plan/grant-financial-plan.component';
import { OverlayPanelModule } from 'primeng/overlaypanel';
import { GrantDocumentsComponent } from './components/grant-documents/grant-documents.component';
import { EconomicPerformanceInfoComponent } from './components/grant-information/economic-performance-info/economic-performance-info.component';
import { EconomicSectorsInfoComponent } from './components/grant-information/economic-sectors-info/economic-sectors-info.component';
import { NationalInterestProjectInfoComponent } from './components/grant-information/national-interest-project-info/national-interest-project-info.component';
import { PrioritySectorsInfoComponent } from './components/grant-information/priority-sectors-info/priority-sectors-info.component';
import { RegionalDevelopmentGrantInfoComponent } from './components/grant-information/regional-development-grant-info/regional-development-grant-info.component';
import { SustainableDevelopmentInfoComponent } from './components/grant-information/sustainable-development-info/sustainable-development-info.component';
import { GrantCompanyListComponent } from './components/grant-company-list/grant-company-list.component';
import { GrantTeamComponent } from './components/grant-team/grant-team.component';
import { AccordionModule } from 'primeng/accordion';
import { GrantOrderComponent } from './components/grant-order/grant-order.component';
import { StepsModule } from 'primeng/steps';
import { GrantProcessComponent } from './components/grant-process/grant-process.component';
import { GrantFirstSliceComponent } from './components/grant-first-slice/grant-first-slice.component';
import { GrantSecondSliceComponent } from './components/grant-second-slice/grant-second-slice.component';
import { ToastModule } from 'primeng/toast';
import { GrantPdfInfoEntryComponent } from './components/grant-pdf-info-entry/grant-pdf-info-entry.component';
import { GrantPdfReviewComponent } from './components/grant-pdf-review/grant-pdf-review.component';
import { GrantPdfValidationComponent } from './components/grant-pdf-validation/grant-pdf-validation.component';
import { ProcessItemsModule } from '../utils/components/process-items/ordered-items.component';
import { UnlockRequestsHistoryComponent } from './components/unlock-requests-history/unlock-requests-history.component';
import { GrantProcessStepsComponent } from './components/grant-process-steps/grant-process-steps.component';
import { TableModule } from 'primeng/table';
import { GrantOrderViewComponent } from './components/grant-order-view/grant-order-view.component';
import { PanelModule } from 'primeng/panel';
import { TabViewModule } from 'primeng/tabview';
import { GrantOrderUploadComponent } from './components/grant-order-upload/grant-order-upload.component';
import { GrantOrderDocumentDirectiveModule } from '../utils/directives/grant-order-document.directive';
import { GrantDocumentsVerificationChecklistComponent } from './components/grant-documents-verification-checklist/grant-documents-verification-checklist.component';
import { InputTextareaModule } from 'primeng/inputtextarea';
import { GrantStepValidationComponent } from './components/grant-step-validation/grant-step-validation.component';
import { UnlockRequestReceptionProgressComponent } from './components/unlock-request-reception-progress/unlock-request-reception-progress.component';
import { CheckListDocsProgressComponent } from './components/check-list-docs-progress/check-list-docs-progress.component';
import { GrantImportHistoryComponent } from './components/grant-import-history/grant-import-history.component';
import { GrantTaskUploadComponent } from './components/grant-task-upload/grant-task-upload.component';
import {CheckboxModule} from "primeng/checkbox";
import {QuestTableModule} from "utils-lib";
import { CommaNumberPipePipe } from './services/comma-number-pipe.pipe';

@NgModule({
  declarations: [
    GrantListComponent,
    GrantProjectListComponent,
    GrantProjectWindowComponent,
    GrantProjectDetailsComponent,
    GrantStatusComponent,
    PromoterDetailsComponent,
    GrantCompanyDetailsComponent,
    ProjectDetailsComponent,
    GrantDetailsComponent,
    GrantProfileComponent,
    GrantInvestmentPlanComponent,
    GrantFinancialPlanComponent,
    GrantDocumentsComponent,
    EconomicPerformanceInfoComponent,
    EconomicSectorsInfoComponent,
    NationalInterestProjectInfoComponent,
    PrioritySectorsInfoComponent,
    RegionalDevelopmentGrantInfoComponent,
    SustainableDevelopmentInfoComponent,
    GrantCompanyListComponent,
    GrantTeamComponent,
    GrantOrderComponent,
    GrantProcessComponent,
    GrantFirstSliceComponent,
    GrantSecondSliceComponent,
    GrantPdfInfoEntryComponent,
    GrantPdfReviewComponent,
    GrantPdfValidationComponent,
    UnlockRequestsHistoryComponent,
    GrantProcessStepsComponent,
    GrantOrderViewComponent,
    GrantOrderUploadComponent,
    GrantDocumentsVerificationChecklistComponent,
    GrantStepValidationComponent,
    UnlockRequestReceptionProgressComponent,
    CheckListDocsProgressComponent,
    GrantImportHistoryComponent,
    GrantTaskUploadComponent,
    CommaNumberPipePipe,
  ],
  imports: [
    CommonModule,
    QuestTableModule,
    TableModule,
    MenubarModule,
    FormsModule,
    TranslateModule,
    AutoCompleteModule,
    SearchDirectiveModule,
    InputValidationDirectiveModule,
    FieldsetModule,
    InputTextModule,
    CalendarModule,
    TreeTableModule,
    NumberFormatPipeModule,
    OverlayPanelModule,
    AccordionModule,
    StepsModule,
    ToastModule,
    ProcessItemsModule,
    PanelModule,
    TabViewModule,
    UploadFileModule,
    GrantOrderDocumentDirectiveModule,
    InputTextareaModule,
    CategoriesTreeDirectiveModule,
    FroalaDirectiveModule,
    CheckboxModule,
  ],
})
export class GrantManagementModule {}
