import { NgModule } from '@angular/core';
import { AlertsComponent } from './components/alerts/alerts.component';
import { CommonModule } from '@angular/common';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { AlertsService } from './services/alerts.service';
import { ButtonModule } from 'primeng/button';
import { SelectButtonModule } from 'primeng/selectbutton';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { CalendarModule } from 'primeng/calendar';
import { TableModule } from 'primeng/table';
import {
  CountriesTreeDirectiveModule,
  FroalaDirectiveModule,
  GlobalSearchModule,
  NumberFormatDirectiveModule,
  NumberFormatPipeModule,
  QuestTableModule,
  SearchDirectiveModule,
  TextLimitPipeModule,
} from 'utils-lib';
import { CardModule } from 'primeng/card';
import { DialogModule } from 'primeng/dialog';
import { ToastModule } from 'primeng/toast';
import { ToolbarModule } from 'primeng/toolbar';
import { FroalaEditorModule, FroalaViewModule } from 'angular-froala-wysiwyg';
import { AddAlertComponent } from './components/add-alert/add-alert.component';
import { CountryTreeModule } from '../utils/components/country-tree/country-tree.component';
import { TabViewModule } from 'primeng/tabview';
import { AlertNotificationComponent } from './components/alert-notification/alert-notification.component';
import { FirstLetterUppercasePipeModule } from '../utils/pipes/first-letter-upper-case.pipe';
import { OverlayPanelModule } from 'primeng/overlaypanel';
import { AlertNotificationDetailsComponent } from './components/alert-notification-details/alert-notification-details.component';
import { TranslateModule } from '@ngx-translate/core';
import { TooltipModule } from 'primeng/tooltip';
import { SidebarModule } from 'primeng/sidebar';
import { SpeedDialModule } from 'primeng/speeddial';
import { RippleModule } from 'primeng/ripple';
import { SavedSearchModule } from '../utils/modules/saved-search/saved-search.module';
import { UtilsModule } from '../utils/utils.module';
import { FieldsetModule } from 'primeng/fieldset';
import { ComplianceAlertModule } from '../compliance-alert/compliance-alert.module';
import { AlertDelegationComponent } from './components/add-delegation/alert-delegation.component';

@NgModule({
  imports: [
    CommonModule,
    FormsModule,
    ButtonModule,
    SelectButtonModule,
    AutoCompleteModule,
    CalendarModule,
    TableModule,
    NumberFormatPipeModule,
    TextLimitPipeModule,
    CardModule,
    DialogModule,
    ToastModule,
    ToolbarModule,
    FroalaEditorModule,
    FroalaViewModule,
    FroalaDirectiveModule,
    SearchDirectiveModule,
    CountriesTreeDirectiveModule,
    NumberFormatDirectiveModule,
    ReactiveFormsModule,
    CountryTreeModule,
    QuestTableModule,
    TabViewModule,
    FirstLetterUppercasePipeModule,
    OverlayPanelModule,
    TranslateModule,
    TooltipModule,
    SidebarModule,
    SpeedDialModule,
    RippleModule,
    SavedSearchModule,
    UtilsModule,
    FieldsetModule,
    ComplianceAlertModule,
    GlobalSearchModule,
  ],
  declarations: [
    AlertsComponent,
    AddAlertComponent,
    AlertNotificationComponent,
    AlertNotificationDetailsComponent,
    AlertDelegationComponent,
  ],
  providers: [AlertsService],
  // entryComponents: [AlertsComponent, AddAlertComponent, AlertNotificationComponent, AlertNotificationDetailsComponent],
})
export class AlertsModule {}
