import { Pipe, PipeTransform } from '@angular/core';
import { ComplianceEntityField } from 'models-lib';

@Pipe({
  name: 'fieldToIconPipe',
})
export class FieldToIconPipe implements PipeTransform {
  transform(value: ComplianceEntityField): any {
    if (value.enumField) {
      return 'fa fa-caret-square-o-down';
    } else if (value.fieldOfEntityType) {
      return 'pi pi-search';
    } else if (value.fieldType.endsWith('.String')) {
      return 'fa fa-text-height';
    } else if (
      value.fieldType.endsWith('.Integer') ||
      value.fieldType.endsWith('.Long') ||
      value.fieldType.endsWith('.Double') ||
      value.fieldType.endsWith('.BigDecimal') ||
      value.fieldType.endsWith('.Float')
    ) {
      return 'fa fa-hashtag';
    } else if (value.fieldType.endsWith('.Boolean')) {
      return 'fa fa-check-square-o';
    } else if (value.fieldType.endsWith('.Date')) {
      return 'pi pi-calendar';
    }
  }
}
