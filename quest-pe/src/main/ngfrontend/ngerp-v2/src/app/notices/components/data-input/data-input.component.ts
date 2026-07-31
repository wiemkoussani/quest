import { Component, OnInit, HostListener, Output, EventEmitter, Input } from '@angular/core';
import { Window } from 'window-lib';
import { InputDataTypeEnum } from '../../notices-config';

@Component({
  selector: 'app-data-input',
  templateUrl: './data-input.component.html',
  styleUrls: ['./data-input.component.css'],
})
export class DataInputComponent extends Window implements OnInit {
  inputText: String;
  displayMode: boolean;
  dataType: InputDataTypeEnum;
  inputNumber: number;
  placeholder: string;
  isPercentage: boolean;

  constructor() {
    super();
  }

  ngOnInit() {}

  onBlur() {
    this.displayMode = true;
  }

  onDelete(event) {
    if (event.which == 8) {
      event.preventDefault();
    }
  }

  onValueChange(event) {
    this.dataChangeEvent.emit(event);
  }
}
