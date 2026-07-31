export class ChartDefinitionMetric {
  companyId: number;
  templateInstanceId: number;
  key: string;
  companyName: string;
  templateName: string;
  metricName: string;

  constructor(draggedMetric: ChartDefinitionMetric) {
    this.key = draggedMetric.key;
    this.companyId = draggedMetric.companyId;
    this.templateInstanceId = draggedMetric.templateInstanceId;
    this.companyName = draggedMetric.companyName;
    this.metricName = draggedMetric.metricName;
    this.templateName = draggedMetric.templateName;
  }
}
