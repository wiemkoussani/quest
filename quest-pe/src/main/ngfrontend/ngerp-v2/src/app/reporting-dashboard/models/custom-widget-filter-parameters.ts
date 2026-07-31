import { TreeNode } from 'primeng/api';

export class CustomWidgetFilterParameters {
  companies: Array<any>;
  periodTypes: Array<'AT_ENTRY' | 'AT_EXIT' | 'MONTHLY' | 'QUARTERLY' | 'HALF_YEARLY' | 'ANNUALLY' | 'DATES'>;
  scenarios: Array<any>;
  chartTypes: Array<{ label: string; value: string }>;
  metricsByTemplateTree: TreeNode[];

  constructor() {
    this.companies = [];
    this.periodTypes = ['AT_ENTRY', 'AT_EXIT', 'MONTHLY', 'QUARTERLY', 'HALF_YEARLY', 'ANNUALLY', 'DATES'];
    this.scenarios = [];
    this.chartTypes = [
      { label: 'Line', value: 'LINE' },
      { label: 'Bar', value: 'BAR' },
      { label: 'Exposure', value: 'EXPOSURE' },
    ];
    this.metricsByTemplateTree = [];
  }
}
