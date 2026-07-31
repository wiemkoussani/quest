export class DealCheckDto {
  name: string;
  shortName: string;
  uniqueIdentifier: string;
  firstInvestmentId: number;
  secondInvestmentId: number;
  coInvestmentIds: number[];
  isCoInvestment: boolean;

  constructor() {
    this.isCoInvestment = false;
  }
}
