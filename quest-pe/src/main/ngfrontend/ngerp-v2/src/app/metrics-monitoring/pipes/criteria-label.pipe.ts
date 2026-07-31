import { Pipe, PipeTransform } from '@angular/core';

@Pipe({
  name: 'criteriaLabel',
})
export class CriteriaLabelPipe implements PipeTransform {
  transform(value: 'FUND' | 'SECTOR' | 'REGION' | 'OFFICE_IN_CHARGE' | 'INTERNAL_SECTOR', args?: any): any {
    switch (value) {
      case 'FUND':
        return 'Fund';
      case 'INTERNAL_SECTOR':
        return 'Internal Sector';
      case 'OFFICE_IN_CHARGE':
        return 'Office In Charge';
      case 'REGION':
        return 'Region';
      case 'SECTOR':
        return 'Sector';
    }
  }
}
