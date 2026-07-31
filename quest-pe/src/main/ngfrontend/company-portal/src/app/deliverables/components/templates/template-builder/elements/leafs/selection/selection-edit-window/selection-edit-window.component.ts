import { Component, EventEmitter, OnInit, Output } from '@angular/core';
import { FormElementEditWindow, FormElementSchema } from '../../../../../../../models/form-schema';

@Component({
  selector: 'app-selection-edit-window',
  templateUrl: './selection-edit-window.component.html',
  styleUrls: ['./selection-edit-window.component.css'],
})
export class SelectionEditWindowComponent implements OnInit, FormElementEditWindow {
  @Output() closeEvent: EventEmitter<void> = new EventEmitter();
  @Output() dataChangeEvent: EventEmitter<FormElementSchema> = new EventEmitter();
  data: { schema: FormElementSchema };

  constructor() {}

  ngOnInit() {}
  cancel() {
    this.closeEvent.emit();
  }
  save() {
    this.dataChangeEvent.emit(this.data.schema);
    this.closeEvent.emit();
  }
}
