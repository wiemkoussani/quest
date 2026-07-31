export class InvestorCashflowScheduleItem {
  date: Date;
  contribution: number;
  recDistribution: number;
  nonRecDistribut: number;
  equalization: number;
  nav: number;
  overallAmount: number;
  netProceds: number;
  cbm: number;
  cfToInvestor: number;
  totalCarriedInterest: number;

  constructor() {
    this.contribution = 0;
    this.recDistribution = 0;
    this.nonRecDistribut = 0;
    this.equalization = 0;
    this.nav = 0;
    this.overallAmount = 0;
    this.netProceds = 0;
    this.cbm = 0;
    this.cfToInvestor = 0;
    this.totalCarriedInterest = 0;
  }
}
