import { Component, EventEmitter, OnInit, Output } from '@angular/core';
import { FormElementEditWindow, FormElementSchema } from '../../../../../../../models/form-schema';

@Component({
  selector: 'app-yes-no-edit-window',
  templateUrl: './yes-no-edit-window.component.html',
  styleUrls: ['./yes-no-edit-window.component.css'],
})
export class YesNoEditWindowComponent implements OnInit, FormElementEditWindow {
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
