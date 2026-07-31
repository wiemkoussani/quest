import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivityFollowUpListComponent } from './components/follow-up-list/follow-up-list.component';
import { AddFollowUpComponent } from './components/add-follow-up/add-follow-up.component';
import { FormsModule } from '@angular/forms';
import { ToastModule } from 'primeng/toast';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { CalendarModule } from 'primeng/calendar';
import { FroalaEditorModule, FroalaViewModule } from 'angular-froala-wysiwyg';
import { InputTextModule } from 'primeng/inputtext';
import {
  FroalaDirectiveModule,
  GlobalSearchModule,
  QuestTableModule,
  SearchDirectiveModule,
  UploadFileModule,
} from 'utils-lib';
import { TranslateModule } from '@ngx-translate/core';
import { RippleModule } from 'primeng/ripple';
import { TabViewModule } from 'primeng/tabview';
import { TasksModule } from '../tasks/tasks.module';
import { CheckboxModule } from 'primeng/checkbox';
@NgModule({
  declarations: [ActivityFollowUpListComponent, AddFollowUpComponent],
  imports: [
    CommonModule,
    FormsModule,
    ToastModule,
    AutoCompleteModule,
    CalendarModule,
    FroalaDirectiveModule,
    InputTextModule,
    QuestTableModule,
    SearchDirectiveModule,
    TranslateModule,
    RippleModule,
    TabViewModule,
    TasksModule,
    CheckboxModule,
    UploadFileModule,
    GlobalSearchModule,
  ],
  exports: [ActivityFollowUpListComponent],
})
export class FollowUpModule {}
