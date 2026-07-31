export class SelectedFilter {
  id: number;
  locations?: any[] = [];
  sectors?: any[] = [];
  funds?: any[] = [];
  companies?: any[] = [];
  officeInCharge?: any[] = [];
  status?: any[] = [];
  operationTypes?: any[] = [];
  investors?: any[] = [];
  startDate?: any;
  endDate?: any;
  cashflowStartDate?: Date;
  cashflowEndDate?: Date;
  investementRanges?: any[] = [];
  startInvestDate?: Date;
  endInvestDate?: Date;
  startExitDate?: Date;
  endExitDate?: Date;
  eandsCategories: string[] = [];
  exitTypes: string[] = [];

  constructor() {}
}
