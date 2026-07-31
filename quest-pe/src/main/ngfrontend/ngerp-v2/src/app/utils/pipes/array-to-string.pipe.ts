import { NgModule, Pipe, PipeTransform } from '@angular/core';
import { isNil } from 'lodash';
import { LimitToPipeModule } from 'window-lib';

@Pipe({
  name: 'arrayToString',
})
export class ArrayToStringPipe implements PipeTransform {
  constructor() {}

  transform(arr: any[], property?: string): any {
    if (arr.length == 0) {
      return '-';
    }
    let result = '';
    const isNotAnObject = isNil(property);
    if (isNotAnObject) {
      for (let i: number = 0; i < arr.length; i++) {
        result = result + arr[i];
        if (i < arr.length - 1) {
          result = `${result}, `;
        }
      }
    } else {
      for (let i: number = 0; i < arr.length; i++) {
        result = result + arr[i][property];
        if (i < arr.length - 1) {
          result = `${result}, `;
        }
      }
    }
    return result;
  }
}

@NgModule({
  declarations: [ArrayToStringPipe],
  imports: [LimitToPipeModule],
  exports: [ArrayToStringPipe],
})
export class ArrayToStringPipeModule {}
