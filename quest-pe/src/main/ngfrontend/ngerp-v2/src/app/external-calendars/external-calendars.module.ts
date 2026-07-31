import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { AutoCompleteModule } from 'primeng/autocomplete';
import {
  InputValidationDirectiveModule,
  QuestTableModule,
  SearchDirectiveModule,
  StripHtmlPipeModule,
  TextLimitPipeModule,
} from 'utils-lib';
import { ButtonModule } from 'primeng/button';
import { SharedModule } from 'primeng/api';
import { InputTextModule } from 'primeng/inputtext';
import { PaginatorModule } from 'primeng/paginator';
import { TranslateModule } from '@ngx-translate/core';
import { ExternalCalendarsComponent } from './components/external-calendars/external-calendars.component';
import { FieldsetModule } from 'primeng/fieldset';
import { AccordionModule } from 'primeng/accordion';
import { DragDropModule } from '@angular/cdk/drag-drop';
import { FormsModule } from '@angular/forms';
import { ExternalCalendarsAccountListComponent } from './components/external-calendars-account-list/external-calendars-account-list.component';
import { EditExternalCalendarComponent } from './components/edit-external-calendar/edit-external-calendar.component';
import { EditExternalAccountComponent } from './components/edit-external-account/edit-external-account.component';

@NgModule({
  declarations: [
    ExternalCalendarsComponent,
    ExternalCalendarsAccountListComponent,
    EditExternalCalendarComponent,
    EditExternalAccountComponent,
  ],
  imports: [
    CommonModule,
    AutoCompleteModule,
    SearchDirectiveModule,
    ButtonModule,
    SharedModule,
    InputTextModule,
    InputValidationDirectiveModule,
    PaginatorModule,
    TranslateModule,
    FieldsetModule,
    AccordionModule,
    DragDropModule,
    FormsModule,
    TextLimitPipeModule,
    StripHtmlPipeModule,
    QuestTableModule,
  ],
})
export class ExternalCalendarsModule {}
