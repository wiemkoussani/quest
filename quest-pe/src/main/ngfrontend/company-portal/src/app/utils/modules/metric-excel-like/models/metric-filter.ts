import { Template } from './template';
import { Parameter } from 'src/app/utils/models/parameter';
import { PeriodTypeEnum } from './Enumerations/period-type.enum';

export class MetricFilter {
  templates: Template[];
  scenario: Parameter[];
  years: number[];
  periodicity: PeriodTypeEnum[];
  yearsObj: any[];
  periodicityObj: any[];

  constructor() {
    this.templates = [];
    this.scenario = [];
    this.years = [];
    this.periodicity = [];
    this.yearsObj = [];
    this.periodicityObj = [];
  }
}
