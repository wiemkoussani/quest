import { MetricTemplateInstance } from './MetricTemplateInstance';

export class MetricIdentifiers {
  identifier: string;
  metricTemplateInstances: MetricTemplateInstance[];
  category: string;
  date: Date;
  modeType: string;

  constructor() {
    this.metricTemplateInstances = [];
  }
}
