import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { DocumentWindowComponent } from './components/document-window/document-window.component';
import { SelectButtonModule } from 'primeng/selectbutton';
import { CheckboxModule } from 'primeng/checkbox';
import { TableModule } from 'primeng/table';
import { ChipsModule } from 'primeng/chips';
import { FieldsetModule } from 'primeng/fieldset';
import { ButtonModule } from 'primeng/button';
import { CategoriesTreeDirectiveModule } from '../shared/directives/categories-tree.directive';

@NgModule({
  imports: [
    CommonModule,
    FormsModule,
    SelectButtonModule,
    CheckboxModule,
    TableModule,
    ChipsModule,
    FieldsetModule,
    ButtonModule,
    CategoriesTreeDirectiveModule,
  ],
  declarations: [DocumentWindowComponent],
  // entryComponents: [DocumentWindowComponent],
})
export class DocumentsModule {}
