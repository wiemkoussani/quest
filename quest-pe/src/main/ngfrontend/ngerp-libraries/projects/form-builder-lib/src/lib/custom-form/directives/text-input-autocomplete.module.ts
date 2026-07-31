import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { TextInputAutocompleteDirective } from './text-input-autocomplete.directive';
import { CustomMenuComponentComponent } from '../components/form-builder/field-settings-templates/custom-menu-component/custom-menu-component.component';
import {TranslatePipe} from "@ngx-translate/core";

@NgModule({
  declarations: [TextInputAutocompleteDirective, CustomMenuComponentComponent],
  imports: [CommonModule, TranslatePipe],
  exports: [TextInputAutocompleteDirective, CustomMenuComponentComponent],
})
export class TextInputAutocompleteModule {}
