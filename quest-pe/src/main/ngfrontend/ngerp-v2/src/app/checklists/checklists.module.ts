import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { ChecklistsWindowComponent } from './components/checklists-window/checklists-window.component';
import { ButtonModule } from 'primeng/button';
import { TableModule } from 'primeng/table';
import { FieldsetModule } from 'primeng/fieldset';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { AccordionModule } from 'primeng/accordion';
import { FroalaDirectiveModule, UploadFileModule } from 'utils-lib';
import { PanelModule } from 'primeng/panel';
import { OverlayPanelModule } from 'primeng/overlaypanel';
import { DialogModule } from 'primeng/dialog';
import { CalendarModule } from 'primeng/calendar';
import { ToastModule } from 'primeng/toast';
import { TooltipModule } from 'primeng/tooltip';
import { UiMultiInputModule } from '../utils/components/ui-multi-input/ui-multi-input.component';

@NgModule({
  imports: [
    CommonModule,
    FormsModule,
    ReactiveFormsModule,
    TableModule,
    ButtonModule,
    FieldsetModule,
    AutoCompleteModule,
    AccordionModule,
    FroalaDirectiveModule,
    UploadFileModule,
    PanelModule,
    OverlayPanelModule,
    DialogModule,
    CalendarModule,
    ToastModule,
    TooltipModule,
    UiMultiInputModule,
  ],
  declarations: [ChecklistsWindowComponent],
})
export class ChecklistsModule {}
