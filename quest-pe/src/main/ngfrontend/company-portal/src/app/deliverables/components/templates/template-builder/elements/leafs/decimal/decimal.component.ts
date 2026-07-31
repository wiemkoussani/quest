import { Component, EventEmitter, OnInit, Output, Type, HostBinding } from '@angular/core';
import {
  DecimalSchema,
  FormElement,
  FormElementEditWindow,
  FormElementSchema,
} from '../../../../../../models/form-schema';
import { DecimalEditWindowComponent } from './decimal-edit-window/decimal-edit-window.component';
import { isUndefined } from 'lodash';
import { SelectItem } from 'primeng/api';

@Component({
  selector: 'app-decimal',
  templateUrl: './decimal.component.html',
  styleUrls: ['./decimal.component.css'],
})
export class DecimalComponent implements OnInit, FormElement {
  @HostBinding('class.p-col-6') isHalf: boolean;
  @HostBinding('class.full-width') isFull: boolean;
  editWindowComponentType: Type<FormElementEditWindow> = DecimalEditWindowComponent;
  schema: FormElementSchema = new DecimalSchema(0);
  value: { _value: number; _mutated: boolean; _unit?: any } = { _value: 0, _mutated: false };
  @Output() onInput: EventEmitter<void> = new EventEmitter();
  iconLockUnlock: string = this.value._mutated ? 'fas fa-lock-open' : 'fas fa-lock';
  parameters: any[] = [];
  filteredUnitListSuggestions: SelectItem[] = [];
  isAutoCompleteVisible: boolean = false;
  memoryMutatedValue: number;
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
}
