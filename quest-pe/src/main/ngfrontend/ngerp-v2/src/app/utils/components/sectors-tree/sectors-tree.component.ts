import { Component, Input, NgModule, ViewChild } from '@angular/core';
import { ControlValueAccessor, NG_VALUE_ACCESSOR } from '@angular/forms';
import { SectorsTreeDirective, SectorsTreeDirectiveModule } from 'utils-lib';

@Component({
  selector: 'sector-tree',
  templateUrl: './sectors-tree.component.html',
  providers: [
    {
      provide: NG_VALUE_ACCESSOR,
      useExisting: SectorsTreeComponent,
      multi: true,
    },
  ],
})
export class SectorsTreeComponent implements ControlValueAccessor {
  @ViewChild(SectorsTreeDirective, { static: true }) sectorsTreeDirective: SectorsTreeDirective;
  @Input() onlyLowestLevel: boolean = false;
  @Input() sectors: any;
  @Input() withPercentage: boolean = false;
  @Input() editMode: boolean = false;

  selectedSectors = [];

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

  writeValue(selectedElements: any[]): void {
    this.selectedSectors = selectedElements ? selectedElements : [];
  }

  resetTree() {
    this.sectorsTreeDirective.resetTree();
    this.selectedSectors = [];
  }

  selectSearch(sectors: any[]): void {
    this.sectorsTreeDirective.selectNodeOfSavedSearch(sectors.map((elem) => elem.id));
  }
  setSectorsFromSavedSearch(locations) {
    this.sectorsTreeDirective.selectNodeOfSavedSearch(locations.map((elem) => elem.id));
  }
}

@NgModule({
  declarations: [SectorsTreeComponent],
  imports: [SectorsTreeDirectiveModule],
  exports: [SectorsTreeComponent],
})
export class SectorTreeModule {}
