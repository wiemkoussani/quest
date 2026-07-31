export class FundPerformance {
  overallCost: number;
  realizedCost: number;
  unrealizedCost: number;
  realizedCapitalGain: number;
  unrealizedCapitalGain: number;
  overallCapitalGain: number;
  realizedCostMultiple: number;
  unrealizedCostMultiple: number;
  overallCostMultiple: number;
  realizedIRR: number;
  unrealizedIRR: number;
  overallIRR: number;
  totalInvested: number;
  totalCommitmentRate: number;
  investmentTicket: number;
  ptfCompaniesCount: number;
  exitedCompaniesCount: number;

  constructor() {
    this.overallCost = 0;
    this.realizedCost = 0;
    this.unrealizedCost = 0;
    this.realizedCapitalGain = 0;
    this.unrealizedCapitalGain = 0;
    this.overallCapitalGain = 0;
    this.realizedCostMultiple = 0;
    this.unrealizedCostMultiple = 0;
    this.overallCostMultiple = 0;
    this.realizedIRR = 0;
    this.unrealizedIRR = 0;
    this.overallIRR = 0;
    this.totalInvested = 0;
    this.totalCommitmentRate = 0;
    this.investmentTicket = 0;
    this.ptfCompaniesCount = 0;
    this.exitedCompaniesCount = 0;
  }

  getPerformanceFromData(data) {
    this.ptfCompaniesCount = data['companiesNumber'];
    this.exitedCompaniesCount = data['exitedNumber'];
    this.totalInvested = data['totalInvested'];
    this.totalCommitmentRate = Math.round(data['commitedCapital'] / this.ptfCompaniesCount);
    this.investmentTicket = data['investmentTicket'];
    this.realizedCost = this.assignValue(data['simulation']['portfolioPerformance'].costOfExited);
    this.unrealizedCost = this.assignValue(data['simulation']['portfolioPerformance'].costOfUnrealized);
    this.overallCost = this.assignValue(
      data['simulation']['portfolioPerformance'].costOfExited +
        data['simulation']['portfolioPerformance'].costOfUnrealized,
    );
    this.realizedCapitalGain = this.assignValue(data['simulation']['portfolioPerformance'].capitalGain);
    this.unrealizedCapitalGain = this.assignValue(data['simulation']['portfolioPerformance'].unrealizedCapitalGain);
    this.overallCapitalGain = this.assignValue(data['simulation']['portfolioPerformance'].overallCapitalGain);
    this.realizedCostMultiple = data['simulation']['portfolioPerformance'].costMultiple;
    this.unrealizedCostMultiple = data['simulation']['portfolioPerformance'].unrealizedCostMultiple;
    this.overallCostMultiple = data['simulation']['portfolioPerformance'].overallCostMultiple;
    this.realizedIRR = data['simulation']['portfolioPerformance'].grossIrr;
    this.unrealizedIRR = data['simulation']['portfolioPerformance'].unrealizedGrossIrr;
    this.overallIRR = data['simulation']['portfolioPerformance'].overallGrossIrr;
  }

  private assignValue(dataValue: any): number {
    return dataValue == 'NaN' ? 0 : dataValue;
  }
}
