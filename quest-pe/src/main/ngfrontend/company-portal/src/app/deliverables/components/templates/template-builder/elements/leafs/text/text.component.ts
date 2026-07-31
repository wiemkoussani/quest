import { Component, OnInit, Type, ViewContainerRef, HostBinding } from '@angular/core';
import {
  FormElement,
  FormElementEditWindow,
  FormElementSchema,
  TextSchema,
} from '../../../../../../models/form-schema';
import { TextEditWindowComponent } from './text-edit-window/text-edit-window.component';

@Component({
  selector: 'app-text',
  templateUrl: './text.component.html',
  styleUrls: ['./text.component.css'],
})
export class TextComponent implements OnInit, FormElement {
  @HostBinding('class.p-col-6') isHalf: boolean;
  @HostBinding('class.full-width') isFull: boolean;
  editWindowComponentType: Type<FormElementEditWindow> = TextEditWindowComponent;
  schema: FormElementSchema = new TextSchema(0);
  value: any = '';
  constructor() {}
  ngOnInit() {}
}
