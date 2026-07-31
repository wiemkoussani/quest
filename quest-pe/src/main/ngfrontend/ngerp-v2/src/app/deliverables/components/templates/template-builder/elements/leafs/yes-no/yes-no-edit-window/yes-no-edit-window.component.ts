import { Component, EventEmitter, OnInit, Output } from '@angular/core';
import { FormElementEditWindow, FormElementSchema } from '../../../../../../../models/form-schema';
import { isNil } from 'lodash';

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
