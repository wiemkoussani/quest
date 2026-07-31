import { ChartDefinitionMetric } from './chart-definition-metric';

export class ChartDefinition {
  chartType: 'LINE' | 'BAR' | 'EXPOSURE';
  metrics: ChartDefinitionMetric[];

  constructor(draggedMetric: ChartDefinitionMetric) {
    this.chartType = 'LINE';
    this.metrics = [
      {
        key: draggedMetric.key,
        companyId: draggedMetric.companyId,
        templateInstanceId: draggedMetric.templateInstanceId,
        companyName: draggedMetric.companyName,
        metricName: draggedMetric.metricName,
        templateName: draggedMetric.templateName,
      },
    ];
  }
}
