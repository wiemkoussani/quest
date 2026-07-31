import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { AddFundMeetingComponent } from './components/add-fund-meeting/add-fund-meeting.component';
import { ToastModule } from 'primeng/toast';
import { ButtonModule } from 'primeng/button';
import { TableModule } from 'primeng/table';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { CalendarModule } from 'primeng/calendar';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { FroalaEditorModule, FroalaViewModule } from 'angular-froala-wysiwyg';
import {
  SearchDirectiveModule,
  UploadFileModule,
  FroalaDirectiveModule,
  MultipleValuesGridColumnDirectiveModule,
  ContactOtherCompanyWindowDisplayDirectiveModule,
} from 'utils-lib';
import { FundMeetingService } from './services/fund-meeting.service';
import { ToolbarModule } from 'primeng/toolbar';
import { TooltipModule } from 'primeng/tooltip';
import { CheckboxModule } from 'primeng/checkbox';
import { TranslateModule } from '@ngx-translate/core';
import { RippleModule } from 'primeng/ripple';
@NgModule({
  imports: [
    CommonModule,
    ToastModule,
    ButtonModule,
    TableModule,
    FormsModule,
    CalendarModule,
    AutoCompleteModule,
    FroalaEditorModule.forRoot(),
    FroalaViewModule.forRoot(),
    SearchDirectiveModule,
    UploadFileModule,
    FroalaDirectiveModule,
    ReactiveFormsModule,
    ToolbarModule,
    MultipleValuesGridColumnDirectiveModule,
    TooltipModule,
    ContactOtherCompanyWindowDisplayDirectiveModule,
    CheckboxModule,
    TranslateModule,
    RippleModule,
  ],
  declarations: [AddFundMeetingComponent],
  providers: [FundMeetingService],
})
export class FundMeetingModule {}
