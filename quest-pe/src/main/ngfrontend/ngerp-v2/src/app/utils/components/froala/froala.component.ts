import { Component, ComponentFactoryResolver, EventEmitter, NgModule, OnInit, Output } from '@angular/core';
import { ControlValueAccessor, NG_VALUE_ACCESSOR } from '@angular/forms';
import { InputExpressionValidationService, TextEditorModule } from 'utils-lib';

@Component({
  selector: 'froala',
  templateUrl: './froala.component.html',
  providers: [
    {
      provide: NG_VALUE_ACCESSOR,
      useExisting: FroalaComponent,
      multi: true,
    },
  ],
})
export class FroalaComponent implements OnInit, ControlValueAccessor {
  @Output() invalidPlainText: EventEmitter<any> = new EventEmitter();

  content: Text = new Text('');

  onChange: (elements) => void;

  onTouched: () => void;

  disabled: boolean;

  invalidText: boolean;

  constructor(private inputValidationService: InputExpressionValidationService) {}

  ngOnInit(): void {}

  registerOnChange(fn: any): void {
    this.onChange = fn;
  }

  registerOnTouched(fn: any): void {
    this.onTouched = fn;
  }

  setDisabledState(isDisabled: boolean): void {
    this.disabled = isDisabled;
  }

  writeValue(content: Text): void {
    this.content = content;
  }

}

@NgModule({
  declarations: [FroalaComponent],
  imports: [TextEditorModule],
  exports: [FroalaComponent],
})
export class FroalaModule {}
