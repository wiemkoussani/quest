import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { DocumentPreviewComponent } from './document-preview/document-preview.component';
import { TranslateModule } from '@ngx-translate/core';
import { TranslatePipeModule } from '../pipes/translate.pipe';
import { FormsModule } from '@angular/forms';
import { PdfViewerModule } from 'ng2-pdf-viewer';
import { EditorModule } from 'primeng/editor';
import { ButtonModule } from 'primeng/button';
import { PaginatorModule } from 'primeng/paginator';
import { TooltipModule } from 'primeng/tooltip';
import { ProgressSpinnerModule } from 'primeng/progressspinner';

@NgModule({
  declarations: [DocumentPreviewComponent],
  imports: [
    CommonModule,
    FormsModule,
    TranslateModule,
    TranslatePipeModule,
    PdfViewerModule,
    EditorModule,
    ButtonModule,
    EditorModule,
    PaginatorModule,
    PdfViewerModule,
    TooltipModule,
    ProgressSpinnerModule,
  ],
  exports: [DocumentPreviewComponent],
})
export class DocumentPreviewModule {}
