import { Inject, NgModule, Pipe, PipeTransform } from '@angular/core';
import { NumberFormatModeEnum } from 'models-lib';
import { isNil } from 'lodash';

@Pipe({
  name: 'numberFormat',
})
export class NumberFormatPipe implements PipeTransform {
  constructor(@Inject('CONFIG') private CONFIG: any) {}
  DECIMAL_PLACE = 10;
  formatBehavior = this.CONFIG.numberFormatBehavior;
  transform(value: any, formatBehaviorArg?: any, decimalRoundCount?: number, isUndefined?: boolean): any {
    this.formatBehavior = isNil(formatBehaviorArg) ? this.CONFIG.numberFormatBehavior : formatBehaviorArg;
    let returnedNumber: string = '';
    let number: string;
    let negative: boolean = false;

    if (!isNil(isUndefined) && isUndefined === true) {
      return 'N.D';
    }
    if (value == '0') {
      return '0';
    }
    if (value == null || Number.isNaN(value) || value == 'null' || value == '-' || value == '') {
      return '-';
    }

    if (this.isNegative(value)) {
      number = value.toString();
      number = number.substring(1, number.length);
      negative = true;
    } else {
      number = value.toString();
    }
    let leftNumber: string;
    let rightNumber: string;
    number = NumberFormatPipe.roundDecimals(number, decimalRoundCount);
    if (number.indexOf('.') != -1) {
      number = NumberFormatPipe.roundDecimals(number, decimalRoundCount);
      if (number.indexOf('.') != -1) {
        leftNumber = number.substring(0, number.indexOf('.'));
        rightNumber = number.substring(number.indexOf('.') + 1, number.length);
      } else {
        leftNumber = number;
        rightNumber = null;
      }
      if (this.formatBehavior == NumberFormatModeEnum.RAW_DISPLAY) {
        if (leftNumber.length > 3) {
          let excludedCharsCount = leftNumber.length % 3;
          let excludedChars = leftNumber.substr(0, excludedCharsCount);
          leftNumber =
            excludedChars +
            (excludedChars.length == 0 ? '' : ',') +
            NumberFormatPipe.formatWithSeparator(leftNumber.substr(excludedCharsCount));
        }
        returnedNumber = leftNumber + (!isNil(rightNumber) ? `.${rightNumber}` : '');
      } else {
        if (leftNumber.length < 4) {
          switch (leftNumber.length) {
            case 1: {
              returnedNumber = `${leftNumber}.${rightNumber.substr(0, this.DECIMAL_PLACE)}`;
              break;
            }
            case 2: {
              returnedNumber = `${leftNumber}.${rightNumber.substr(0, this.DECIMAL_PLACE)}`;
              break;
            }
            case 3: {
              returnedNumber = `${leftNumber}.${rightNumber.substr(0, this.DECIMAL_PLACE)}`;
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
      }
    } else {
      leftNumber = number;
      if (this.formatBehavior == NumberFormatModeEnum.RAW_DISPLAY) {
        if (leftNumber.length > 3) {
          let excludedCharsCount = leftNumber.length % 3;
          let excludedChars = leftNumber.substr(0, excludedCharsCount);
          leftNumber =
            excludedChars +
            (excludedChars.length == 0 ? '' : ',') +
            NumberFormatPipe.formatWithSeparator(leftNumber.substr(excludedCharsCount));
        }
        returnedNumber = leftNumber;
      } else {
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
    }
    if (negative.valueOf() == true) {
      return `-${returnedNumber}`;
    }
    return returnedNumber;
  }

  private isNegative(value: any) {
    return value.toString().indexOf('-') != -1;
  }

  private static roundDecimals(str: string, roundCount?: number): string {
    let number = +str;
    let count = isNil(roundCount) ? 2 : roundCount;
    number = Math.round((number + Number.EPSILON) * Math.pow(10, count)) / Math.pow(10, count);
    return number.toString();
  }

  private static formatWithSeparator(str: string): string {
    let number: string = '';
    for (let i = 0; i < str.length; i += 3) {
      number += (i == 0 ? '' : ',') + str.substr(i, 3);
    }
    return number;
  }
}

@NgModule({
  declarations: [NumberFormatPipe],
  exports: [NumberFormatPipe],
})
export class NumberFormatPipeModule {}
