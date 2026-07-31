import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ButtonModule } from 'primeng/button';
import { TableModule } from 'primeng/table';
import { DialogModule } from 'primeng/dialog';
import { ToastModule } from 'primeng/toast';
import { NumberFormatDirectiveModule, SearchDirectiveModule } from 'utils-lib';
import { ColorPickerModule } from 'primeng/colorpicker';
import { InputTextModule } from 'primeng/inputtext';
import { TabViewModule } from 'primeng/tabview';
import { DropdownModule } from 'primeng/dropdown';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { TranslateModule } from '@ngx-translate/core';
import { AddEditStatusComponent } from './components/add-edit-status/add-edit-status.component';
import { StatusComponent } from './components/status/status.component';
import { TooltipModule } from 'primeng/tooltip';
import { ReplaceStatusComponent } from './components/replace-status/replace-status.component';
import { DragDropModule } from 'primeng/dragdrop';

@NgModule({
  imports: [
    CommonModule,
    FormsModule,
    ButtonModule,
    CommonModule,
    FormsModule,
    ButtonModule,
    TableModule,
    DialogModule,
    ToastModule,
    NumberFormatDirectiveModule,
    InputTextModule,
    TabViewModule,
    DropdownModule,
    AutoCompleteModule,
    SearchDirectiveModule,
    ColorPickerModule,
    TranslateModule,
    TooltipModule,
    DragDropModule,
  ],
  declarations: [StatusComponent, AddEditStatusComponent, ReplaceStatusComponent],
  // entryComponents: [StatusComponent],
})
export class StatusModule {}
