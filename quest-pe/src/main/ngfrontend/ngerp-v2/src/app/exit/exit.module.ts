import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ExitOutlookComponent } from './components/exit-outlook/exit-outlook.component';
import { ExitTermsComponent } from './components/exit-terms/exit-terms.component';
import { ExitService } from './services/exit.service';
import {
  FeatureToggleDirectiveModule,
  FroalaDirectiveModule,
  InputValidationDirectiveModule,
  MultipleValuesGridColumnDirectiveModule,
  NumberFormatDirectiveModule,
  SearchDirectiveModule,
  UploadFileModule,
  QuestTableModule,
} from 'utils-lib';
import { FroalaEditorModule, FroalaViewModule } from 'angular-froala-wysiwyg';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { InputSwitchModule } from 'primeng/inputswitch';
import { CalendarModule } from 'primeng/calendar';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { CheckboxModule } from 'primeng/checkbox';
import { ToastModule } from 'primeng/toast';
import { FieldsetModule } from 'primeng/fieldset';
import { TranslateModule } from '@ngx-translate/core';
import { AccordionModule } from 'primeng/accordion';
import { AddExpectedExitOutlookComponent } from './components/add-expected-exit-outlook/add-expected-exit-outlook.component';
import { TableModule } from 'primeng/table';
import { CustomFormModule } from 'form-builder-lib';
import { PipelineModule } from '../pipeline/pipeline.module';
import { RippleModule } from 'primeng/ripple';

@NgModule({
  imports: [
    CommonModule,
    FormsModule,
    ReactiveFormsModule,
    FroalaDirectiveModule,
    SearchDirectiveModule,
    NumberFormatDirectiveModule,
    FormsModule,
    ReactiveFormsModule,
    InputSwitchModule,
    CalendarModule,
    AutoCompleteModule,
    CheckboxModule,
    ToastModule,
    FieldsetModule,
    UploadFileModule,
    InputValidationDirectiveModule,
    FeatureToggleDirectiveModule,
    TranslateModule,
    AccordionModule,
    TableModule,
    FroalaEditorModule.forRoot(),
    FroalaViewModule.forRoot(),
    FroalaDirectiveModule,
    CustomFormModule,
    PipelineModule,
    RippleModule,
    QuestTableModule,
    MultipleValuesGridColumnDirectiveModule,
  ],

  declarations: [ExitOutlookComponent, ExitTermsComponent, AddExpectedExitOutlookComponent],
  providers: [ExitService],
  exports: [ExitOutlookComponent, ExitTermsComponent],
})
export class ExitModule {}
