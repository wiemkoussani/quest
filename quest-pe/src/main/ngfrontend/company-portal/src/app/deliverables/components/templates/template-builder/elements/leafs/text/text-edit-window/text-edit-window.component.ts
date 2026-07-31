import { Component, EventEmitter, OnInit, Output } from '@angular/core';
import { FormElementEditWindow, FormElementSchema } from '../../../../../../../models/form-schema';

@Component({
  selector: 'app-text-edit-window',
  templateUrl: './text-edit-window.component.html',
  styleUrls: ['./text-edit-window.component.css'],
})
export class TextEditWindowComponent implements OnInit, FormElementEditWindow {
  data: { schema: FormElementSchema };
  @Output() closeEvent: EventEmitter<void> = new EventEmitter();
  @Output() dataChangeEvent: EventEmitter<FormElementSchema> = new EventEmitter();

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
