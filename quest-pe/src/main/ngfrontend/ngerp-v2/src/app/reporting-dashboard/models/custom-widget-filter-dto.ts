import { DatePeriodFilterDto } from './date-period-filter-dto';

export class CustomWidgetFilterDto {
  selectedCompanies: number[];
  datePeriodFilter: DatePeriodFilterDto;
  selectedMetrics: { key: string; templateInstanceId: number }[];

  constructor() {
    this.selectedCompanies = [];
    this.datePeriodFilter = {
      interval: { min: new Date(), max: new Date() },
      selectedPeriodType: [],
      selectedScenarios: [],
    };
    this.selectedMetrics = [];
  }
}
