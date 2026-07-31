import { SelectItem } from 'primeng/api';
import { Investor } from 'models-lib';

export class ManagementFeesConfiguration {
  id: number;
  year: number;
  yearObj: SelectItem;
  costOfInvestment: number;
  beginOfInvestmentDate: number;
  endOfInvestmentDate: number;
  beginOfDivestmentDate: number;
  endOfDivestmentDate: number;
  annualFees: number;
  includedInvestors: Investor[];
  excludedInvestors: Investor[];

  constructor() {
    this.includedInvestors = [];
    this.excludedInvestors = [];
  }
}
