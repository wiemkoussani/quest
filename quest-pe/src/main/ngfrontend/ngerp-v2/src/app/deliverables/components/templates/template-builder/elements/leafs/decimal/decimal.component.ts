import { Component, EventEmitter, OnInit, Output, Type, HostBinding, Input, ViewChild } from '@angular/core';
import {
  DecimalSchema,
  FormElement,
  FormElementEditWindow,
  FormElementSchema,
} from '../../../../../../models/form-schema';
import { DecimalEditWindowComponent } from './decimal-edit-window/decimal-edit-window.component';
import { isUndefined, isNil } from 'lodash';
import { SelectItem } from 'primeng/api';
import { OverlayPanel } from 'primeng/overlaypanel';

@Component({
  selector: 'app-decimal',
  templateUrl: './decimal.component.html',
  styleUrls: ['./decimal.component.css'],
})
export class DecimalComponent implements OnInit, FormElement {
  @HostBinding('class.p-col-6') isHalf: boolean;
  @HostBinding('class.full-width') isFull: boolean;
  @ViewChild('op', { static: true }) op: OverlayPanel;
  editWindowComponentType: Type<FormElementEditWindow> = DecimalEditWindowComponent;
  schema: FormElementSchema = new DecimalSchema(0);
  value: { _value: number; _mutated: boolean; _unit?: any } = { _value: null, _mutated: false };
  @Output() onInput: EventEmitter<void> = new EventEmitter();
  iconLockUnlock: string = this.value._mutated ? 'fas fa-lock-open' : 'fas fa-lock';
  parameters: any[] = [];
  filteredUnitListSuggestions: SelectItem[] = [];
  isAutoCompleteVisible: boolean = false;
  memoryMutatedValue: number;
  definitions: any[];
  definition: any;
  isValid: boolean = true;
  data: any;
  isEmptyValue: boolean;

  constructor() {}
  ngOnInit() {
    if (isUndefined(this.value)) {
      this.value = { _value: 0, _mutated: false };
    }
    this.iconLockUnlock = this.value._mutated ? 'fas fa-lock-open' : 'fas fa-lock';
    this.memoryMutatedValue = this.value._value;
  }
  onDelete(event: KeyboardEvent) {
    if (event.which == 8) {
      event.preventDefault();
    }
  }
  syncFormula($event?) {
    this.checkValidity();
    this.onInput.emit();
  }
  onModeChange() {
    this.value._mutated = !this.value._mutated;
    this.value._mutated ? (this.value._value = this.memoryMutatedValue) : (this.memoryMutatedValue = this.value._value);
    this.iconLockUnlock = this.value._mutated ? 'fas fa-lock-open' : 'fas fa-lock';
    if (!this.value._mutated) {
      this.syncFormula();
    }
  }
  search($event: any) {
    let aux: any[] = [];
    this.parameters
      .filter((type) => type.value.toLowerCase().includes($event.query))
      .map((typ) => {
        aux.push(typ);
      });
    this.filteredUnitListSuggestions = [...aux];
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
    if (this.schema.required == 'true' && this.value._value == null) {
      this.isValid = false;
    } else {
      this.isValid = true;
    }
  }

  convertToString() {
    if (this.value != null && this.value._value != null && !isNaN(this.value._value)) {
      return this.value._value.toString(10);
    }
    return '';
  }
}
