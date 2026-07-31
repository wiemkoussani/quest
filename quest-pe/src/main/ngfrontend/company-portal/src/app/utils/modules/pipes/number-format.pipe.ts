import { NgModule, Pipe, PipeTransform } from '@angular/core';

@Pipe({
  name: 'numberFormat',
})
export class NumberFormatPipe implements PipeTransform {
  transform(value: any, args?: any): any {
    let returnedNumber: string = '';
    let number: string;
    let negative: boolean = false;
    if (value == null || Number.isNaN(value)) {
      return '-';
    }
    if (value == '0') {
      return '0';
    }
    if (value.toString().indexOf('-') != -1) {
      number = value.toString();
      number = number.substring(1, number.length);
      negative = true;
    } else {
      number = value.toString();
    }
    let leftNumber: string;
    let rightNumber: string;
    if (number.indexOf('.') != -1) {
      leftNumber = number.substring(0, number.indexOf('.'));
      rightNumber = number.substring(number.indexOf('.') + 1, number.length);
      if (leftNumber.length < 4) {
        switch (leftNumber.length) {
          case 1: {
            returnedNumber = `${leftNumber}.${rightNumber.substr(0, 2)}`;
            break;
          }
          case 2: {
            returnedNumber = `${leftNumber}.${rightNumber.substr(0, 1)}`;
            break;
          }
          case 3: {
            returnedNumber = leftNumber;
            break;
          }
          default: {
            break;
          }
        }
      } else if (leftNumber.length < 7) {
        switch (leftNumber.length) {
          case 4: {
            returnedNumber = `${leftNumber.substr(0, 1)}.${leftNumber.substr(1, 2)}k`;
            break;
          }
          case 5: {
            returnedNumber = `${leftNumber.substr(0, 2)}.${leftNumber.substr(2, 1)}k`;
            break;
          }
          case 6: {
            returnedNumber = `${leftNumber.substr(0, 3)}k`;
            break;
          }
          default: {
            break;
          }
        }
      } else if (leftNumber.length < 10) {
        switch (leftNumber.length) {
          case 7: {
            returnedNumber = `${leftNumber.substr(0, 1)}.${leftNumber.substr(1, 2)}m`;
            break;
          }
          case 8: {
            returnedNumber = `${leftNumber.substr(0, 2)}.${leftNumber.substr(2, 1)}m`;
            break;
          }
          case 9: {
            returnedNumber = `${leftNumber.substr(0, 3)}m`;
            break;
          }
          default: {
            break;
          }
        }
      } else {
        let milliards: string;
        let millions: string;
        millions = leftNumber.substring(leftNumber.length - 9, leftNumber.length);
        milliards = leftNumber.substring(0, leftNumber.length - 9);
        if (milliards.length < 4) {
          returnedNumber = `${milliards},${millions.substr(0, 3)}m`;
        }
        if (milliards.length < 7 && milliards.length > 3) {
          switch (milliards.length) {
            case 4: {
              returnedNumber = `${milliards.substr(0, 1)},${milliards.substr(1, 3)},${millions.substr(0, 3)}m`;
              break;
            }
            case 5: {
              returnedNumber = `${milliards.substr(0, 2)},${milliards.substr(2, 3)},${millions.substr(0, 3)}m`;
              break;
            }
            case 6: {
              returnedNumber = `${milliards.substr(0, 3)},${milliards.substr(3, 3)},${millions.substr(0, 3)}m`;
              break;
            }
            default: {
              break;
            }
          }
        }
        if (milliards.length < 10 && milliards.length > 6) {
          switch (milliards.length) {
            case 7: {
              returnedNumber = `${milliards.substr(0, 1)},${milliards.substr(1, 3)},${milliards.substr(
                4,
                3,
              )},${millions.substr(0, 3)}m`;
              break;
            }
            case 8: {
              returnedNumber = `${milliards.substr(0, 2)},${milliards.substr(2, 3)},${milliards.substr(
                5,
                3,
              )},${millions.substr(0, 3)}m`;
              break;
            }
            case 9: {
              returnedNumber = `${milliards.substr(0, 3)},${milliards.substr(3, 3)},${milliards.substr(
                6,
                3,
              )},${millions.substr(0, 3)}m`;
              break;
            }
            default: {
              break;
            }
          }
        }
      }
    } else {
      leftNumber = number;
      if (leftNumber.length < 4) {
        returnedNumber = leftNumber;
      } else if (leftNumber.length < 7) {
        switch (leftNumber.length) {
          case 4: {
            returnedNumber = `${leftNumber.substr(0, 1)}.${leftNumber.substr(1, 2)}k`;
            break;
          }
          case 5: {
            returnedNumber = `${leftNumber.substr(0, 2)}.${leftNumber.substr(2, 1)}k`;
            break;
          }
          case 6: {
            returnedNumber = `${leftNumber.substr(0, 3)}k`;
            break;
          }
          default: {
            break;
          }
        }
      } else if (leftNumber.length < 10) {
        switch (leftNumber.length) {
          case 7: {
            returnedNumber = `${leftNumber.substr(0, 1)}.${leftNumber.substr(1, 2)}m`;
            break;
          }
          case 8: {
            returnedNumber = `${leftNumber.substr(0, 2)}.${leftNumber.substr(2, 1)}m`;
            break;
          }
          case 9: {
            returnedNumber = `${leftNumber.substr(0, 3)}m`;
            break;
          }
          default: {
            break;
          }
        }
      } else {
        let milliards: string;
        let millions: string;
        millions = leftNumber.substring(leftNumber.length - 9, leftNumber.length);
        milliards = leftNumber.substring(0, leftNumber.length - 9);
        if (milliards.length < 4) {
          returnedNumber = `${milliards},${millions.substr(0, 3)}m`;
        }
        if (milliards.length < 7 && milliards.length > 3) {
          switch (milliards.length) {
            case 4: {
              returnedNumber = `${milliards.substr(0, 1)},${milliards.substr(1, 3)},${millions.substr(0, 3)}m`;
              break;
            }
            case 5: {
              returnedNumber = `${milliards.substr(0, 2)},${milliards.substr(2, 3)},${millions.substr(0, 3)}m`;
              break;
            }
            case 6: {
              returnedNumber = `${milliards.substr(0, 3)},${milliards.substr(3, 3)},${millions.substr(0, 3)}m`;
              break;
            }
            default: {
              break;
            }
          }
        }
        if (milliards.length < 10 && milliards.length > 6) {
          switch (milliards.length) {
            case 7: {
              returnedNumber = `${milliards.substr(0, 1)},${milliards.substr(1, 3)},${milliards.substr(
                4,
                3,
              )},${millions.substr(0, 3)}m`;
              break;
            }
            case 8: {
              returnedNumber = `${milliards.substr(0, 2)},${milliards.substr(2, 3)},${milliards.substr(
                5,
                3,
              )},${millions.substr(0, 3)}m`;
              break;
            }
            case 9: {
              returnedNumber = `${milliards.substr(0, 3)},${milliards.substr(3, 3)},${milliards.substr(
                6,
                3,
              )},${millions.substr(0, 3)}m`;
              break;
            }
            default: {
              break;
            }
          }
        }
      }
    }
    if (negative.valueOf() == true) {
      return `-${returnedNumber}`;
    }
    return returnedNumber;
  }
}

@NgModule({
  declarations: [NumberFormatPipe],
  exports: [NumberFormatPipe],
})
export class NumberFormatPipeModule {}
