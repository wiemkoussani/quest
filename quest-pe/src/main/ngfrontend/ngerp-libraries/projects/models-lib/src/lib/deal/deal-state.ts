export class DealState {
  isCoInvestment: boolean = false;
  isInvalidCrossInv: boolean = false;
  isInvalidFollowOnInv: boolean = false;
  investmentEntitiesEqual: boolean = false;
  submitted: boolean = false;
  isDuplicatedDeal: boolean = false;
  existDealTeam: boolean = false;
  confidentialValid: boolean = false;
  emptyTransaction: boolean = false;
  emptyTicketSize: boolean = false;
  emptyShareholdingPercentage: boolean = false;
  emptyInvestmentOpportunityEquityValue: boolean = false;
  isFollowOn: boolean;

  constructor() {
    this.isFollowOn = false;
  }
}
