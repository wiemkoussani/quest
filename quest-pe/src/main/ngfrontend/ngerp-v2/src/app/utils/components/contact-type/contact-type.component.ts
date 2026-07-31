import { Component, Input, NgModule, ViewChild } from '@angular/core';
import { ControlValueAccessor, NG_VALUE_ACCESSOR } from '@angular/forms';
import { ContactTypeTreeDirective, ContactTypeTreeDirectiveModule } from '../../directives/contact-type-tree.directive';

@Component({
  selector: 'contact-type-tree',
  templateUrl: './contact-type.component.html',
  providers: [
    {
      provide: NG_VALUE_ACCESSOR,
      useExisting: ContactTypeComponent,
      multi: true,
    },
  ],
})
export class ContactTypeComponent implements ControlValueAccessor {
  @ViewChild(ContactTypeTreeDirective, { static: true }) contactTypeTreeDirective: ContactTypeTreeDirective;
  @Input() onlyLowestLevel: boolean = true;
  @Input() editMode: boolean = false;
  @Input() defaultType: string;
  selectedTypes = [];

  onChange: (elements) => void;

  onTouched: () => void;

  disabled: boolean;

  constructor() {}

  registerOnChange(fn: any): void {
    this.onChange = fn;
  }

  registerOnTouched(fn: any): void {
    this.onTouched = fn;
  }

  setDisabledState(isDisabled: boolean): void {
    this.disabled = isDisabled;
  }

  writeValue(selectedTypes: any[]): void {
    this.selectedTypes = selectedTypes;
  }

  resetTree() {
    this.contactTypeTreeDirective.resetTree();
    this.selectedTypes = [];
  }

  setCountriesFromSavedSearch(element) {
    this.contactTypeTreeDirective.selectElements(element.types.map((elem) => elem.id));
  }

  updateForm($event: any) {
    this.onChange($event);
  }
}

@NgModule({
  declarations: [ContactTypeComponent],
  imports: [ContactTypeTreeDirectiveModule],
  exports: [ContactTypeComponent, ContactTypeTreeDirective],
})
export class ContactTypeTreeModule {}
