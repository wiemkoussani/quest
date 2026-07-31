export class ReceivableState {
  isGlobal: boolean;
  filterOn: boolean;
  filterMode: boolean;
  isValidCombination: boolean;
  isValidFundInvestorCombination: boolean;
  submitted: boolean;
  submittedGeneration: boolean;
  isValidDealStatus: boolean;
  constructor() {
    this.isValidCombination = true;
    this.isValidFundInvestorCombination = true;
    this.isValidDealStatus = true;
  }
}
