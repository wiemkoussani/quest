import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { BuilderComponent } from './components/builder/builder.component';
import { DialogModule } from 'primeng/dialog';
import { ButtonModule } from 'primeng/button';
import { PanelComponent } from './components/builder/panel/panel.component';

import { EditRendererComponent } from './components/builder/edit-renderer/edit-renderer.component';
import { EditWrapperComponent } from './components/builder/edit-wrapper/edit-wrapper.component';
import { FormsModule } from '@angular/forms';
import { AccordionComponent } from './components/builder/components/accordion/accordion.component';
import { InputTextComponent } from './components/builder/components/input-text/input-text.component';
import { ContainerService } from './services/container.service';
import { ItemService } from './services/item.service';
import { ChecklistItemComponent } from './components/builder/components/checklist-item/checklist-item.component';
import { RendererComponent } from './components/renderer/renderer.component';
import { FroalaTextareaComponent } from './components/builder/components/froala-textarea/froala-textarea.component';
import { FroalaDirectiveModule, UploadFileModule, NumberFormatDirectiveModule, QuestTableModule } from 'utils-lib';
import { DropdownComponent } from './components/builder/components/dropdown/dropdown.component';
import { DateComponent } from './components/builder/components/date/date.component';
import { MultiTextInputComponent } from './components/builder/components/multi-text-input/multi-text-input.component';
import { PipelineModule } from '../pipeline/pipeline.module';
import { ChecklistsComponent } from './components/builder/checklists/checklists.component';
import { ToastModule } from 'primeng/toast';
import { TableModule } from 'primeng/table';
import { FroalaEditorModule, FroalaViewModule } from 'angular-froala-wysiwyg';
import { ChecklistComponent } from './components/renderer/checklist/checklist.component';
import { ChecklistsModule } from '../checklists/checklists.module';
import { UiMultiInputModule } from '../utils/components/ui-multi-input/ui-multi-input.component';
import { UploadFileInputComponent } from './components/builder/components/upload-file-input/upload-file-input.component';
import { DragDropModule } from 'primeng/dragdrop';
import { FieldsetModule } from 'primeng/fieldset';
import { InputTextModule } from 'primeng/inputtext';
import { AccordionModule } from 'primeng/accordion';
import { OverlayPanelModule } from 'primeng/overlaypanel';
import { InputTextareaModule } from 'primeng/inputtextarea';
import { SelectButtonModule } from 'primeng/selectbutton';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { CalendarModule } from 'primeng/calendar';
import { MenubarModule } from 'primeng/menubar';
import { TooltipModule } from 'primeng/tooltip';
import { TranslateModule } from '@ngx-translate/core';
import { DealFieldsOverviewComponent } from './components/builder/deal-fields-overview/deal-fields-overview.component';
import { RippleModule } from 'primeng/ripple';

@NgModule({
  imports: [
    CommonModule,
    DialogModule,
    ButtonModule,
    DragDropModule,
    FieldsetModule,
    InputTextModule,
    FormsModule,
    AccordionModule,
    OverlayPanelModule,
    InputTextareaModule,
    SelectButtonModule,
    FroalaDirectiveModule,
    AutoCompleteModule,
    CalendarModule,
    PipelineModule,
    MenubarModule,
    ToastModule,
    TableModule,
    FroalaViewModule.forRoot(),
    ChecklistsModule,
    UploadFileModule,
    UiMultiInputModule,
    TooltipModule,
    TranslateModule,
    NumberFormatDirectiveModule,
    RippleModule,
    QuestTableModule,
  ],
  declarations: [
    BuilderComponent,
    PanelComponent,
    EditRendererComponent,
    EditWrapperComponent,
    AccordionComponent,
    InputTextComponent,
    ChecklistItemComponent,
    RendererComponent,
    FroalaTextareaComponent,
    DropdownComponent,
    DateComponent,
    MultiTextInputComponent,
    ChecklistsComponent,
    ChecklistComponent,
    UploadFileInputComponent,
    DealFieldsOverviewComponent,
  ],
  // entryComponents: [
  //   InputTextComponent,
  //   AccordionComponent,
  //   EditWrapperComponent,
  //   ChecklistItemComponent,
  //   FroalaTextareaComponent,
  //   DropdownComponent,
  //   DateComponent,
  //   MultiTextInputComponent,
  //   BuilderComponent,
  //   ChecklistComponent,
  //   RendererComponent,
  //   ChecklistsComponent,
  //   UploadFileInputComponent,
  // ],
  exports: [InputTextComponent],
  providers: [ContainerService, ItemService],
})
export class CustomChecklistBuilderModule {}
