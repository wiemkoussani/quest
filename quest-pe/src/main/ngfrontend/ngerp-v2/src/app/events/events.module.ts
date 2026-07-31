import { NgModule } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { EventsListComponent } from './components/events-list/events-list.component';
import { EventsDialogComponent } from './components/events-dialog/events-dialog.component';
import { ButtonModule } from 'primeng/button';
import {
  CountriesTreeDirectiveModule,
  FeatureToggleDirectiveModule,
  InputValidationDirectiveModule,
  MultipleValuesGridColumnDirectiveModule,
  SearchDirectiveModule,
  TextLimitPipeModule,
  UploadFileModule,
  QuestTableModule,
  GlobalSearchModule,
} from 'utils-lib';
import { TooltipModule } from 'primeng/tooltip';
import { DialogModule } from 'primeng/dialog';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { CalendarModule as calendarModule } from 'primeng/calendar';
import { ToastModule } from 'primeng/toast';
import { EventsOverviewComponent } from './components/events-overview/events-overview.component';
import { TabViewModule } from 'primeng/tabview';
import { ToolbarModule } from 'primeng/toolbar';
import { TableModule } from 'primeng/table';
import { TranslateModule } from '@ngx-translate/core';
import { OverlayPanelModule } from 'primeng/overlaypanel';
import { RippleModule } from 'primeng/ripple';
import { SpeedDialModule } from 'primeng/speeddial';
import { UtilsModule } from '../utils/utils.module';
@NgModule({
  imports: [
    QuestTableModule,
    TableModule,
    CommonModule,
    FormsModule,
    ButtonModule,
    TableModule,
    TextLimitPipeModule,
    TooltipModule,
    DialogModule,
    AutoCompleteModule,
    calendarModule,
    ToastModule,
    SearchDirectiveModule,
    UploadFileModule,
    CountriesTreeDirectiveModule,
    MultipleValuesGridColumnDirectiveModule,
    InputValidationDirectiveModule,
    TabViewModule,
    TranslateModule,
    ToolbarModule,
    FeatureToggleDirectiveModule,
    OverlayPanelModule,
    RippleModule,
    SpeedDialModule,
    UtilsModule,
    GlobalSearchModule,
  ],
  declarations: [EventsListComponent, EventsDialogComponent, EventsOverviewComponent],
  // entryComponents: [EventsListComponent, EventsDialogComponent, EventsOverviewComponent],
})
export class EventsModule {}
