import { MetricSection } from './metric-section';

export class CatalogConfiguration {
  catalog: MetricSection[];
  deletedMetrics: number[];
  deletedMetricSections: number[];
  constructor() {
    this.catalog = [];
    this.deletedMetrics = [];
    this.deletedMetricSections = [];
  }
}
