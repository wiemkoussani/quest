import { Pipe, PipeTransform, NgModule } from '@angular/core';
import { isNil } from 'lodash';

@Pipe({
  name: 'split',
})
export class SplitPipe implements PipeTransform {
  transform(input: any, separator: string = ' ', index: number): any {
    if (isNil(input)) {
      return input;
    }

    return input.split(separator)[index];
  }
}

@NgModule({
  declarations: [SplitPipe],
  exports: [SplitPipe],
})
export class SplitPipeModule {}
