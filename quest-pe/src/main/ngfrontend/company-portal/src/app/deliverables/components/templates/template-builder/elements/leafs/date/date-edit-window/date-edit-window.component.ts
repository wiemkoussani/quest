import { Component, EventEmitter, OnInit, Output } from '@angular/core';
import { FormElementSchema } from '../../../../../../../models/form-schema';

@Component({
  selector: 'app-date-edit-window',
  templateUrl: './date-edit-window.component.html',
  styleUrls: ['./date-edit-window.component.css'],
})
export class DateEditWindowComponent implements OnInit {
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
