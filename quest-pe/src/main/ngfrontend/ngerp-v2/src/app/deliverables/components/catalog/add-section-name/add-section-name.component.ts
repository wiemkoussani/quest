import { Component, OnInit, Output, EventEmitter, Input } from '@angular/core';
import { isNil } from 'lodash';

@Component({
  selector: 'app-add-section-name',
  templateUrl: './add-section-name.component.html',
  styleUrls: ['./add-section-name.component.css'],
})
export class AddSectionNameComponent implements OnInit {
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();
  @Input() data: any;

  label: string;

  constructor() {}

  ngOnInit() {
    if (!isNil(this.data)) this.label = this.data.label;
  }

  cancel() {
    this.label = '';
    this.closeEvent.emit();
  }

  save() {
    if (this.label.length > 0) {
      this.dataChangeEvent.emit(this.label);
      this.closeEvent.emit();
    }
  }
}
