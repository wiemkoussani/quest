import { Pipe, PipeTransform, NgModule } from '@angular/core';
import { isNil } from 'lodash';

@Pipe({
  name: 'limitTo',
})
export class LimitToPipe implements PipeTransform {
  transform(value: string, length: number): any {
    if (!isNil(value)) {
      return value.length > length ? `${value.substring(0, length)}...` : value;
    }
    return '';
  }
}

@NgModule({
  declarations: [LimitToPipe],
  exports: [LimitToPipe],
})
export class LimitToPipeModule {}
