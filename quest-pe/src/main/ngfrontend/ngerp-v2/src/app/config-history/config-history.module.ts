import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ButtonModule } from 'primeng/button';
import { TableModule } from 'primeng/table';

import { WorkflowPreviewComponent } from './components/workflow-preview/workflow-preview.component';
import { NgxGraphModule } from '@swimlane/ngx-graph';
import { WorkflowSnapshotGraphComponent } from './components/workflow-preview/workflow-snapshot-graph/workflow-snapshot-graph.component';
import { FroalaViewModule } from 'angular-froala-wysiwyg';
import { PipelineModule } from '../pipeline/pipeline.module';
import { TooltipModule } from 'primeng/tooltip';
import { TabViewModule } from 'primeng/tabview';
import { FieldsetModule } from 'primeng/fieldset';
import { CheckboxModule } from 'primeng/checkbox';
import { OverlayPanelModule } from 'primeng/overlaypanel';
import { ToolbarModule } from 'primeng/toolbar';
import { RadioButtonModule } from 'primeng/radiobutton';
import { DialogModule } from 'primeng/dialog';
import { InputTextModule } from 'primeng/inputtext';
import { TranslateModule } from '@ngx-translate/core';
import { QuestTableModule } from 'utils-lib';
import { HttpClientModule } from '@angular/common/http';
import { ConfigHistoryService } from './services/config-history.service';
import { SpeedDialModule } from 'primeng/speeddial';

@NgModule({
  imports: [
    CommonModule,
    HttpClientModule,
    FormsModule,
    ButtonModule,
    TableModule,
    TooltipModule,
    TabViewModule,
    NgxGraphModule,
    FieldsetModule,
    CheckboxModule,
    FroalaViewModule,
    PipelineModule,
    OverlayPanelModule,
    ToolbarModule,
    RadioButtonModule,
    DialogModule,
    InputTextModule,
    TranslateModule,
    QuestTableModule,
    SpeedDialModule,
  ],
  providers: [ConfigHistoryService],
  declarations: [WorkflowPreviewComponent, WorkflowSnapshotGraphComponent],
})
export class ConfigHistoryModule {}
