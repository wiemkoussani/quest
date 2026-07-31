export class ComponentState {
  filterOn: boolean;
  filteredDataMode: boolean;
  fundInvestorCombinationExist: boolean;
  submitted: boolean;
  emptyAmount: boolean;
  invalidApproach: boolean;

  constructor() {
    this.filterOn = false;
    this.filteredDataMode = false;
    this.fundInvestorCombinationExist = false;
    this.submitted = false;
    this.emptyAmount = false;
    this.invalidApproach = false;
  }
}
