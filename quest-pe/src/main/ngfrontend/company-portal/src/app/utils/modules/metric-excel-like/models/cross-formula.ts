import { isNil } from 'lodash';

export class CrossFormula {
  id: number;
  identifier: string;
  operation: string;
  template: any;
  metric: any;
  scenario: any;
  periodicity: any;
  yearStart: number;
  yearEnd: number;
  constructor(identifier?: string) {
    this.id = null;
    this.identifier = null;
    this.operation = null;
    this.template = null;
    this.metric = null;
    this.scenario = null;
    this.periodicity = null;
    this.yearStart = null;
    this.yearEnd = null;
    if (!isNil(identifier)) {
      this.identifier = identifier;
    }
  }
}
