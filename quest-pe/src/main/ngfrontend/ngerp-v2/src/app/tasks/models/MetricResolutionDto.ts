export class MetricResolutionDto {
  preservedMetrics: any[];
  deletedMetrics: any[];

  constructor() {
    this.preservedMetrics = [];
    this.deletedMetrics = [];
  }
}
