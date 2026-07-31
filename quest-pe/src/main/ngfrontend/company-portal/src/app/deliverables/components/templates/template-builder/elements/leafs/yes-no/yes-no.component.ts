import { Component, OnInit, Type, HostBinding } from '@angular/core';
import {
  FormElement,
  FormElementEditWindow,
  FormElementSchema,
  YesNoSchema,
} from '../../../../../../models/form-schema';
import { YesNoEditWindowComponent } from './yes-no-edit-window/yes-no-edit-window.component';

@Component({
  selector: 'app-yes-no',
  templateUrl: './yes-no.component.html',
  styleUrls: ['./yes-no.component.css'],
})
export class YesNoComponent implements OnInit, FormElement {
  @HostBinding('class.p-col-6') isHalf: boolean;
  @HostBinding('class.full-width') isFull: boolean;
  editWindowComponentType: Type<FormElementEditWindow> = YesNoEditWindowComponent;
  schema: FormElementSchema = new YesNoSchema(0);
  value = 'no_answer';
  constructor() {
    this.value = this.schema.defaultValue;
  }

  ngOnInit() {}
}
