import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { ButtonModule } from 'primeng/button';
import { DropdownModule } from 'primeng/dropdown';
import { InputSwitchModule } from 'primeng/inputswitch';
import { PanelModule } from 'primeng/panel';
import { TableModule } from 'primeng/table';
import { ToastModule } from 'primeng/toast';
import { TooltipModule } from 'primeng/tooltip';
import { FieldsetModule } from 'primeng/fieldset';
import { AccordionModule } from 'primeng/accordion';
import {
  TableIconsModule,
  FroalaDirectiveModule,
  SearchDirectiveModule,
  CountriesTreeDirectiveModule,
  SectorsTreeDirectiveModule,
  QuestTableModule,
} from 'utils-lib';
import { GlobalDeleteDirectiveModule } from '../utils/directives/global-delete.directive';
import { FormsModule } from '@angular/forms';
import { CalendarModule as calendarModule } from 'primeng/calendar';
import { AddComplianceAlertComponent } from './components/add-compliance-alert/add-compliance-alert.component';
import { ComplianceAlertListComponent } from './components/compliance-alert-list/compliance-alert-list.component';
import { StepsModule } from 'primeng/steps';
import { MenuItem } from 'primeng/api';
import { AlertBasicInfoComponent } from './components/add-compliance-alert/alert-basic-info/alert-basic-info.component';
import { AlertMonitoringTargetComponent } from './components/add-compliance-alert/alert-monitoring-target/alert-monitoring-target.component';
import { AlertAlertingRuleComponent } from './components/add-compliance-alert/alert-alerting-rule/alert-alerting-rule.component';
import { AlertNotificationRuleComponent } from './components/add-compliance-alert/alert-notification-rule/alert-notification-rule.component';
import { RadioButtonModule } from 'primeng/radiobutton';
import { CheckboxModule } from 'primeng/checkbox';
import { TranslateModule } from '@ngx-translate/core';
import { MessagesModule } from 'primeng/messages';

@NgModule({
  declarations: [
    AddComplianceAlertComponent,
    ComplianceAlertListComponent,
    AlertBasicInfoComponent,
    AlertMonitoringTargetComponent,
    AlertAlertingRuleComponent,
    AlertNotificationRuleComponent,
  ],
  imports: [
    FormsModule,
    QuestTableModule,
    TableModule,
    TableIconsModule,
    ToastModule,
    GlobalDeleteDirectiveModule,
    ButtonModule,
    PanelModule,
    AutoCompleteModule,
    CommonModule,
    FroalaDirectiveModule,
    DropdownModule,
    InputSwitchModule,
    SearchDirectiveModule,
    CountriesTreeDirectiveModule,
    SectorsTreeDirectiveModule,
    TooltipModule,
    calendarModule,
    FieldsetModule,
    AccordionModule,
    StepsModule,
    RadioButtonModule,
    CheckboxModule,
    TranslateModule,
    MessagesModule,
  ],
  exports: [ComplianceAlertListComponent],
  // entryComponents: [AddComplianceAlertComponent, ComplianceAlertListComponent],
})
export class ComplianceAlertModule {}
