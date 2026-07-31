import { Parameter } from 'models-lib';

export class MetricParameters {
  reportingFormat: any[];
  quantityTypes: Parameter[];
  levels: Parameter[];

  constructor() {
    this.reportingFormat = [];
    this.quantityTypes = [];
    this.levels = [];
  }
}
