import { PipeTransform } from '@angular/core';

/**
 * if displayOnCondition = false  then the footer is empty
 */
export interface FooterFieldConfig {
  template: string;
  field: string;
  formatter?: PipeTransform;
  transformerParam: string;
  displayOnCondition: boolean;
}
