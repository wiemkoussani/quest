import { Pipe, PipeTransform, NgModule } from '@angular/core';

@Pipe({
  name: 'rateFormat',
})
export class RateFormatPipe implements PipeTransform {
  transform(value: any, args?: any): any {
    let result: String;
    if (value == null || Number.isNaN(value)) {
      result = '-';
    } else {
      result = `${value.toFixed(2)}%`;
    }
    return result;
  }
}

@NgModule({
  declarations: [RateFormatPipe],
  exports: [RateFormatPipe],
})
export class RateFormatPipeModule {}
