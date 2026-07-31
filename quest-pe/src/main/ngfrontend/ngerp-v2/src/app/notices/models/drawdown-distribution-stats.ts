import { Drawdown } from './drawdown';
import { InvestorName } from 'src/app/investors/models/investor-name';

export class DrawdownDistributionStats {
  id: number;
  unfundedCommitment: number;
  netCapitalContribution: number;
  cumulativeContribution: number;
  cumulativeDistribution: number;
  recallable: number;
  nonRecallable: number;
  dividends: number;
  sharesIssued: number;
  numberOfShares: number;
  percentageShareholding: number;
  shareValuePerUnit: number;
  drawdown: Drawdown;
  investor: InvestorName;
  cumulativeIssuedNbOfShares: number;
  cumulativeRedeemedNbOfShares: number;
  cumulativeDrawdownContribution: number;
  cumulativeRecallableDistribution: number;
  cumulativeNonRecallableDistribution: number;
  cumulativeDividendsDistribution: number;

  constructor(investor?: InvestorName, drawdown?: Drawdown) {
    this.investor = investor || null;
    this.drawdown = drawdown || null;
    this.unfundedCommitment = 0;
    this.netCapitalContribution = 0;
    this.cumulativeContribution = 0;
    this.cumulativeDistribution = 0;
    this.recallable = 0;
    this.nonRecallable = 0;
    this.dividends = 0;
    this.sharesIssued = 0;
    this.numberOfShares = 0;
    this.percentageShareholding = 0;
    this.shareValuePerUnit = 0;
    this.cumulativeIssuedNbOfShares = 0;
    this.cumulativeRedeemedNbOfShares = 0;
    this.cumulativeDrawdownContribution = 0;
    this.cumulativeRecallableDistribution = 0;
    this.cumulativeNonRecallableDistribution = 0;
    this.cumulativeDividendsDistribution = 0;
  }

  setShareholdingStats(
    sharesIssued: number,
    numberOfShares: number,
    percentageShareholding: number,
    cumulativeIssuedNbOfShares: number,
    cumulativeRedeemedNbOfShares: number,
  ) {
    this.sharesIssued = sharesIssued;
    this.numberOfShares = numberOfShares;
    this.percentageShareholding = percentageShareholding;
    this.cumulativeIssuedNbOfShares = cumulativeIssuedNbOfShares;
    this.cumulativeRedeemedNbOfShares = cumulativeRedeemedNbOfShares;
  }

  setCumulativeStats(
    cumulativeDrawdownContribution: number,
    cumulativeDistribution: number,
    cumulativeRecallableDistribution: number,
    cumulativeNonRecallableDistribution: number,
    cumulativeDividendsDistribution: number,
  ) {
    this.cumulativeDrawdownContribution = cumulativeDrawdownContribution;
    this.cumulativeDistribution = cumulativeDistribution;
    this.cumulativeRecallableDistribution = cumulativeRecallableDistribution;
    this.cumulativeNonRecallableDistribution = cumulativeNonRecallableDistribution;
    this.cumulativeDividendsDistribution = cumulativeDividendsDistribution;
  }

  setStats(unfundedCommitment: number, netCapitalContribution: number) {
    this.unfundedCommitment = unfundedCommitment;
    this.netCapitalContribution = netCapitalContribution;
  }
}
