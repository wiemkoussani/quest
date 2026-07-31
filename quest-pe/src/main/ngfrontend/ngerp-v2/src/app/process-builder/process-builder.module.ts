import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ProcessDefinitionDetailsComponent } from './components/process-definition-details/process-definition-details.component';
import { ProcessItemsModule } from '../utils/components/process-items/ordered-items.component';
import { DialogModule } from 'primeng/dialog';
import { FieldsetModule } from 'primeng/fieldset';
import { DropdownModule } from 'primeng/dropdown';
import { FormsModule } from '@angular/forms';
import { InputSwitchModule } from 'primeng/inputswitch';
import { ButtonModule } from 'primeng/button';
import { RadioButtonModule } from 'primeng/radiobutton';
import { TableModule } from 'primeng/table';
import { SliderModule } from 'primeng/slider';
import { ProcessDefinitionListComponent } from './components/process-definition-list/process-definition-list.component';
import { ProcessStepDetailsComponent } from './components/process-step-details/process-step-details.component';
import { ToastModule } from 'primeng/toast';
import { ProcessArtifactsListComponent } from './components/process-artifacts-list/process-artifacts-list.component';
import { ProcessArtifactsDetailsComponent } from './components/process-artifacts-details/process-artifacts-details.component';
import {
  FroalaDirectiveModule,
  FeatureToggleDirectiveModule,
  SearchDirectiveModule,
  QuestTableModule,
} from 'utils-lib';
import { FroalaViewModule } from 'angular-froala-wysiwyg';
import { ObsoleteStepDefinitionComponent } from './components/obsolete-step-definition/obsolete-step-definition.component';
import { LimitToPipeModule } from 'window-lib';
import { TranslateModule } from '@ngx-translate/core';
import { InputTextModule } from 'primeng/inputtext';
import { OverlayPanelModule } from 'primeng/overlaypanel';
import { TreeModule } from 'primeng/tree';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { TooltipModule } from 'primeng/tooltip';
import { ProcessStepTransitionsComponent } from './components/process-step-transitions/process-step-transitions.component';
import { CheckboxModule } from 'primeng/checkbox';
import { EditMondatoryComponent } from '../workflow/components/mondatory-fields/edit-mondatory/edit-mondatory.component';
import { WorkflowModule } from '../workflow/workfow.module';
import { ProcessFieldsFormDetailsComponent } from './components/process-fields-form-details/process-fields-form-details.component';
@NgModule({
  imports: [
    CommonModule,
    ProcessItemsModule,
    DialogModule,
    FieldsetModule,
    DropdownModule,
    FormsModule,
    InputSwitchModule,
    ButtonModule,
    RadioButtonModule,
    TableModule,
    SliderModule,
    CheckboxModule,
    InputTextModule,
    QuestTableModule,
    ToastModule,
    OverlayPanelModule,
    FroalaDirectiveModule,
    FroalaViewModule,
    TreeModule,
    LimitToPipeModule,
    TooltipModule,
    TranslateModule,
    FeatureToggleDirectiveModule,
    AutoCompleteModule,
    SearchDirectiveModule,
    WorkflowModule,
  ],
  declarations: [
    ProcessDefinitionDetailsComponent,
    ProcessDefinitionListComponent,
    ProcessStepDetailsComponent,
    ProcessArtifactsListComponent,
    ProcessArtifactsDetailsComponent,
    ObsoleteStepDefinitionComponent,
    ProcessStepTransitionsComponent,
    ProcessStepTransitionsComponent,
    ProcessFieldsFormDetailsComponent,
  ],
  // entryComponents: [
  //   ProcessDefinitionDetailsComponent,
  //   ProcessDefinitionListComponent,
  //   ProcessArtifactsDetailsComponent,
  //   ObsoleteStepDefinitionComponent,
  //   EditMondatoryComponent,
  // ],
})
export class ProcessBuilderModule {}
