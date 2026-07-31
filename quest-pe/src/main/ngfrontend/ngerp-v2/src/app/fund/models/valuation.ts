import { FundPerformance } from './fund-performance';

export class Valuation {
  id: number;
  fundPerformance: FundPerformance;
  valuationParameter: any;

  constructor() {
    this.fundPerformance = new FundPerformance();
  }
}
