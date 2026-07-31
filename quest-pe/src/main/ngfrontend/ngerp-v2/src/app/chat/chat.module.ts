import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { OutboxMsgComponent } from './components/outbox-msg/outbox-msg.component';
import { MessageDialogComponent } from './components/message-dialog/message-dialog.component';
import { CardModule } from 'primeng/card';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { DialogModule } from 'primeng/dialog';
import {
  FroalaDirectiveModule,
  UploadFileModule,
  SectorsTreeDirectiveModule,
  SearchDirectiveModule,
  MultipleValuesGridColumnDirectiveModule,
  QuestTableModule,
} from 'utils-lib';
import { ToastModule } from 'primeng/toast';
import { TableModule } from 'primeng/table';
import { LimitToPipeModule } from 'window-lib';
import { FroalaViewModule } from 'angular-froala-wysiwyg';
import { TreeModule } from 'primeng/tree';
import { ScenarioPeriodModule } from '../deliverables/components/scenario-period/scenario-period.component';
import { ProcessItemsModule } from '../utils/components/process-items/ordered-items.component';
import { PeriodIdentifierInputModule } from '../deliverables/components/period-identifier-input/period-identifier-input.component';
import { MetricExcelLikeModule } from '../deliverables/components/metric-excel-like/metric-excel-like.component';
import { ChatRoomComponent } from './components/chat-room/chat-room.component';
import { InboxMsgComponent } from './components/inbox-msg/inbox-msg.component';
import { InputTextModule } from 'primeng/inputtext';
import { ConfirmDialogModule } from 'primeng/confirmdialog';
import { OverlayPanelModule } from 'primeng/overlaypanel';
import { TabViewModule } from 'primeng/tabview';
import { TooltipModule } from 'primeng/tooltip';
import { AccordionModule } from 'primeng/accordion';
import { CheckboxModule } from 'primeng/checkbox';
import { FieldsetModule } from 'primeng/fieldset';
import { InputSwitchModule } from 'primeng/inputswitch';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { CalendarModule } from 'primeng/calendar';
import { TranslateModule } from '@ngx-translate/core';

@NgModule({
  imports: [
    CommonModule,
    CardModule,
    InputTextModule,
    ConfirmDialogModule,
    FormsModule,
    DialogModule,
    TranslateModule,
    OverlayPanelModule,
    FroalaDirectiveModule,
    TabViewModule,
    TooltipModule,
    ToastModule,
    TableModule,
    AccordionModule,
    CheckboxModule,
    FieldsetModule,
    LimitToPipeModule,
    FroalaViewModule,
    InputSwitchModule,
    TreeModule,
    SectorsTreeDirectiveModule,
    AutoCompleteModule,
    CalendarModule,
    SearchDirectiveModule,
    ReactiveFormsModule,
    ScenarioPeriodModule,
    ProcessItemsModule,
    PeriodIdentifierInputModule,
    MetricExcelLikeModule,
    QuestTableModule,
    UploadFileModule,
    MultipleValuesGridColumnDirectiveModule,
  ],
  declarations: [OutboxMsgComponent, MessageDialogComponent, ChatRoomComponent, InboxMsgComponent],
  exports: [MessageDialogComponent, OutboxMsgComponent, ChatRoomComponent, InboxMsgComponent],
})
export class ChatModule {}
