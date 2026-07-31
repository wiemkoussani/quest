import { CUSTOM_ELEMENTS_SCHEMA, NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ButtonModule } from 'primeng/button';
import { FileUploadModule } from 'primeng/fileupload';
import { FormsModule } from '@angular/forms';
import { InputTextModule } from 'primeng/inputtext';
import { TableModule } from 'primeng/table';
import { TranslateModule } from '@ngx-translate/core';
import { SidebarModule } from 'primeng/sidebar';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { SafeHtmlDirective } from '../chat/components/directives/safe-html.directive';
import { DynamicHtmlDirective } from '../chat/components/directives/dynamic-html.directive';

import {
  CategoriesTreeDirectiveModule,
  GlobalSearchModule,
  MultipleValuesGridColumnDirectiveModule,
  QuestTableModule,
} from 'utils-lib';
import { CheckboxModule } from 'primeng/checkbox';
import { FieldsetModule } from 'primeng/fieldset';
import { SavedSearchModule } from '../utils/modules/saved-search/saved-search.module';
import { DropdownModule } from 'primeng/dropdown';
import { ToolbarModule } from 'primeng/toolbar';
import { TreeModule } from 'primeng/tree';
import { TreeSelectModule } from 'primeng/treeselect';
import { FroalaViewModule } from 'angular-froala-wysiwyg';

import { UploadSectionComponent } from './components/upload-section/upload-section.component';
import { ChatSectionComponent } from './components/chat-section/chat-section.component';
import { PdfViewerModule } from 'ng2-pdf-viewer';
import { DialogModule } from 'primeng/dialog';
import { ToastModule } from 'primeng/toast';
import { ConfirmPopupModule } from 'primeng/confirmpopup';
import { ConfirmDialogModule } from 'primeng/confirmdialog';
import { ChartSectionComponent } from './components/chart-section/chart-section.component';
import { HighchartsChartModule } from 'highcharts-angular';
import { MultiSelectModule } from 'primeng/multiselect';
import { SelectButtonModule } from 'primeng/selectbutton';
import { CascadeSelectModule } from 'primeng/cascadeselect';
import { ToggleButtonModule } from 'primeng/togglebutton';
import { TreeTableModule } from 'primeng/treetable';
import { AudioTranscriptComponent } from './components/audio-transcript/audio-transcript.component';
import {PanelModule} from "primeng/panel";
import { AssistantSectionComponent } from './components/assistant-section/assistant-section.component';
import { ReportingSectionComponent } from './components/reporting-section/reporting-section.component';
import { ReportingLayoutComponent } from './components/reporting-section/reporting-layout.component';
import { ReportingStepperComponent } from './components/reporting-section/reporting-stepper.component';
import { PhaseSubjectComponent } from './components/reporting-section/phase-subject.component';
import { PhaseOutlineComponent } from './components/reporting-section/phase-outline.component';
import { PhaseTemplateComponent } from './components/reporting-section/phase-template.component';
import { PhaseGenerateComponent } from './components/reporting-section/phase-generate.component';
import { ReportingHomeComponent } from './components/reporting-section/reporting-home.component';
import { ReportingStateService } from './components/reporting-section/reporting-state.service';
import { DragDropModule } from '@angular/cdk/drag-drop';
import { MarkdownModule } from 'ngx-markdown';

@NgModule({
  declarations: [
    UploadSectionComponent,
    ChatSectionComponent,
    ChartSectionComponent,
    AudioTranscriptComponent,
    AssistantSectionComponent,
    SafeHtmlDirective,
    DynamicHtmlDirective,
    ReportingSectionComponent,
    ReportingLayoutComponent,
    ReportingStepperComponent,
    PhaseSubjectComponent,
    PhaseOutlineComponent,
    PhaseTemplateComponent,
    PhaseGenerateComponent,
    ReportingHomeComponent,
  ],
  exports: [UploadSectionComponent],
  providers: [ReportingStateService],
  imports: [
    CommonModule,
    ButtonModule,
    FileUploadModule,
    FormsModule,
    InputTextModule,
    TableModule,
    TranslateModule,
    SidebarModule,
    AutoCompleteModule,
    CategoriesTreeDirectiveModule,
    CheckboxModule,
    FieldsetModule,
    GlobalSearchModule,
    SavedSearchModule,
    DropdownModule,
    ToolbarModule,
    TreeModule,
    QuestTableModule,
    MultipleValuesGridColumnDirectiveModule,
    TreeSelectModule,
    FroalaViewModule,
    PdfViewerModule,
    DialogModule,
    ToastModule,
    ConfirmPopupModule,
    ConfirmDialogModule,
    HighchartsChartModule,
    MultiSelectModule,
    SelectButtonModule,
    CascadeSelectModule,
    ToggleButtonModule,
    TreeTableModule,
    PanelModule,
    DragDropModule,
    MarkdownModule.forChild(),
  ],
  schemas: [CUSTOM_ELEMENTS_SCHEMA],
})
export class IaChatModule {}
