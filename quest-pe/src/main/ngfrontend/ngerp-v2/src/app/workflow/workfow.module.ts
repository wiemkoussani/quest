import { NgModule } from '@angular/core';
import { TransitionsComponent } from './components/transitions/transitions.component';
import { TableModule } from 'primeng/table';
import { AccordionModule } from 'primeng/accordion';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { DropdownModule } from 'primeng/dropdown';
import { ButtonModule } from 'primeng/button';
import { CheckboxModule } from 'primeng/checkbox';
import { ChipsModule } from 'primeng/chips';
import { DialogModule } from 'primeng/dialog';
import { FieldsetModule } from 'primeng/fieldset';
import { MenubarModule } from 'primeng/menubar';
import { MultiSelectModule } from 'primeng/multiselect';
import { RadioButtonModule } from 'primeng/radiobutton';
import { TabViewModule } from 'primeng/tabview';
import { TooltipModule } from 'primeng/tooltip';
import { TreeModule } from 'primeng/tree';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ChecklistSelectionComponent } from './components/transitions/checklist-selection/checklist-selection.component';
import { FroalaViewModule } from 'angular-froala-wysiwyg';
import { ValidatorsComponent } from './components/validators/validators.component';
import { MondatoryFieldsComponent } from './components/mondatory-fields/mondatory-fields.component';
import { EditValidatorsComponent } from './components/validators/edit-validators/edit-validators.component';
import { EditMondatoryComponent } from './components/mondatory-fields/edit-mondatory/edit-mondatory.component';
import { TeamsComponent } from './components/teams/teams.component';
import { TeamMemberAccordionComponent } from './components/teams/team-member-accordion/team-member-accordion.component';
import { CustomChecklistBuilderModule } from '../custom-checklist-builder/custom-checklist-builder.module';
import { ToastModule } from 'primeng/toast';
import { NgxGraphModule } from '@swimlane/ngx-graph';
import { StatusModule } from '../status/status.module';
import { CompanyStatusComponent } from './components/company-status/company-status.component';
import {
  FroalaDirectiveModule,
  InputValidationDirectiveModule,
  MultipleValuesGridColumnDirectiveModule,
  SearchDirectiveModule,
  QuestTableModule,
} from 'utils-lib';
import { CustomWorkflowListComponent } from './components/custom-workflow-list/custom-workflow-list.component';
import { WorkflowConfigurationComponent } from './components/workflow-configuration/workflow-configuration.component';
import { StatusTabsComponent } from './components/workflow-configuration/status-tabs/status-tabs.component';
import { TransitionsTabsComponent } from './components/workflow-configuration/transitions-tabs/transitions-tabs.component';
import { AddCustomWorkflowComponent } from './components/custom-workflow-list/add-custom-workflow/add-custom-workflow.component';
import { AddTeamGroupComponent } from './components/teams/add-team-group/add-team-group.component';
import { AlterTeamMemberComponent } from './components/teams/team-member-accordion/alter-team-member/alter-team-member.component';
import { DragDropModule } from '@angular/cdk/drag-drop';
import { ProcessComponent } from './components/process/process.component';
import { FollowOnWorkflowComponent } from './components/workflow-configuration/follow-on-workflow/follow-on-workflow.component';
import { WorkflowRulesListComponent } from './components/workflow-rules-list/workflow-rules-list.component';
import { WorkflowRulesDetailsComponent } from './components/workflow-rules-details/workflow-rules-details.component';
import { TranslateModule } from '@ngx-translate/core';
import { GlobalDeleteDirectiveModule } from '../utils/directives/global-delete.directive';
import { ConfigHistoryModule } from '../config-history/config-history.module';

@NgModule({
  declarations: [
    TransitionsComponent,
    ChecklistSelectionComponent,
    ValidatorsComponent,
    MondatoryFieldsComponent,
    EditValidatorsComponent,
    EditMondatoryComponent,
    TeamsComponent,
    TeamMemberAccordionComponent,
    CompanyStatusComponent,
    CustomWorkflowListComponent,
    WorkflowConfigurationComponent,
    StatusTabsComponent,
    TransitionsTabsComponent,
    AddCustomWorkflowComponent,
    AddTeamGroupComponent,
    AlterTeamMemberComponent,
    ProcessComponent,
    FollowOnWorkflowComponent,
    WorkflowRulesListComponent,
    WorkflowRulesDetailsComponent,
  ],
  imports: [
    FormsModule,
    TranslateModule,
    CommonModule,
    TableModule,
    CheckboxModule,
    ButtonModule,
    FroalaViewModule,
    RadioButtonModule,
    TreeModule,
    TooltipModule,
    ChipsModule,
    TabViewModule,
    FieldsetModule,
    DialogModule,
    AccordionModule,
    CustomChecklistBuilderModule,
    ToastModule,
    NgxGraphModule,
    StatusModule,
    AutoCompleteModule,
    DropdownModule,
    SearchDirectiveModule,
    MultiSelectModule,
    FroalaDirectiveModule,
    MenubarModule,
    ConfigHistoryModule,
    DragDropModule,
    MultipleValuesGridColumnDirectiveModule,
    InputValidationDirectiveModule,
    QuestTableModule,
    GlobalDeleteDirectiveModule,
  ],
  exports: [
    TransitionsComponent,
    ChecklistSelectionComponent,
    ValidatorsComponent,
    MondatoryFieldsComponent,
    EditValidatorsComponent,
    EditMondatoryComponent,
    TeamsComponent,
    TeamMemberAccordionComponent,
    CompanyStatusComponent,
    StatusTabsComponent,
    TransitionsTabsComponent,
    WorkflowConfigurationComponent,
    CustomWorkflowListComponent,
    AddCustomWorkflowComponent,
    AddTeamGroupComponent,
    AlterTeamMemberComponent,
    ProcessComponent,
    FollowOnWorkflowComponent,
    WorkflowRulesListComponent,
    WorkflowRulesDetailsComponent,
  ],
})
export class WorkflowModule {}
