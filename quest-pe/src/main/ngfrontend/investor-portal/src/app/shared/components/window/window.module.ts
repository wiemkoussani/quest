import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { DragDropModule } from 'primeng/dragdrop';
import { FormsModule } from '@angular/forms';
import { InputTextModule } from 'primeng/inputtext';
import { ListboxModule } from 'primeng/listbox';
import { ButtonModule } from 'primeng/button';
import { DialogModule } from 'primeng/dialog';
import { DynamicWindowComponent } from './component/dynamic-window/dynamic-window.component';
import { DynamicModalComponent } from './component/dynamic-modal/dynamic-modal.component';

@NgModule({
  imports: [CommonModule, FormsModule, InputTextModule, ListboxModule, ButtonModule, DialogModule, DragDropModule],
  declarations: [DynamicWindowComponent, DynamicModalComponent],
  // entryComponents: [DynamicWindowComponent, DynamicModalComponent],
})
export class WindowModule {}
