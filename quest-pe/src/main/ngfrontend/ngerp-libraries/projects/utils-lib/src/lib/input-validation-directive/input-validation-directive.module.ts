import { NgModule } from '@angular/core';
import { InputValidationDirective } from './directives/input-validation.directive';

@NgModule({
  declarations: [InputValidationDirective],
  exports: [InputValidationDirective],
})
export class InputValidationDirectiveModule {}
