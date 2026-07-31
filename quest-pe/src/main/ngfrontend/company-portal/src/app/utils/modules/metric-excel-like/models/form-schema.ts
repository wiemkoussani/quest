import { ComponentRef, EventEmitter, Type, ViewContainerRef } from '@angular/core';
import { isUndefined } from 'lodash';

export interface FormContainerService {
  hasScroll?: boolean;
  getMap(): Map<string, Type<FormElement>>;
}
export class FormSchema implements FormElementSchema {
  type: 'root';
  components: FormElementSchema[];
  constructor() {
    this.components = [];
  }
}
export interface FormElement {
  isHalf?: boolean;
  isFull?: boolean;
  editWindowComponentType: Type<FormElementEditWindow>;
  schema: FormElementSchema;
  value?: any;
  viewContainerRef?: ViewContainerRef;
  stringToComponentTypeMap?: Map<string, Type<FormElement>>;
  onInput?: EventEmitter<void>;
  elementService?: FormContainerService;
  parameters?: any;
  templateSchema?: FormElementSchema;
  override?: any;
  isValid?: boolean;
}
export interface FormElementWrapper {
  componentRef: ComponentRef<FormElement>;
}
export interface FormElementSchema {
  type: string;
  label?: string;
  name?: string;
  disabled?: boolean;
  components?: FormElementSchema[];
  properties?: { suggestions?: string[]; hasFormula?: boolean; formula?: Formula; hasUnit?: boolean; unit?: Unit };
  defaultValue?: string;
  data?: any;
  key?: string;
  visible?: any;
  entryVisible?: any;
  override?: boolean;
  required?: string;
}
export interface FormElementEditWindow {
  data: { schema: FormElementSchema };
  closeEvent: EventEmitter<void>;
  dataChangeEvent: EventEmitter<FormElementSchema>;
}
export class FieldsetSchema implements FormElementSchema {
  type: string;
  label: string;
  components: FormElementSchema[];
  constructor();
  constructor(label);
  constructor(label?: string) {
    this.type = 'FIELDSET';
    isUndefined(label) ? (this.label = 'New indicator group') : (this.label = label);
    this.components = [];
  }
}
export class TextSchema implements FormElementSchema {
  type: string;
  key: string;
  label: string;
  visible: string;
  entryVisible: string;
  required: string;
  constructor(index) {
    this.type = 'TEXT';
    const timestamp = new Date().getTime();
    const uniqueTimestamp = timestamp + index;
    this.key = `${this.type}${uniqueTimestamp.toString()}`;
    this.label = 'New Text Input';
    this.visible = 'true';
    this.entryVisible = 'true';
    this.required = 'false';
  }
}
export class YesNoSchema implements FormElementSchema {
  type: string;
  key: string;
  label: string;
  defaultValue: string;
  visible: string;
  entryVisible: string;
  required: string;
  constructor(index: number) {
    this.type = 'YES_NO';
    const timestamp = new Date().getTime();
    const uniqueTimestamp = timestamp + index;
    this.key = `${this.type}${uniqueTimestamp.toString()}`;
    this.label = 'New Yes/No Input';
    this.defaultValue = 'yes';
    this.visible = 'true';
    this.entryVisible = 'true';
    this.required = 'false';
  }
}
export class SelectionSchema implements FormElementSchema {
  type: string;
  key: string;
  label: string;
  visible: string;
  entryVisible: string;
  properties: {
    suggestions: string[];
  };
  required: string;
  constructor(index: number) {
    this.type = 'SELECTION';
    const timestamp = new Date().getTime();
    const uniqueTimestamp = timestamp + index;
    this.key = `${this.type}${uniqueTimestamp.toString()}`;
    this.label = 'New Selection Input';
    this.properties = { suggestions: [] };
    this.visible = 'true';
    this.entryVisible = 'true';
    this.required = 'false';
  }
}
export class DateSchema implements FormElementSchema {
  type: string;
  key: string;
  label: string;
  visible: string;
  entryVisible: string;
  required: string;
  constructor(index: number) {
    this.type = 'DATE';
    const timestamp = new Date().getTime();
    const uniqueTimestamp = timestamp + index;
    this.key = `${this.type}${uniqueTimestamp.toString()}`;
    this.label = 'New Date Input';
    this.visible = 'true';
    this.entryVisible = 'true';
    this.required = 'false';
  }
}

export class FormulaMember {
  key: string;
  label: string;
}

export class Formula {
  formulaExpression: string;
  formulaMembers: FormulaMember[];
  isMutable: boolean = false;
}

class Unit {
  isMutable: boolean = false;
  nature: 'currency' | 'unit';
  value: any;
}

export class DecimalSchema implements FormElementSchema {
  label: string;
  key: string;
  type: string;
  disabled: boolean;
  visible: string;
  entryVisible: string;
  properties: {
    hasFormula: boolean;
    formula?: Formula;
    hasUnit: boolean;
    unit?: Unit;
  };
  required: string;
  constructor(index: number);
  constructor(index: number, label: string);
  constructor(index: number, label: string, hasFormula: boolean);
  constructor(index: number, label?: string, hasFormula?: boolean) {
    this.type = 'DECIMAL';
    const timestamp = new Date().getTime();
    const uniqueTimestamp = timestamp + index;
    this.key = `${this.type}${uniqueTimestamp.toString()}`;
    this.label = isUndefined(label) ? 'New Decimal Input' : label;
    this.properties = { hasFormula: false, hasUnit: false };
    this.disabled = !isUndefined(hasFormula) && hasFormula;
    if (this.disabled) {
      this.properties.hasFormula = true;
      this.properties.formula = { formulaExpression: '', formulaMembers: [], isMutable: false };
    }
    this.visible = 'true';
    this.entryVisible = 'true';
    this.required = 'false';
  }
}
