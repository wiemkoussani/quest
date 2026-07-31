import { Component, EventEmitter, OnInit, Output, ViewChild } from '@angular/core';
import { FieldsetSchema, FormElementEditWindow, FormElementSchema } from '../../../../../../../models/form-schema';

@Component({
  selector: 'app-fieldset-edit-window',
  templateUrl: './fieldset-edit-window.component.html',
  styleUrls: ['./fieldset-edit-window.component.css'],
})
export class FieldsetEditWindowComponent implements OnInit, FormElementEditWindow {
  @ViewChild('editFieldsetForm', { static: true }) editFieldsetForm: any;
  @Output() dataChangeEvent: EventEmitter<FormElementSchema> = new EventEmitter();
  @Output() closeEvent: EventEmitter<void> = new EventEmitter();
  data: { schema: FieldsetSchema } = { schema: new FieldsetSchema() };
  isSaveBtnClicked: boolean = false;
  constructor() {}
  ngOnInit() {
    this.editFieldsetForm.control.markAsUntouched();
    this.editFieldsetForm.control.markAsPristine();
  }
  cancel() {
    this.closeEvent.emit();
  }
  save() {
    this.isSaveBtnClicked = true;
    if (this.editFieldsetForm.form.valid) {
      this.dataChangeEvent.emit(this.data.schema);
      this.closeEvent.emit();
    }
  }
}
