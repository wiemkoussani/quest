import { Pipe, PipeTransform } from '@angular/core';

@Pipe({
  name: 'operationLabel',
})
export class OperationLabelPipe implements PipeTransform {
  transform(value: 'MAX' | 'MIN' | 'SUM' | 'AVG', args?: any): any {
    switch (value) {
      case 'AVG':
        return 'Average';
      case 'MAX':
        return 'Maximum';
      case 'MIN':
        return 'Minimum';
      case 'SUM':
        return 'Summation';
    }
  }
}
