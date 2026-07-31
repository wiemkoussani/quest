import { Directive, forwardRef } from '@angular/core';
import { NG_VALIDATORS, Validator, FormControl } from '@angular/forms';
import { InputExpressionValidationService } from 'utils-lib';
import { isNil } from 'lodash';

@Directive({
  selector: '[CsvInjection]',
  providers: [
    {
      provide: NG_VALIDATORS,
      useExisting: forwardRef(() => CsvInjectionDirective),
      multi: true,
    },
  ],
})
export class CsvInjectionDirective implements Validator {
  public validate(control: FormControl) {
    if (
      this.expressionValidationService.validateInputByExportRegex(control.value) &&
      !isNil(control.value)
    ) {
      // control.setErrors({csvInjection:true},{emitEvent:true});
      return {
        csvInjection: true,
      };
    }
    return null;
  }

  constructor(private expressionValidationService: InputExpressionValidationService) {}
}
