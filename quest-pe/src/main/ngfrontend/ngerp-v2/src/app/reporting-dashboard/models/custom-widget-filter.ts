export class CustomWidgetFilter {
  datePeriodFilter: {
    interval: { min: Date; max: Date };
    selectedPeriodType: Array<'AT_ENTRY' | 'AT_EXIT' | 'MONTHLY' | 'QUARTERLY' | 'HALF_YEARLY' | 'ANNUALLY' | 'DATES'>;
    selectedScenarios: Array<any>;
  };
  metricFilter: { selectedMetrics: Array<any> };
  companyFilter: { selectedCompanies: Array<any> };

  constructor() {
    this.companyFilter = { selectedCompanies: [] };
    this.datePeriodFilter = {
      interval: { min: null, max: null },
      selectedPeriodType: ['AT_ENTRY', 'AT_EXIT', 'MONTHLY', 'QUARTERLY', 'HALF_YEARLY', 'ANNUALLY', 'DATES'],
      selectedScenarios: [],
    };
    this.metricFilter = { selectedMetrics: [] };
  }
}
