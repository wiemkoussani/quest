import { Component, Input, NgModule, ViewChild } from '@angular/core';
import { ControlValueAccessor, NG_VALUE_ACCESSOR } from '@angular/forms';
import { CountriesTreeDirective, CountriesTreeDirectiveModule } from 'utils-lib';
import { isNil } from 'lodash';

@Component({
  selector: 'country-tree',
  templateUrl: './country-tree.component.html',
  providers: [
    {
      provide: NG_VALUE_ACCESSOR,
      useExisting: CountryTreeComponent,
      multi: true,
    },
  ],
})
export class CountryTreeComponent implements ControlValueAccessor {
  @ViewChild(CountriesTreeDirective, { static: true }) countriesTreeDirective: CountriesTreeDirective;
  @Input() onlyLowestLevel: boolean = false;
  @Input() withPercentage: boolean = false;
  @Input() editMode: boolean = false;
  @Input() countries: any;

  selectedCountries = [];

  onChange: (elements) => {};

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

  writeValue(selectedCountries: any[]): void {
    this.selectedCountries = selectedCountries;
  }

  resetTree() {
    this.countriesTreeDirective.resetTree();
    this.selectedCountries = [];
  }
  setCountriesFromSavedSearch(locations) {
    this.countriesTreeDirective.selectNodeOfSavedSearch(locations.map((elem) => elem.id));
  }

  onSelect(event: any) {
    this.onChange(event);
  }
}

@NgModule({
  declarations: [CountryTreeComponent],
  imports: [CountriesTreeDirectiveModule],
  exports: [CountryTreeComponent, CountriesTreeDirective],
})
export class CountryTreeModule {}
