import {
  Directive,
  ElementRef,
  EventEmitter,
  HostListener,
  Input,
  NgModule,
  OnChanges,
  Output,
  SimpleChanges,
} from '@angular/core';
import { isNil, isUndefined } from 'lodash';

@Directive({
  selector: '[number-format]',
})
export class NumberFormatDirective implements OnChanges {
  @Output() number: EventEmitter<number> = new EventEmitter();
  @Output() invalidNumber: EventEmitter<boolean> = new EventEmitter();
  @Output() emptyNumber: EventEmitter<boolean> = new EventEmitter();
  @Output() changedNumber: EventEmitter<boolean> = new EventEmitter();
  @Output() userInput: EventEmitter<number> = new EventEmitter();

  constructor(private element: ElementRef) {}

  ngOnChanges(changes: SimpleChanges) {
    if (!isUndefined(changes.stringToNumber.previousValue)) {
      this.changedNumber.emit(true);
    }
    if (changes.stringToNumber) {
      this.formatValue(this.stringToNumber);
    }
  }
  @Input() isEmptyValue: boolean;
  @Input() decimalPlace = 3; //set to 10 for CTKD and 3 for other clients
  @Input() stringToNumber;

  private formatValue(str: any) {
    if (this.isEmptyValue != true && str.length != 0) str = NumberFormatDirective.roundThreeDecimals(str);
    const input = (isNil(event) ? this.element.nativeElement : event.target) as HTMLInputElement;
    let value = input.value;
    let isNegativeNumber: boolean = false;
    let isDecimalNumber: boolean = false;
    let nominalValue: string = '';
    let decimalValue: string = '';
    let trimmed = str.replace(/,+/g, '');
    let numbers = [];
    let decimalNumbers = [];
    if ((value == '-' || value == '0') && str == 0) {
      this.number.emit(null);
      this.emptyNumber.emit(true);
      this.onKeyDown(event);
    } else {
      if (trimmed[0] == '-' || (trimmed[0] == '0' && trimmed[1] == '-')) {
        trimmed = str.substring(1, trimmed.length);
        isNegativeNumber = true;
      }
      if (trimmed.indexOf('.') != -1) {
        isDecimalNumber = true;
        nominalValue = trimmed.substring(0, trimmed.indexOf('.'));
        decimalValue = trimmed.substring(trimmed.indexOf('.') + 1, trimmed.length);
      }
      if (!isDecimalNumber) {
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
      }

      if (isNegativeNumber) {
        if (!isDecimalNumber) {
          this.element.nativeElement.value = `-${numbers.join(',')}`;
        } else {
          this.element.nativeElement.value = `-${numbers.join(',')}.${decimalValue.substring(0, this.decimalPlace)}`;
        }
      } else {
        if (!isDecimalNumber) {
          this.element.nativeElement.value = numbers.join(',');
        } else {
          this.element.nativeElement.value = `${numbers.join(',')}.${decimalValue.substring(0, this.decimalPlace)}`;
        }
      }
      if (trimmed == '0' && (value == '-' || value == '0')) {
        this.number.emit(parseInt(`-${0}`, 10));
        this.emptyNumber.emit(false);
      } else if (trimmed.length != 0) {
        if (!isDecimalNumber) {
          isNegativeNumber ? this.number.emit(parseInt(`-${trimmed}`, 10)) : this.number.emit(parseInt(trimmed, 10));
        } else {
          isNegativeNumber
            ? this.number.emit(parseFloat(`-${numbers.join('')}.${decimalValue}`))
            : this.number.emit(parseFloat(`${numbers.join('')}.${decimalValue}`));
        }
        this.emptyNumber.emit(false);
      } else {
        this.number.emit(null);
        this.emptyNumber.emit(true);
      }
    }
  }

  @HostListener('input', ['$event'])
  onKeyDown(event: any) {
    //console.log(event);
    let isNegativeNumber: boolean = false;
    let isDecimalNumber: boolean = false;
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
        input.value = input.value.replace(/[,|\s]+/g, '');
      }
      let trimmed = input.value.replace(/,+/g, '');
      if (trimmed == '-' || trimmed == '-.') {
        this.number.emit(0);
        this.userInput.emit(0);
        this.emptyNumber.emit(true);
      } else if (trimmed.length != 0 && trimmed.indexOf('.') == -1) {
        this.number.emit(parseInt(trimmed, 10));
        this.userInput.emit(parseInt(trimmed, 10));
        this.emptyNumber.emit(false);
      } else if (trimmed.length != 0 && trimmed.indexOf('.') != -1) {
        this.number.emit(parseFloat(trimmed));
        this.userInput.emit(parseFloat(trimmed));
        this.emptyNumber.emit(false);
      } else {
        this.number.emit(0);
        this.userInput.emit(0);
        this.emptyNumber.emit(true);
      }
    } else {
      if (event.data == '-' && input.selectionStart != 1 && input.value.indexOf('-') != -1) {
        // (input.value.charAt(0)=='0')?this.element.nativeElement.value = '-':noop();
        input.value =
          input.value.charAt(0) == '0'
            ? input.value.slice(input.selectionStart - 1)
            : input.value.slice(0, input.selectionStart - 1) + input.value.slice(input.selectionStart);
      }
      if (input.value.indexOf('.') != -1) {
        var firstPart = input.value.substring(0, input.value.indexOf('.'));
        var secondPart = input.value.substring(input.value.indexOf('.') + 1, input.value.length);
        isDecimalNumber = true;
      }

      let trimmed = isDecimalNumber ? firstPart.replace(/,+/g, '') : input.value.replace(/,+/g, '');
      if (trimmed[0] == '-') {
        trimmed = trimmed.substring(1, trimmed.length);
        isNegativeNumber = true;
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

      input.value = isNegativeNumber ? `-${numbers.join(',')}` : numbers.join(',');
      input.value = isDecimalNumber ? `${input.value}.${secondPart.substr(0, this.decimalPlace)}` : input.value;
      // console.log(input.value)
      if (numbers.length > 1 && numbers[0].length == 1) {
        input.setSelectionRange(inputSelectionIndex + 1, inputSelectionIndex + 1);
      } else {
        input.setSelectionRange(inputSelectionIndex, inputSelectionIndex);
      }
      if (trimmed.length == 0 && input.value == '-') {
        this.number.emit(parseInt(`-${0}`, 10));
        this.userInput.emit(parseInt(`-${0}`, 10));
        this.emptyNumber.emit(false);
      } else if (trimmed.length != 0) {
        let res;
        if (isNegativeNumber) {
          res = isDecimalNumber
            ? parseFloat(`-${trimmed}.${secondPart.substr(0, this.decimalPlace)}`)
            : parseInt(`-${trimmed}`, 10);
        } else {
          res = isDecimalNumber
            ? parseFloat(`${trimmed}.${secondPart.substr(0, this.decimalPlace)}`)
            : parseInt(trimmed, 10);
        }
        this.number.emit(res);
        this.userInput.emit(res);
        this.emptyNumber.emit(false);
      } else {
        this.number.emit(null);
        this.userInput.emit(null);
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
        this.userInput.emit(0);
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
        input.value = decimalNumber ? `${input.value}.${secondPart.substr(0, this.decimalPlace)}` : input.value;
        if (this.checkArrayEntriesLength(numbers, 3) && selectedPart.length == 0) {
          input.setSelectionRange(inputIndex - 2, inputIndex - 2);
        } else if (selectedPart.length == 0) {
          input.setSelectionRange(inputIndex - 1, inputIndex - 1);
        } else {
          input.setSelectionRange(inputIndex, inputIndex);
        }
        if (trimmed.length != 0) {
          let res;
          if (negativeNumber) {
            res = decimalNumber
              ? parseFloat(`-${trimmed}.${secondPart.substr(0, this.decimalPlace)}`)
              : parseInt(`-${trimmed}`, 10);
          } else {
            res = decimalNumber
              ? parseFloat(`${trimmed}.${secondPart.substr(0, this.decimalPlace)}`)
              : parseInt(trimmed, 10);
          }
          this.number.emit(res);
          this.userInput.emit(res);
          this.emptyNumber.emit(false);
        } else {
          this.number.emit(null);
          this.userInput.emit(null);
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

  private static roundThreeDecimals(str: string): string {
    let number = +str;
    number = Math.round((number + Number.EPSILON) * 100000000) / 100000000;
    return number.toString();
  }
}
