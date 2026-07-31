import { Template } from './template';
import { Metric } from './metric';

export class IndicatorBloc {
  id: number;
  identifier: string;
  template: Template;
  metric: Metric;

  constructor() {}
}
