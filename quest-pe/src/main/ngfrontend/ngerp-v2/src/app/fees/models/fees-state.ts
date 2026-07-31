export class FeesState {
  filterOn: boolean;
  isDataFiltered: boolean;
  submitted: boolean;
  emptyPaid: boolean;
  emptyPaidFcy: boolean;
  emptyInvoiced: boolean;
  CFExist: boolean;
  emptyApprovedBudget: boolean;

  constructor() {
    this.emptyApprovedBudget = false;
    this.emptyInvoiced = false;
    this.emptyPaid = false;
    this.emptyPaidFcy = false;
    this.CFExist = true;
    this.filterOn = false;
  }
}
