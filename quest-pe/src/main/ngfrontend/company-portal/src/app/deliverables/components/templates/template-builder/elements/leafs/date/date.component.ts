import { Component, OnInit, Type, HostBinding } from '@angular/core';
import {
  DateSchema,
  FormElement,
  FormElementEditWindow,
  FormElementSchema,
} from '../../../../../../models/form-schema';
import { DateEditWindowComponent } from './date-edit-window/date-edit-window.component';
import { isUndefined } from 'lodash';

@Component({
  selector: 'app-date',
  templateUrl: './date.component.html',
  styleUrls: ['./date.component.css'],
})
export class DateComponent implements OnInit, FormElement {
  @HostBinding('class.p-col-6') isHalf: boolean;
  @HostBinding('class.full-width') isFull: boolean;
  editWindowComponentType: Type<FormElementEditWindow> = DateEditWindowComponent;
  schema: FormElementSchema = new DateSchema(0);
  value: any = null;
  constructor() {}
  ngOnInit() {
    if (isUndefined(this.value)) {
      this.value = null;
    }
  }
}
