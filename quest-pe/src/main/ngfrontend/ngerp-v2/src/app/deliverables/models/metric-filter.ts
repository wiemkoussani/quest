import { Template } from './template';
import { Parameter } from 'models-lib';
import { PeriodTypeEnum } from './Enumerations/period-type.enum';
import { Review } from './review';
import { ReviewInformation } from './review-information';
import { DealMetricInfo } from '../../pipeline/models/DealMetricInfo';

export class MetricFilter {
  templates: Template[];
  scenario: Parameter[];
  years: number[];
  periodicity: PeriodTypeEnum[];
  yearsObj: any[];
  periodicityObj: any[];
  entreeDate: any;
  unselectedMetrics: any[];
  unselectedGroups: any[];
  reviews: ReviewInformation[];
  dealMetricInfo: DealMetricInfo;

  constructor() {
    this.templates = [];
    this.scenario = [];
    this.years = [];
    this.periodicity = [];
    this.yearsObj = [];
    this.periodicityObj = [];
    this.entreeDate = null;
    this.unselectedMetrics = [];
    this.unselectedGroups = [];
    this.reviews = [];
    this.dealMetricInfo = new DealMetricInfo();
  }
}
