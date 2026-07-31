import { Pipe, PipeTransform } from '@angular/core';
import { isNil } from 'lodash';

@Pipe({
  name: 'displayMetricValue',
})
export class DisplayMetricValuePipe implements PipeTransform {
  transform(value: string, args?: any): any {
    if (isNil(value)) return '-';
    if (value.toLowerCase() == 'null') return '-';
    return value;
  }
}
