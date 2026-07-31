import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { CUSTOM_ELEMENTS_SCHEMA, NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { TableModule } from 'primeng/table';
import { ButtonModule } from 'primeng/button';
import { PanelModule } from 'primeng/panel';
import { DocumentsListComponent } from './components/documents-list/documents-list.component';
import { FileUploadModule } from 'ng2-file-upload';
import { LimitToPipeModule } from 'window-lib';
import {
  CategoriesTreeDirectiveModule,
  FroalaDirectiveModule,
  GlobalSearchModule,
  MultipleValuesGridColumnDirectiveModule,
  UploadFileModule,
  QuestTableModule,
  DocumentPreviewModule,
} from 'utils-lib';
import { FroalaViewModule } from 'angular-froala-wysiwyg';
import { ToastModule } from 'primeng/toast';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { QuestDocumentsComponent } from './components/quest-documents/quest-documents.component';
import { FolderFileComponent } from './components/folder-file/folder-file.component';
import { DropdownModule } from 'primeng/dropdown';
import { MatMenuModule } from '@angular/material/menu';
import { GlobalDeleteDirectiveModule } from '../utils/directives/global-delete.directive';
import { SelectButtonModule } from 'primeng/selectbutton';
import { CheckboxModule } from 'primeng/checkbox';
import { ChipsModule } from 'primeng/chips';
import { FieldsetModule } from 'primeng/fieldset';
import { ToolbarModule } from 'primeng/toolbar';
import { TooltipModule } from 'primeng/tooltip';
import { DialogModule } from 'primeng/dialog';
import { InputNumberModule } from 'primeng/inputnumber';
import { CalendarModule } from 'primeng/calendar';
import { DocumentViewVersionsComponent } from './document-view-versions/document-view-versions.component';
import { TranslateModule } from '@ngx-translate/core';
import { CrmContactModule } from '../crm-contact/crm-contact.module';
import { SavedSearchModule } from '../utils/modules/saved-search/saved-search.module';
import { SpeedDialModule } from 'primeng/speeddial';
import { SidebarModule } from 'primeng/sidebar';
import { OverlayPanelModule } from 'primeng/overlaypanel';
import { defineElement } from '@lordicon/element';
import lottie from 'lottie-web';
import { RippleModule } from 'primeng/ripple';
import { PdfViewerModule } from 'ng2-pdf-viewer';
import { EditorModule } from 'primeng/editor';
import { TreeModule } from 'primeng/tree';
import { HomeDocumentsComponent } from './components/home-documents/home-documents.component';
import { ProgressBarModule } from 'primeng/progressbar';

@NgModule({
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
        LimitToPipeModule,
        FroalaDirectiveModule,
        UploadFileModule,
        CategoriesTreeDirectiveModule,
        FroalaViewModule,
        ToastModule,
        AutoCompleteModule,
        MultipleValuesGridColumnDirectiveModule,
        QuestTableModule,
        DropdownModule,
        MatMenuModule,
        GlobalDeleteDirectiveModule,
        InputNumberModule,
        CalendarModule,
        ReactiveFormsModule,
        TranslateModule,
        CrmContactModule,
        SavedSearchModule,
        GlobalSearchModule,
        SpeedDialModule,
        SidebarModule,
        OverlayPanelModule,
        RippleModule,
        DocumentPreviewModule,
        PdfViewerModule,
        EditorModule,
        TreeModule,
        SidebarModule,
        ProgressBarModule,
    ],
    declarations: [
        DocumentsListComponent,
        QuestDocumentsComponent,
        FolderFileComponent,
        DocumentViewVersionsComponent,
        HomeDocumentsComponent,
    ],
    schemas: [CUSTOM_ELEMENTS_SCHEMA],
    bootstrap: [QuestDocumentsComponent],
    exports: [
        FolderFileComponent
    ]
})
export class DocumentsModule {
  constructor() {
    defineElement(lottie.loadAnimation);
  }
}
