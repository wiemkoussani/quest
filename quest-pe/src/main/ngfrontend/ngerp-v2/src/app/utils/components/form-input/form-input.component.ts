import {
  Component,
  OnInit,
  forwardRef,
  NgModule,
  ChangeDetectorRef,
  ViewChild,
  ElementRef,
  Renderer2,
  SimpleChanges,
  OnChanges,
  Input,
} from '@angular/core';
import {
  NG_VALUE_ACCESSOR,
  NG_VALIDATORS,
  ControlValueAccessor,
  Validator,
  FormControl,
  ReactiveFormsModule,
} from '@angular/forms';
import { isNil } from 'lodash';
import { noop, Subscription } from 'rxjs';

@Component({
  selector: 'quest-form-input',
  templateUrl: './form-input.component.html',
  styleUrls: ['./form-input.component.css'],
  providers: [
    {
      provide: NG_VALUE_ACCESSOR,
      useExisting: forwardRef(() => FormInputComponent),
      multi: true,
    },
  ],
})
export class FormInputComponent implements ControlValueAccessor {
  @Input() fieldName: string;

  onChange: any = () => {};
  onTouch: any = () => {};
  value = '';

  constructor() {}

  writeValue(value: any) {
    this.value = value;
  }

  registerOnChange(fn: any) {
    this.onChange = fn;
  }

  registerOnTouched(fn: any) {
    this.onTouch = fn;
  }
}
// @NgModule({// @NgModule({
//   declarations: [FormInputComponent],
//   exports: [FormInputComponent]
// })

// export class QuestFormInputModule {
// }
//   declarations: [FormInputComponent],
//   exports: [FormInputComponent]
// })

// export class QuestFormInputModule {
// }
