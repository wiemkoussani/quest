import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { CalendarModule as calendarModule } from 'primeng/calendar';
import { DialogModule } from 'primeng/dialog';
import { ToastModule } from 'primeng/toast';
import {
  SearchDirectiveModule,
  NumberFormatPipeModule,
  NumberFormatDirectiveModule,
  MultipleFormatPipeModule,
  RateFormatPipeModule,
} from 'utils-lib';
import { InvestorCashflowScheduleComponent } from './components/investor-cashflow-schedule/investor-cashflow-schedule.component';
import { TableModule } from 'primeng/table';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { ToolbarModule } from 'primeng/toolbar';
import { LimitToPipeModule } from 'window-lib';
import { TranslateModule } from '@ngx-translate/core';
import { TooltipModule } from 'primeng/tooltip';
import { SidebarModule } from 'primeng/sidebar';
import { FieldsetModule } from 'primeng/fieldset';

@NgModule({
  imports: [
    TableModule,
    CommonModule,
    FormsModule,
    ReactiveFormsModule,
    DialogModule,
    AutoCompleteModule,
    calendarModule,
    ToastModule,
    SearchDirectiveModule,
    SearchDirectiveModule,
    ToolbarModule,
    NumberFormatDirectiveModule,
    NumberFormatPipeModule,
    MultipleFormatPipeModule,
    RateFormatPipeModule,
    LimitToPipeModule,
    TranslateModule,
    TooltipModule,
    SidebarModule,
    FieldsetModule,
  ],
  declarations: [InvestorCashflowScheduleComponent],
  // entryComponents: [InvestorCashflowScheduleComponent],
})
export class InvestorCashflowScheduleModule {}
