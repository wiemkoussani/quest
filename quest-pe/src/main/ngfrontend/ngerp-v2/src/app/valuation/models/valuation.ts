import { FundPerformance } from 'src/app/fund/models/fund-performance';

export class Valuation {
  id: number;
  fundPerformance: FundPerformance;
  valuationParameter: any;

  constructor() {
    this.fundPerformance = new FundPerformance();
  }
}
