export class DatePeriodFilterDto {
  interval: { min: Date; max: Date };
  selectedPeriodType: ('AT_ENTRY' | 'AT_EXIT' | 'MONTHLY' | 'QUARTERLY' | 'HALF_YEARLY' | 'ANNUALLY' | 'DATES')[];
  selectedScenarios: any[];
}
