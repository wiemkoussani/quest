import { Component, OnChanges, OnInit, SimpleChanges, Type, HostBinding, ViewChild } from '@angular/core';
import {
  FormElement,
  FormElementEditWindow,
  FormElementSchema,
  SelectionSchema,
} from '../../../../../../models/form-schema';
import { SelectionEditWindowComponent } from './selection-edit-window/selection-edit-window.component';
import { SelectItem } from 'primeng/api';
import { isUndefined, isNil } from 'lodash';
import { OverlayPanel } from 'primeng/overlaypanel';

@Component({
  selector: 'app-selection',
  templateUrl: './selection.component.html',
  styleUrls: ['./selection.component.css'],
})
export class SelectionComponent implements OnInit, FormElement {
  @HostBinding('class.p-col-6') isHalf: boolean;
  @HostBinding('class.full-width') isFull: boolean;
  @ViewChild('op', { static: true }) op: OverlayPanel;
  editWindowComponentType: Type<FormElementEditWindow> = SelectionEditWindowComponent;
  schema: FormElementSchema = new SelectionSchema(0);
  filteredSuggestions: SelectItem[];
  value: string = null;
  definitions: any[];
  definition: any;
  isValid: boolean = true;
  data: any;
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
  toggle(event) {
    this.setDefinition();
    this.op.toggle(event);
  }
  setDefinition() {
    this.definitions =
      isNil(this.schema.data.definitions) ||
      (!isNil(this.schema.data.definitions) && this.schema.data.definitions.length == 0)
        ? null
        : this.schema.data.definitions;
    this.definition = this.definitions.find((def) => def.definition != null && def.definition != '');
    if (this.definitions.filter((def) => def.definition != '').length > 1) {
      this.definition.multipleLang = true;
    }
  }
  hasDefinition(): boolean {
    if (!isNil(this.schema.data))
      return !isNil(this.schema.data.definitions) ? this.schema.data.definitions.length > 0 : false;
    return false;
  }
  onMouseWheel() {
    if (this.op.overlayVisible) {
      this.op.hide();
    }
  }
  changeDefinitionLang(lang: 'EN' | 'FR') {
    const _def = this.definitions.find((def) => def.language == lang);
    if (_def != null && _def.definition != null && _def.definition != '') {
      this.definition = this.definitions.find((def) => def.language == lang);
    }
    if (this.definitions.filter((def) => def.definition != '').length > 1) {
      this.definition.multipleLang = true;
    }
  }
  checkValidity() {
    if (this.schema.required == 'true' && this.value == null) {
      this.isValid = false;
    } else {
      this.isValid = true;
    }
  }
}
