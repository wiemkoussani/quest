import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MissionRequestWindowComponent } from './components/mission-request-window/mission-request-window.component';
import { TreeTableModule } from 'primeng/treetable';
import { ToastModule } from 'primeng/toast';
import { TableModule } from 'primeng/table';
import {
  TableIconsModule,
  TextLimitPipeModule,
  FroalaDirectiveModule,
  InputValidationDirectiveModule,
  MultipleValuesGridColumnDirectiveModule,
  NumberFormatDirectiveModule,
  NumberFormatPipeModule,
  SearchDirectiveModule,
  TableFilterDirectiveModule,
  UploadFileModule,
  QuestTableModule,
} from 'utils-lib';
import { MissionRequestService } from './services/mission-request.service';
import { SelectButtonModule } from 'primeng/selectbutton';
import { TranslateModule } from '@ngx-translate/core';
import { RadioButtonModule } from 'primeng/radiobutton';
import { PaginatorModule } from 'primeng/paginator';
import { FieldsetModule } from 'primeng/fieldset';
import { ButtonModule } from 'primeng/button';
import { AddMissionRequestComponent } from './components/add-mission-request/add-mission-request.component';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { MenubarModule } from 'primeng/menubar';
import { CalendarModule as calendarModule } from 'primeng/calendar';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { MissionRequestDetailsComponent } from './components/mission-request-details/mission-request-details.component';
import { AddTransportReservationComponent } from './components/add-transport-reservation/add-transport-reservation.component';
import { AddOtherReservationComponent } from './components/add-other-reservation/add-other-reservation.component';
import { BudgetListComponent } from './components/budget-list/budget-list.component';
import { AddNewBudgetComponent } from './components/add-new-budget/add-new-budget.component';
import { MissionRequestDocumentComponent } from './components/mission-request-document/mission-request-document.component';
import { MissionService } from './services/mission.service';
import { MissionsComponent } from './components/missions/missions.component';
import { MissionDetailsComponent } from './components/mission-details/mission-details.component';
import { MissionProfileComponent } from './components/mission-profile/mission-profile.component';
import { RealReservationsComponent } from './components/Reservations/real-reservations/real-reservations.component';
import { AddRealTransportReservationComponent } from './components/Reservations/add-real-transport-reservation/add-real-transport-reservation.component';
import { AddRealOtherReservationComponent } from './components/Reservations/add-real-other-reservation/add-real-other-reservation.component';
import { MissionDocumentComponent } from './components/mission-document/mission-document.component';
import { ExpenseWindowComponent } from './components/Expense/expense-window/expense-window.component';
import { AddExpenseComponent } from './components/Expense/add-expense/add-expense.component';
import { WorkEvolutionCalendarComponent } from './components/work/work-evolution-calendar/work-evolution-calendar.component';
import { MissionActivitiesComponent } from './components/work/mission-activities/mission-activities.component';
import { AddWorkComponent } from './components/work/add-work/add-work.component';
import { WorkListComponent } from './components/work/work-list/work-list.component';
import { ValidatorComponent } from './components/validator/validator.component';
import { MissionRequestReservationsComponent } from './components/mission-request-reservations/mission-request-reservations.component';
import { FroalaEditorModule, FroalaViewModule } from 'angular-froala-wysiwyg';
import { MissionReservationsComponent } from './components/mission-reservations/mission-reservations.component';
import { CheckboxModule } from 'primeng/checkbox';
import { QtDashboardModule } from 'qt-dashboard';
import { ToolbarModule } from 'primeng/toolbar';
import { MissionReportingComponent } from './components/mission-reporting/mission-reporting.component';
import { HighchartsChartModule } from 'highcharts-angular';
import { MissionReportPdfComponent } from './components/PDF-generating/mission-report-pdf/mission-report-pdf.component';
import { MissionExpenseReportComponent } from './components/PDF-generating/mission-expense-report/mission-expense-report.component';
import { ExpensesRepartitionChartComponent } from './components/mission-reports-components/expenses-repartition-chart/expenses-repartition-chart.component';
import { TableBudgetsExpensesComponent } from './components/mission-reports-components/table-budgets-expenses/table-budgets-expenses.component';
import { ExpensesBudgetsBarchartComponent } from './components/mission-reports-components/expenses-budgets-barchart/expenses-budgets-barchart.component';
import { MissionReportFeedbackComponent } from './components/mission-reports-components/mission-report-feedback/mission-report-feedback.component';
import { MissionAdvanceListComponent } from './components/mission-advance/mission-advance-list/mission-advance-list.component';
import { AddMissionAdvanceComponent } from './components/mission-advance/add-mission-advance/add-mission-advance.component';
import { TabViewModule } from 'primeng/tabview';
import { SpeedDialModule } from 'primeng/speeddial';
import { MissionOtherReservationRequestsService } from './services/mission-other-reservation-requests.service';
import { MissionTransportReservationRequestsService } from './services/mission-transport-reservation-requests.service';
import { MissionParametersService } from './services/mission-parameters.service';
import { MissionRequestBudgetsService } from './services/mission-request-budgets.service';

@NgModule({
  declarations: [
    MissionRequestWindowComponent,
    AddMissionRequestComponent,
    MissionRequestDetailsComponent,
    AddTransportReservationComponent,
    AddOtherReservationComponent,
    BudgetListComponent,
    AddNewBudgetComponent,
    MissionRequestDocumentComponent,
    MissionsComponent,
    MissionDetailsComponent,
    MissionProfileComponent,
    RealReservationsComponent,
    AddRealTransportReservationComponent,
    AddRealOtherReservationComponent,
    MissionDocumentComponent,
    ExpenseWindowComponent,
    AddExpenseComponent,
    WorkEvolutionCalendarComponent,
    MissionActivitiesComponent,
    AddWorkComponent,
    WorkListComponent,
    ValidatorComponent,
    MissionRequestReservationsComponent,
    MissionReservationsComponent,
    MissionReportingComponent,
    MissionReportPdfComponent,
    MissionExpenseReportComponent,
    ExpensesRepartitionChartComponent,
    TableBudgetsExpensesComponent,
    ExpensesBudgetsBarchartComponent,
    MissionReportFeedbackComponent,
    MissionAdvanceListComponent,
    AddMissionAdvanceComponent,
  ],
  imports: [
    CommonModule,
    TreeTableModule,
    ToastModule,
    QuestTableModule,
    TableIconsModule,
    TableModule,
    SelectButtonModule,
    RadioButtonModule,
    TranslateModule,
    PaginatorModule,
    ButtonModule,
    FieldsetModule,
    ReactiveFormsModule,
    FormsModule,
    MenubarModule,
    calendarModule,
    AutoCompleteModule,
    UploadFileModule,
    SearchDirectiveModule,
    MultipleValuesGridColumnDirectiveModule,
    NumberFormatPipeModule,
    NumberFormatDirectiveModule,
    InputValidationDirectiveModule,
    FroalaEditorModule,
    FroalaViewModule,
    FroalaDirectiveModule,
    ToolbarModule,
    HighchartsChartModule,
    CheckboxModule,
    TabViewModule,
    SpeedDialModule,
    QtDashboardModule,
    TextLimitPipeModule,
  ],
  providers: [
    MissionRequestService,
    MissionOtherReservationRequestsService,
    MissionTransportReservationRequestsService,
    MissionParametersService,
    MissionRequestBudgetsService,
    AddMissionRequestComponent,
    MissionService,
  ],
  // entryComponents: [MissionsComponent],
})
export class MissionRequestModule {}
