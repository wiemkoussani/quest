import { NgModule } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { ActionsStepsListComponent } from './components/actions-steps-list/actions-steps-list.component';
import { ActionsStepsDialogComponent } from './components/actions-steps-dialog/actions-steps-dialog.component';
import { ButtonModule } from 'primeng/button';
import { TableModule } from 'primeng/table';
import { DialogModule } from 'primeng/dialog';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { FroalaEditorModule, FroalaViewModule } from 'angular-froala-wysiwyg';
import { CalendarModule } from 'primeng/calendar';
import { SliderModule } from 'primeng/slider';
import { ToastModule } from 'primeng/toast';
import { FroalaDirectiveModule, SearchDirectiveModule, MultipleValuesGridColumnDirectiveModule } from 'utils-lib';
import { TranslateModule } from '@ngx-translate/core';

@NgModule({
  imports: [
    CommonModule,
    FormsModule,
    ButtonModule,
    TableModule,
    DialogModule,
    AutoCompleteModule,
    FroalaEditorModule.forRoot(),
    FroalaViewModule.forRoot(),
    CalendarModule,
    SliderModule,
    ToastModule,
    FroalaDirectiveModule,
    SearchDirectiveModule,
    MultipleValuesGridColumnDirectiveModule,
    TranslateModule,
  ],
  declarations: [ActionsStepsListComponent, ActionsStepsDialogComponent],
  // entryComponents: [ActionsStepsListComponent, ActionsStepsDialogComponent],
})
export class ActionsStepsModule {}
