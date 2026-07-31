import { Component, EventEmitter, OnInit, Output } from '@angular/core';
import { FormElementEditWindow, FormElementSchema } from '../../../../../../../models/form-schema';
import { isNil } from 'lodash';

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

  ngOnInit() {
    this.initInvestorOptions();
  }
  cancel() {
    this.closeEvent.emit();
  }
  save() {
    this.dataChangeEvent.emit(this.data.schema);
    this.closeEvent.emit();
  }
  private initInvestorOptions() {
    if (isNil(this.data.schema.investor)) {
      this.data.schema.investor = { visible: false, keyMetric: false };
      this.data.schema.investor.visible = this.data.schema.investor.visible.toString();
      this.data.schema.investor.keyMetric = this.data.schema.investor.keyMetric.toString();
    }
    if (isNil(this.data.schema.investor.visible)) {
      this.data.schema.investor.visible = false;
      this.data.schema.investor.visible = this.data.schema.investor.visible.toString();
    }
    if (isNil(this.data.schema.investor.keyMetric)) {
      this.data.schema.investor.keyMetric = false;
      this.data.schema.investor.keyMetric = this.data.schema.investor.keyMetric.toString();
    }
  }
}
