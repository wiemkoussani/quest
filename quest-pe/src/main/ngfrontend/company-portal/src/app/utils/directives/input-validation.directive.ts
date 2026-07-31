import { Directive, ElementRef, HostListener, NgModule, Output, EventEmitter } from '@angular/core';
import { InputExpressionValidationService } from 'src/app/utils/services/input-expression-validation.service';

@Directive({
  selector: '[input-validation]',
})
export class InputValidationDirective {
  @Output() invalidInput: EventEmitter<boolean> = new EventEmitter();

  exportRegex: RegExp = new RegExp('^[=|+|\\-|@]');

  constructor(private element: ElementRef, private inputValidationService: InputExpressionValidationService) {}

  @HostListener('input', ['$event'])
  testInputValidation(event: any) {
    this.invalidInput.emit(
      this.inputValidationService.validateInputByExportRegex(this.element.nativeElement.value.trim().toLowerCase()),
    );
  }
}

@NgModule({
  declarations: [InputValidationDirective],
  exports: [InputValidationDirective],
})
export class InputValidationDirectiveModule {}
