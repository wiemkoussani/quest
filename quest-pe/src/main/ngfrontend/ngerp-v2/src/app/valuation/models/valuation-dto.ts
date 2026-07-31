export class ValuationDTO {
  id: number;
  calculationDate: Date;
  distributed: number;
  dpi: number;
  fairValue: number;
  fund: any;
  grossIrr: number;
  netIrr: number;
  netIrrAfterCarried: number;
  otherAssets: number;
  otherLiabilities: number;
  paidIn: number;
  residualValue: number;
  rvpi: number;
  totalCommitted: number;
  totalValue: number;
  tvpi: number;
  navAL: number;

  remainingAvailbleForDrowdown: number;

  investedInPortfolioCompanies: number;

  additionalCommitmentToPortfolioCompanies: number;

  totalInvestedInPortfolioCompanies: number;

  netCapitalContributed: number;

  additionalPlannedForFollowOnInvestments: number;

  netOperatingExpenses: number;

  realizedPortfolioGainsLosses: number;

  unrealizedPortfolioGainsLosses: number;

  navPTF: number;

  contignementLiabilities: number;

  permissionLevel: number;

  constructor() {}

  public convertToDto(data: any) {
    this.id = data.id;
    this.calculationDate = data.calculationDate;
    this.distributed = data.distributed;
    this.dpi = data.dpi;
    this.fairValue = data.fairValue;
    this.fund = data.fund;
    this.grossIrr = data.grossIrr;
    this.netIrr = data.netIrr;
    this.netIrrAfterCarried = data.netIrrAfterCarried;
    this.otherAssets = data.otherAssets;
    this.otherLiabilities = data.otherLiabilities;
    this.paidIn = data.paidIn;
    this.residualValue = data.residualValue;
    this.rvpi = data.rvpi;
    this.totalCommitted = data.totalCommitted;
    this.totalValue = data.totalValue;
    this.tvpi = data.tvpi;
    this.navAL = data.navAL;
    this.remainingAvailbleForDrowdown = data.remainingAvailbleForDrowdown;
    this.investedInPortfolioCompanies = data.investedInPortfolioCompanies;
    this.additionalCommitmentToPortfolioCompanies = data.additionalCommitmentToPortfolioCompanies;
    this.additionalPlannedForFollowOnInvestments = data.additionalPlannedForFollowOnInvestments;
    this.totalInvestedInPortfolioCompanies = data.totalInvestedInPortfolioCompanies;
    this.netCapitalContributed = data.netCapitalContributed;
    this.netOperatingExpenses = data.netOperatingExpenses;
    this.realizedPortfolioGainsLosses = data.realizedPortfolioGainsLosses;
    this.unrealizedPortfolioGainsLosses = data.unrealizedPortfolioGainsLosses;
    this.navPTF = data.navPTF;
    this.contignementLiabilities = data.contignementLiabilities;
    this.permissionLevel = data.permissionLevel;
  }
}
