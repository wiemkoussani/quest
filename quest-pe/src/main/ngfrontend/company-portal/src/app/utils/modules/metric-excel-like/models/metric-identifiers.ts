import { MetricTemplateInstance } from './MetricTemplateInstance';

export class MetricIdentifiers {
  identifier: string;
  metricTemplateInstances: MetricTemplateInstance[];
  category: string;

  constructor() {
    this.metricTemplateInstances = [];
  }
}
