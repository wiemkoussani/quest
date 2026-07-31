import { NgModule } from '@angular/core';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { CommonModule, NgIf } from '@angular/common';
import { CashflowsListComponent } from './components/cashflows-list/cashflows-list.component';
import CashflowDialogComponent from './components/cashflow-dialog/cashflow-dialog.component';
import { ToastModule } from 'primeng/toast';
import { TableModule } from 'primeng/table';
import { TooltipModule } from 'primeng/tooltip';
import { ToolbarModule } from 'primeng/toolbar';
import { DialogModule } from 'primeng/dialog';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { ProgressBarModule } from 'primeng/progressbar';
import { CalendarModule as calendarModule } from 'primeng/calendar';
import { FroalaEditorModule, FroalaViewModule } from 'angular-froala-wysiwyg';
import { DropdownModule } from 'primeng/dropdown';
import { FileUploadModule } from 'ng2-file-upload';
import {
  FeatureToggleDirectiveModule,
  FroalaDirectiveModule,
  GlobalSearchModule,
  InputValidationDirectiveModule,
  NumberFormatDirectiveModule,
  NumberFormatPipeModule,
  SearchDirectiveModule,
  TextLimitPipeModule,
  UploadFileModule,
  QuestTableModule,
} from 'utils-lib';
import { CheckboxModule } from 'primeng/checkbox';
import { ImportFileDirectiveModule } from '../utils/directives/import-file.directive';
import { TranslateModule } from '@ngx-translate/core';
import { OverlayPanelModule } from 'primeng/overlaypanel';
import { CashflowDocumentsComponent } from './components/cashflow-documents/cashflow-documents.component';
import { FieldsetModule } from 'primeng/fieldset';
import { InputTextModule } from 'primeng/inputtext';
import { TimelineModule } from 'primeng/timeline';
import { CardModule } from 'primeng/card';
import { CrmContactModule } from '../crm-contact/crm-contact.module';
import { SavedSearchModule } from '../utils/modules/saved-search/saved-search.module';
import { SpeedDialModule } from 'primeng/speeddial';
import { SidebarModule } from 'primeng/sidebar';
import { RippleModule } from 'primeng/ripple';
import { UtilsModule } from '../utils/utils.module';
import { PositionFieldsComponent } from './components/position-fields/position-fields.component';
import { SelectButtonModule } from 'primeng/selectbutton';
import { RadioButtonModule } from 'primeng/radiobutton';
import { ProgressSpinnerModule } from 'primeng/progressspinner';
import { AccordionModule } from 'primeng/accordion';
import { CustomFormModule } from 'form-builder-lib';
import { ToDatePipe } from './Pipes/to-date.pipe';

@NgModule({
  imports: [
    CommonModule,
    FormsModule,
    ToastModule,
    TableModule,
    NumberFormatPipeModule,
    TooltipModule,
    ToolbarModule,
    FieldsetModule,
    DialogModule,
    AutoCompleteModule,
    ProgressBarModule,
    TextLimitPipeModule,
    calendarModule,
    FroalaEditorModule,
    FroalaViewModule,
    DropdownModule,
    FileUploadModule,
    NumberFormatDirectiveModule,
    FroalaDirectiveModule,
    SearchDirectiveModule,
    UploadFileModule,
    CheckboxModule,
    ImportFileDirectiveModule,
    InputTextModule,
    QuestTableModule,
    ReactiveFormsModule,
    FeatureToggleDirectiveModule,
    InputValidationDirectiveModule,
    TranslateModule,
    OverlayPanelModule,
    TimelineModule,
    CardModule,
    CrmContactModule,
    SavedSearchModule,
    SpeedDialModule,
    SidebarModule,
    RippleModule,
    GlobalSearchModule,
    UtilsModule,
    SelectButtonModule,
    RadioButtonModule,
    CommonModule,
    ProgressSpinnerModule,
    AccordionModule,
    NgIf,
    CustomFormModule,
  ],
  declarations: [
    CashflowsListComponent,
    CashflowDialogComponent,
    CashflowDocumentsComponent,
    PositionFieldsComponent,
    ToDatePipe,
  ],
  // entryComponents: [CashflowsListComponent, CashflowDialogComponent, CashflowDocumentsComponent],
})
export class InvestmentCashflowsModule {}
