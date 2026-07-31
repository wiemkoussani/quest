import { Injectable } from '@angular/core';
import { Subject } from 'rxjs';
import { InputTextComponent } from '../components/builder/components/input-text/input-text.component';
import { ChecklistItemComponent } from '../components/builder/components/checklist-item/checklist-item.component';
import { FroalaTextareaComponent } from '../components/builder/components/froala-textarea/froala-textarea.component';
import { DropdownComponent } from '../components/builder/components/dropdown/dropdown.component';
import { DateComponent } from '../components/builder/components/date/date.component';
import { MultiTextInputComponent } from '../components/builder/components/multi-text-input/multi-text-input.component';
import { COMPONENTS_PANEL } from '../custom-checklist-builder.config';

@Injectable({
  providedIn: 'root',
})
export class ItemService {
  panelItems = COMPONENTS_PANEL;
  private selectedItem = new Subject<any>();
  $selectedItem = this.selectedItem.asObservable();
  constructor() {}
  getItems() {
    return this.panelItems;
  }
  fetchClass(item) {
    let res = this.panelItems.filter((c) => c.type === item.type).pop();
    return res != undefined ? res.class : null;
  }
  selectItem(item) {
    this.selectedItem.next(item);
  }
}
