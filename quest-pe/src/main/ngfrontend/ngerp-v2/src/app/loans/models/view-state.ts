export class ViewState {
  submitted: boolean;
  emptyAmount: boolean;
  emptyDuration: boolean;
  emptyGracePeriod: boolean;
  emptyRatePercentage: boolean;
  emptyPeriodicity: boolean;
  isValidCombination: boolean;
  isFundInvestorValidCombination: boolean;

  constructor() {
    this.isValidCombination = true;
    this.isFundInvestorValidCombination = true;
  }
}
