import { Component, Input, NgModule, ViewChild } from '@angular/core';
import { ControlValueAccessor, NG_VALUE_ACCESSOR } from '@angular/forms';
import { CategoriesTreeDirectiveModule, CategoriesTreeDirective } from 'utils-lib';

@Component({
  selector: 'category-tree',
  templateUrl: './category-tree.component.html',
  providers: [
    {
      provide: NG_VALUE_ACCESSOR,
      useExisting: CategoryTreeComponent,
      multi: true,
    },
  ],
})
export class CategoryTreeComponent implements ControlValueAccessor {
  @ViewChild(CategoriesTreeDirective, { static: true }) categoriesTreeDirective: CategoriesTreeDirective;
  @Input() onlyLowestLevel: boolean = false;
  @Input() withPercentage: boolean = false;
  @Input() editMode: boolean = false;
  @Input() categories: any;
  @Input() contactCategories: any;
  selectedCategories = [];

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

  writeValue(selectedCategories: any[]): void {
    this.selectedCategories = selectedCategories;
  }

  resetTree() {
    this.categoriesTreeDirective.resetTree();
    this.selectedCategories = [];
  }
  setCategoriesFromSavedSearch(locations) {
    this.categoriesTreeDirective.selectNodeOfSavedSearch(locations.map((elem) => elem.id));
  }

  onSelect(event: any) {
    this.onChange(event);
  }
}

@NgModule({
  declarations: [CategoryTreeComponent],
  imports: [CategoriesTreeDirectiveModule],
  exports: [CategoryTreeComponent, CategoriesTreeDirective],
})
export class CategoryTreeModule {}
