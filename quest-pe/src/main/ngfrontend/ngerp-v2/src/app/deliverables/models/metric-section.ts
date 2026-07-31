import { Metric } from './metric';

export class MetricSection {
  active: boolean;
  id: number;
  metrics: Metric[];
  name: string;
  parentSection: MetricSection;
  subSections: MetricSection[];

  constructor() {
    this.active = true;
    this.metrics = [];
    this.subSections = [];
  }
}
