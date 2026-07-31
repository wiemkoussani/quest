import { Component, OnChanges, OnInit, SimpleChanges, Type, HostBinding } from '@angular/core';
import {
  FormElement,
  FormElementEditWindow,
  FormElementSchema,
  SelectionSchema,
} from '../../../../../../models/form-schema';
import { SelectionEditWindowComponent } from './selection-edit-window/selection-edit-window.component';
import { SelectItem } from 'primeng/api';
import { isUndefined } from 'lodash';

@Component({
  selector: 'app-selection',
  templateUrl: './selection.component.html',
  styleUrls: ['./selection.component.css'],
})
export class SelectionComponent implements OnInit, FormElement {
  @HostBinding('class.p-col-6') isHalf: boolean;
  @HostBinding('class.full-width') isFull: boolean;
  editWindowComponentType: Type<FormElementEditWindow> = SelectionEditWindowComponent;
  schema: FormElementSchema = new SelectionSchema(0);
  filteredSuggestions: SelectItem[];
  value: string = null;
  constructor() {}

  ngOnInit() {}
  search($event: any) {
    let aux: any[] = [];
    this.schema.properties.suggestions
      .filter((type) => type.toLowerCase().includes($event.query))
      .map((typ) => {
        aux.push(typ);
      });
    this.filteredSuggestions = [...aux];
  }
}
