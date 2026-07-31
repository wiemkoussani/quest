import {
  Directive,
  ElementRef,
  EventEmitter,
  HostListener,
  Input,
  Output,
  NgModule,
  OnChanges,
  SimpleChanges,
} from '@angular/core';
import { isUndefined } from 'lodash';

@Directive({
  selector: '[number-format]',
})
export class NumberFormatDirective implements OnChanges {
  @Output() number: EventEmitter<number> = new EventEmitter();
  @Output() invalidNumber: EventEmitter<boolean> = new EventEmitter();
  @Output() emptyNumber: EventEmitter<boolean> = new EventEmitter();
  @Output() changedNumber: EventEmitter<boolean> = new EventEmitter();
  @Input() data: any;

  constructor(private element: ElementRef) {}

  ngOnChanges(changes: SimpleChanges) {
    if (!isUndefined(changes.stringToNumber.previousValue)) {
      this.changedNumber.emit(true);
    }
  }

  @Input() set stringToNumber(str) {
    if (str == null) {
      str = this.data.edit ? '0' : null;
    }

    if (!this.data.edit && str == null) {
      this.number.emit(null);
      return;
    }

    let negativeNumber: boolean = false;
    let decimalNumber: boolean = false;
    let nominalValue: string = '';
    let decimalValue: string = '';
    let trimmed = str.replace(/,+/g, '');
    let numbers = [];
    let decimalNumbers = [];
    if (trimmed[0] == '-') {
      trimmed = str.substring(1, trimmed.length);
      negativeNumber = true;
    }
    if (trimmed.indexOf('.') != -1) {
      decimalNumber = true;
      nominalValue = trimmed.substring(0, trimmed.indexOf('.'));
      decimalValue = trimmed.substring(trimmed.indexOf('.') + 1, trimmed.length);
    }
    if (!decimalNumber) {
      for (let i = 0; i < trimmed.length; i += 3) {
        if (trimmed.length - i < 3) {
          numbers.unshift(trimmed.substr(0, trimmed.length - i));
        } else {
          numbers.unshift(trimmed.substr(trimmed.length - i - 3, 3));
        }
      }
    } else {
      for (let i = 0; i < nominalValue.length; i += 3) {
        if (nominalValue.length - i < 3) {
          numbers.unshift(nominalValue.substr(0, nominalValue.length - i));
        } else {
          numbers.unshift(nominalValue.substr(nominalValue.length - i - 3, 3));
        }
      }
      for (let i = 0; i < decimalValue.length; i += 3) {
        if (decimalValue.length - i < 3) {
          decimalNumbers.unshift(decimalValue.substr(0, decimalValue.length - i));
        } else {
          decimalNumbers.unshift(decimalValue.substr(decimalValue.length - i - 3, 3));
        }
      }
    }

    if (negativeNumber) {
      if (!decimalNumber) {
        this.element.nativeElement.value = `-${numbers.join(',')}`;
      } else {
        let decimal: string = '';
        decimal = decimalNumbers[0];
        decimal += !isUndefined(decimalNumbers[1]) ? decimalNumbers[1] : '';
        this.element.nativeElement.value = `-${numbers.join(',')}.${decimal.substring(0, 3)}`;
      }
    } else {
      if (!decimalNumber) {
        this.element.nativeElement.value = numbers.join(',');
      } else {
        let decimal: string = '';
        decimal = decimalNumbers[0];
        decimal += !isUndefined(decimalNumbers[1]) ? decimalNumbers[1] : '';
        this.element.nativeElement.value = `${numbers.join(',')}.${decimal.substring(0, 3)}`;
      }
    }

    if (trimmed.length != 0) {
      if (!decimalNumber) {
        negativeNumber ? this.number.emit(parseInt(`-${trimmed}`, 10)) : this.number.emit(parseInt(trimmed, 10));
      } else {
        negativeNumber
          ? this.number.emit(parseFloat(`-${numbers.join('')}.${decimalValue}`))
          : this.number.emit(parseFloat(`${numbers.join('')}.${decimalValue}`));
      }
      this.emptyNumber.emit(false);
    } else {
      this.number.emit(null);
      this.emptyNumber.emit(true);
    }
  }

  @HostListener('input', ['$event'])
  onKeyDown(event: any) {
    let negativeNumber: boolean = false;
    let decimalNumber: boolean = false;
    const input = event.target as HTMLInputElement;
    let inputSelectionIndex: number = input.selectionStart;
    if (/[^-\d]+/.test(event.data)) {
      if (event.data == '.' || event.data == ',') {
        if (event.data == ',') {
          input.value = `${input.value.substr(0, input.value.length - 1)}.`;
        }
        if (input.value.split('.').length - 1 < 2 && input.value.length != 1) {
          input.value = `${input.value.substr(0, input.value.length - 1)}.`;
        } else {
          input.value = input.value.substr(0, input.value.length - 1);
        }
      } else {
        input.value = input.value.substr(0, input.value.length - 1);
      }
      let trimmed = input.value.replace(/,+/g, '');
      if (trimmed.length != 0 && trimmed.indexOf('.') == -1) {
        this.number.emit(parseInt(trimmed, 10));
        this.emptyNumber.emit(false);
      } else if (trimmed.length != 0 && trimmed.indexOf('.') != -1) {
        this.number.emit(parseFloat(trimmed));
        this.emptyNumber.emit(false);
      } else {
        this.number.emit(0);
        this.emptyNumber.emit(true);
      }
    } else {
      if (event.data == '-' && input.selectionStart != 1 && input.value.indexOf('-') != 1) {
        input.value = input.value.slice(0, input.selectionStart - 1) + input.value.slice(input.selectionStart);
      }
      if (input.value.indexOf('.') != -1) {
        var firstPart = input.value.substring(0, input.value.indexOf('.'));
        var secondPart = input.value.substring(input.value.indexOf('.') + 1, input.value.length);
        decimalNumber = true;
      }

      let trimmed = decimalNumber ? firstPart.replace(/,+/g, '') : input.value.replace(/,+/g, '');
      if (trimmed[0] == '-') {
        trimmed = trimmed.substring(1, trimmed.length);
        negativeNumber = true;
      }
      let numbers = [];
      for (let i = 0; i < trimmed.length; i += 3) {
        if (trimmed.length - i < 3) {
          numbers.unshift(trimmed.substr(0, trimmed.length - i));
        } else {
          numbers.unshift(trimmed.substr(trimmed.length - i - 3, 3));
        }
      }

      this.invalidNumber.emit(false);

      input.value = negativeNumber ? `-${numbers.join(',')}` : numbers.join(',');
      input.value = decimalNumber ? `${input.value}.${secondPart.substr(0, 3)}` : input.value;
      if (numbers.length > 1 && numbers[0].length == 1) {
        input.setSelectionRange(inputSelectionIndex + 1, inputSelectionIndex + 1);
      } else {
        input.setSelectionRange(inputSelectionIndex, inputSelectionIndex);
      }
      if (trimmed.length != 0) {
        if (negativeNumber) {
          decimalNumber
            ? this.number.emit(parseFloat(`-${trimmed}.${secondPart.substr(0, 3)}`))
            : this.number.emit(parseInt(`-${trimmed}`, 10));
        } else {
          decimalNumber
            ? this.number.emit(parseFloat(`${trimmed}.${secondPart.substr(0, 3)}`))
            : this.number.emit(parseInt(trimmed, 10));
        }
        this.emptyNumber.emit(false);
      } else {
        this.number.emit(null);
        this.emptyNumber.emit(true);
      }
    }
  }

  @HostListener('keydown', ['$event'])
  onBackSpacePressed(event: any) {
    const input = event.target as HTMLInputElement;
    let inputIndex: number = input.selectionStart;
    if (event.which == 8) {
      let selectedPart = input.value.substr(input.selectionStart, input.selectionEnd - input.selectionStart);
      let decimalNumber: boolean = false;
      let negativeNumber: boolean = false;
      if (input.value[0] == '-' && input.value.length == 2) {
        input.value = '0';
        this.element.nativeElement.value = '';
        this.number.emit(0);
        this.emptyNumber.emit(true);
      } else {
        input.value =
          input.selectionStart == input.selectionEnd
            ? input.value.slice(0, inputIndex - 1) + input.value.slice(inputIndex)
            : input.value.slice(0, input.selectionStart) + input.value.slice(input.selectionEnd);
        if (input.value.indexOf('.') != -1) {
          var firstPart = input.value.substring(0, input.value.indexOf('.'));
          var secondPart = input.value.substring(input.value.indexOf('.') + 1, input.value.length);
          decimalNumber = true;
        }
        var trimmed = decimalNumber ? firstPart.replace(/,+/g, '') : input.value.replace(/,+/g, '');
        if (trimmed[0] == '-') {
          trimmed = trimmed.substring(1, trimmed.length);
          negativeNumber = true;
        }

        let numbers = [];
        for (let i = 0; i < trimmed.length; i += 3) {
          if (trimmed.length - i < 3) {
            numbers.unshift(trimmed.substr(0, trimmed.length - i));
          } else {
            numbers.unshift(trimmed.substr(trimmed.length - i - 3, 3));
          }
        }
        input.value = negativeNumber ? `-${numbers.join(',')}` : numbers.join(',');
        input.value = decimalNumber ? `${input.value}.${secondPart.substr(0, 3)}` : input.value;
        if (this.checkArrayEntriesLength(numbers, 3) && selectedPart.length == 0) {
          input.setSelectionRange(inputIndex - 2, inputIndex - 2);
        } else if (selectedPart.length == 0) {
          input.setSelectionRange(inputIndex - 1, inputIndex - 1);
        } else {
          input.setSelectionRange(inputIndex, inputIndex);
        }
        if (trimmed.length != 0) {
          if (negativeNumber) {
            decimalNumber
              ? this.number.emit(parseFloat(`-${trimmed}.${secondPart.substr(0, 3)}`))
              : this.number.emit(parseInt(`-${trimmed}`, 10));
          } else {
            decimalNumber
              ? this.number.emit(parseFloat(`${trimmed}.${secondPart.substr(0, 3)}`))
              : this.number.emit(parseInt(trimmed, 10));
          }

          this.emptyNumber.emit(false);
        } else {
          this.number.emit(null);
          this.emptyNumber.emit(true);
        }
      }
    }
  }

  private checkArrayEntriesLength(array: any[], length: number): boolean {
    let aux: boolean = true;
    array.filter((entry) => entry.length != length).map((res) => (aux = false));
    return aux;
  }
}

@NgModule({
  declarations: [NumberFormatDirective],
  exports: [NumberFormatDirective],
})
export class NumberFormatDirectiveModule {}
