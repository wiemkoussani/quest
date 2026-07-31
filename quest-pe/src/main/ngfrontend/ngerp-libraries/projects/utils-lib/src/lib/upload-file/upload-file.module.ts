import { CUSTOM_ELEMENTS_SCHEMA, ModuleWithProviders, NgModule } from '@angular/core';
import { UploadFileComponent } from './components/upload-file/upload-file.component';
import { UpdateFileComponent } from './components/update-file/update-file.component';
import { DocumentUploadDirective } from './directives/document-upload.directive';
import { CommonModule } from '@angular/common';
import { SelectButtonModule } from 'primeng/selectbutton';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { CheckboxModule } from 'primeng/checkbox';
import { TableModule } from 'primeng/table';
import { ChipsModule } from 'primeng/chips';
import { FieldsetModule } from 'primeng/fieldset';
import { ButtonModule } from 'primeng/button';
import { PanelModule } from 'primeng/panel';
import { ToolbarModule } from 'primeng/toolbar';
import { TooltipModule } from 'primeng/tooltip';
import { DialogModule } from 'primeng/dialog';
import { FileUploadModule } from 'ng2-file-upload';
import { FroalaViewModule } from 'angular-froala-wysiwyg';
import { ToastModule } from 'primeng/toast';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { DropdownModule } from 'primeng/dropdown';
import { MatMenuModule } from '@angular/material/menu';
import { InputNumberModule } from 'primeng/inputnumber';
import { CalendarModule } from 'primeng/calendar';
import { TranslateModule } from '@ngx-translate/core';
import { SpeedDialModule } from 'primeng/speeddial';
import { SidebarModule } from 'primeng/sidebar';
import { GlobalSearchModule } from '../search-auto-complete/global-search.module';
import { DocumentExpiryDateComponent } from './components/document-expiry-date/document-expiry-date.component';
import { DocumentManagementService } from './services/document-management.service';
import { CategoriesTreeDirectiveModule } from '../category-tree-directive/categories-tree-directive.module';
import { FroalaDirectiveModule } from '../froala-directive/directives/froala.directive';
import { AddDocumentComponent } from './components/add-document/add-document.component';
import { TranslatePipeModule } from '../pipes/translate.pipe';
import { TextLimitPipeModule } from '../pipes/text-limit.pipe';
import { MultipleValuesGridColumnDirectiveModule } from '../multiple-values-grid-column/multiple-values-grid-column.module';
import { defineElement } from '@lordicon/element';
import lottie from 'lottie-web';
import { RippleModule } from 'primeng/ripple';
import { QuestTableModule } from '../../lib/quest-table/quest-table.module';
import { ProgressBarModule } from 'primeng/progressbar';
import { ProgressSpinnerModule } from 'primeng/progressspinner';
import { NgxSpinnerModule } from 'ngx-spinner';
import { GoogleDriveImportComponent } from './components/google-drive-import/google-drive-import.component';

@NgModule({
  providers: [{ provide: 'DocumentManagementService', useExisting: DocumentManagementService }],
  imports: [
    CommonModule,
    SelectButtonModule,
    FormsModule,
    CheckboxModule,
    TableModule,
    ChipsModule,
    FieldsetModule,
    ButtonModule,
    PanelModule,
    ToolbarModule,
    TooltipModule,
    DialogModule,
    FileUploadModule,
    FroalaViewModule,
    ToastModule,
    AutoCompleteModule,
    DropdownModule,
    MatMenuModule,
    InputNumberModule,
    CalendarModule,
    ReactiveFormsModule,
    TranslateModule,
    SpeedDialModule,
    SidebarModule,
    GlobalSearchModule,
    CategoriesTreeDirectiveModule,
    FroalaDirectiveModule,
    TranslatePipeModule,
    TextLimitPipeModule,
    MultipleValuesGridColumnDirectiveModule,
    RippleModule,
    QuestTableModule,
    ButtonModule,
    ProgressBarModule,
    ProgressSpinnerModule,
    NgxSpinnerModule,
    SpeedDialModule,
  ],

  declarations: [
    UploadFileComponent,
    UpdateFileComponent,
    DocumentUploadDirective,
    AddDocumentComponent,
    DocumentExpiryDateComponent,
    GoogleDriveImportComponent,
  ],
  exports: [
    UploadFileComponent,
    UpdateFileComponent,
    DocumentUploadDirective,
    AddDocumentComponent,
    DocumentExpiryDateComponent,
  ],
  schemas: [CUSTOM_ELEMENTS_SCHEMA],
})
export class UploadFileModule {
  public static forRoot(
    ProcessInstanceService,
    UploadService,
    TasksService,
    DocumentsService,
    TranslateService,
    GlobalMessageService,
    TableColumnEditorBackendService,
  ): ModuleWithProviders<any> {
    return {
      ngModule: UploadFileModule,
      providers: [
        { provide: 'TranslateService', useClass: TranslateService },
        { provide: 'TableColumnEditorBackendService', useClass: TableColumnEditorBackendService },
        { provide: 'ProcessInstanceService', useClass: ProcessInstanceService },
        { provide: 'UploadService', useExisting: UploadService },
        { provide: 'DocumentsService', useClass: DocumentsService },
        { provide: 'TasksService', useExisting: TasksService },
        { provide: 'GlobalMessageService', useExisting: GlobalMessageService },
      ],
    };
  }
  constructor() {
    defineElement(lottie.loadAnimation);
  }
}
