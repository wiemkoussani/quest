import { Pipe, PipeTransform, NgModule } from '@angular/core';

@Pipe({
  name: 'multipleFormat',
})
export class MultipleFormatPipe implements PipeTransform {
  transform(value: any, args?: any): any {
    let result: String;
    if (value == null || Number.isNaN(value)) {
      result = '-';
    } else {
      result = `${value.toFixed(2)}x`;
    }
    return result;
  }
}

@NgModule({
  declarations: [MultipleFormatPipe],
  exports: [MultipleFormatPipe],
})
export class MultipleFormatPipeModule {}
