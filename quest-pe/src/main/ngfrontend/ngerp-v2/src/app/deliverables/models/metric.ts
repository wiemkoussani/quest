import { Parameter } from 'models-lib';
import { isNil } from 'lodash';
import { MetricDefinition } from './metric-definition';

export class Metric {
  active: boolean;
  id: number;
  name: string;
  identifier: string;
  reportingFormat: any;
  definitions: MetricDefinition[];
  quantityType: Parameter;
  level: Parameter;
  subSection: any;

  constructor(subSection?: any) {
    this.active = true;
    if (!isNil(subSection)) this.subSection = subSection;
    this.definitions = [
      { language: 'EN', definition: '' },
      { language: 'FR', definition: '' },
    ];
  }
}
