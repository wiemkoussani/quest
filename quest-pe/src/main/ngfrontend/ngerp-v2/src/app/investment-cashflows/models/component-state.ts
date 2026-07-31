export class ComponentState {
  uploadOn: boolean;
  filterOn: boolean;
  isGlobal: boolean;
  isDataFiltered: boolean;
  dealRelated: boolean;
  companyFundCombinationExist: boolean;
  companyFundCombinationValid: boolean;
  isNewCashflow: boolean;
  submitted: boolean;
  receivableRelated: boolean;
  loanRelated: boolean;
  loanValuationRelated: boolean;

  constructor() {
    this.uploadOn = false;
    this.filterOn = false;
    this.isGlobal = false;
    this.isDataFiltered = false;
    this.dealRelated = false;
    this.companyFundCombinationExist = true;
    this.companyFundCombinationValid = true;
    this.isNewCashflow = false;
    this.submitted = false;
    this.receivableRelated = false;
    this.loanRelated = false;
    this.loanValuationRelated = false;
  }
}
