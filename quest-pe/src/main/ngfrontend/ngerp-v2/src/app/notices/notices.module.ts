import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { DialogModule } from 'primeng/dialog';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { CalendarModule as calendarModule } from 'primeng/calendar';
import { ToastModule } from 'primeng/toast';
import {
  SearchDirectiveModule,
  NumberFormatDirectiveModule,
  NumberFormatPipeModule,
  FroalaDirectiveModule,
  QuestTableModule,
} from 'utils-lib';
import { TableModule } from 'primeng/table';
import { FieldsetModule } from 'primeng/fieldset';
import { NoticesListComponent } from './components/notices-list/notices-list.component';
import { NoticesDialogComponent } from './components/notices-dialog/notices-dialog.component';
import { NoticeDetailsComponent } from './components/notice-details/notice-details.component';
import { AddDrawdownComponent } from './components/add-drawdown/add-drawdown.component';
import { AddDrawdownSubTypeComponent } from './components/add-drawdown-sub-type/add-drawdown-sub-type.component';
import { GlobalNoticeDrawdownComponent } from './components/global-notice-drawdown/global-notice-drawdown.component';
import { ToggleButtonModule } from 'primeng/togglebutton';
import { OverlayPanelModule } from 'primeng/overlaypanel';
import { NoticePdfDataComponent } from './components/notice-pdf-data/notice-pdf-data.component';
import { NoticePdfComponent } from './components/notice-pdf/notice-pdf.component';
import { DataInputComponent } from './components/data-input/data-input.component';
import { FroalaEditorModule, FroalaViewModule } from 'angular-froala-wysiwyg';
import { InputDataDirective } from './input-data.directive';
import { NoticeDistributionPdfComponent } from './components/notice-distribution-pdf/notice-distribution-pdf.component';
import { AccordionModule } from 'primeng/accordion';
import { PhoneComponent, PhoneModule } from '../utils/components/phone/phone.component';
import { ContactService } from '../crm-contact/services/contact.service';
import { NoticeReportConfigComponent } from './components/notice-report-config/notice-report-config.component';
import { MailComponent, MailModule } from '../utils/components/mail/mail.component';
import { NoticeImportTemplateConfigurationComponent } from './components/notice-import-template-configuration/notice-import-template-configuration.component';
import { ImportFileDirectiveModule } from '../utils/directives/import-file.directive';
import { TreeTableModule } from 'primeng/treetable';
import { TooltipModule } from 'primeng/tooltip';
import { ToolbarModule } from 'primeng/toolbar';
import { CheckboxModule } from 'primeng/checkbox';
import { InputSwitchModule } from 'primeng/inputswitch';
import { TranslateModule } from '@ngx-translate/core';
import { RippleModule } from 'primeng/ripple';
import { SidebarModule } from 'primeng/sidebar';

@NgModule({
  imports: [
    CommonModule,
    FormsModule,
    ReactiveFormsModule,
    DialogModule,
    AutoCompleteModule,
    calendarModule,
    ToastModule,
    SearchDirectiveModule,
    TableModule,
    QuestTableModule,
    FieldsetModule,
    TreeTableModule,
    TooltipModule,
    NumberFormatDirectiveModule,
    NumberFormatPipeModule,
    ToolbarModule,
    CheckboxModule,
    InputSwitchModule,
    ToggleButtonModule,
    OverlayPanelModule,
    FroalaDirectiveModule,
    FroalaEditorModule.forRoot(),
    FroalaViewModule.forRoot(),
    AccordionModule,
    FroalaDirectiveModule,
    PhoneModule,
    MailModule,
    ImportFileDirectiveModule,
    TranslateModule,
    RippleModule,
    SidebarModule,
  ],
  providers: [ContactService],
  declarations: [
    NoticesListComponent,
    NoticesDialogComponent,
    NoticeDetailsComponent,
    AddDrawdownComponent,
    AddDrawdownSubTypeComponent,
    GlobalNoticeDrawdownComponent,
    NoticePdfDataComponent,
    NoticePdfComponent,
    DataInputComponent,
    InputDataDirective,
    NoticeDistributionPdfComponent,
    NoticeReportConfigComponent,
    NoticeImportTemplateConfigurationComponent,
  ],
  // entryComponents: [
  //   NoticesListComponent,
  //   NoticesDialogComponent,
  //   NoticeDetailsComponent,
  //   AddDrawdownComponent,
  //   AddDrawdownSubTypeComponent,
  //   GlobalNoticeDrawdownComponent,
  //   NoticePdfDataComponent,
  //   NoticePdfComponent,
  //   DataInputComponent,
  //   NoticeDistributionPdfComponent,
  //   NoticeReportConfigComponent,
  //   NoticeImportTemplateConfigurationComponent,
  // ],
})
export class NoticesModule {}
