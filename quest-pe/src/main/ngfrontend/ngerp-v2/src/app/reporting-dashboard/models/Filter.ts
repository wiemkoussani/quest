export class Filter {
  id: number;
  locations?: number[] = [];
  sectors?: number[] = [];
  funds?: number[] = [];
  companies?: number[] = [];
  officeInCharge?: number[] = [];
  operationTypes?: number[] = [];
  investors?: number[] = [];
  startDate: any;
  endDate: any;
  cashflowStartDate: Date;
  cashflowEndDate: Date;
  status: string[] = [];
  investementRanges: string[] = [];
  eAndsCategories: string[] = [];
  exitTypes: string[] = [];
  startInvestDate: Date;
  endInvestDate: Date;
  startExitDate: Date;
  endExitDate: Date;
  constructor() {}
}
