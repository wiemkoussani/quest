import { Component, OnInit, Type, HostBinding, ViewChild } from '@angular/core';
import {
  FormElement,
  FormElementEditWindow,
  FormElementSchema,
  YesNoSchema,
} from '../../../../../../models/form-schema';
import { YesNoEditWindowComponent } from './yes-no-edit-window/yes-no-edit-window.component';
import { isNil } from 'lodash';
import { OverlayPanel } from 'primeng/overlaypanel';

@Component({
  selector: 'app-yes-no',
  templateUrl: './yes-no.component.html',
  styleUrls: ['./yes-no.component.css'],
})
export class YesNoComponent implements OnInit, FormElement {
  @HostBinding('class.p-col-6') isHalf: boolean;
  @HostBinding('class.full-width') isFull: boolean;
  @ViewChild('op', { static: true }) op: OverlayPanel;
  editWindowComponentType: Type<FormElementEditWindow> = YesNoEditWindowComponent;
  schema: FormElementSchema = new YesNoSchema(0);
  value = 'no_answer';
  definitions: any[];
  definition: any;
  isValid: boolean = true;
  data: any;
  constructor() {
    this.value = this.schema.defaultValue;
  }

  ngOnInit() {}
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
