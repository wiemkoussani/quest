import { CustomWidgetFilter } from './custom-widget-filter';

export class CustomWidgetConfiguration {
  filter: CustomWidgetFilter;
  chartsDefinition: {
    chartType: 'LINE' | 'BAR' | 'EXPOSURE';
    metrics: {
      companyId: number;
      templateInstanceId: number;
      key: string;
      companyName: string;
      templateName: string;
      metricName: string;
    }[];
  }[];

  constructor() {
    this.filter = new CustomWidgetFilter();
    this.chartsDefinition = [];
  }
}
