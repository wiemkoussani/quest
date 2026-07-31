import { Pipe, PipeTransform } from '@angular/core';

@Pipe({
  name: 'commaNumber'
})
export class CommaNumberPipePipe implements PipeTransform {

   transform(value: number | null | undefined): string {
    if (value == null) return '';
    const fixed = value.toFixed(3);
    return fixed.replace('.', ',');
  }

}
