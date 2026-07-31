export class FollowUpListFilter {
  committeeId: number;
  fundId: number;
  dealId: number;

  companyId: number;

  constructor(committeeId: number, fundId: number, dealId: number, companyId: number) {
    this.committeeId = committeeId;
    this.fundId = fundId;
    this.dealId = dealId;
    this.companyId = companyId;
  }
}
