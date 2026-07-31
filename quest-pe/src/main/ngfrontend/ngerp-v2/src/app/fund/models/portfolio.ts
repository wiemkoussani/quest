export class Portfolio {
  id: number;
  company: string;
  funds: string;
  invDate: number;
  exDate: number;
  invEquity: number;
  invEquityCatalog: number;
  invEquityHorsCatalog: number;
  invEquityFree: number;
  invDebt: number;
  invDebtFree: number;
  invDebtHorsCatalog: number;
  invDebtCatalog: number;
  iDebtCatalog: number;
  totInv: number;
  held: number;
  div: number;
  RCostExit: number;
  RDivInt: number;
  RExProc: number;
  RCGain: number;
  RCMult: number;
  RIrr: number;
  CostUnr: number;
  UnDivInt: number;
  UnFMV: number;
  UnCGain: number;
  UnCMult: number;
  UnIrr: number;
  valMeth: string;
  OvCGain: number;
  OvCMult: number;
  OvIrr: number;

  constructor() {
    this.funds = '';
  }

  public convertToPortfolio(data: any) {
    this.id = data.id;
    this.company = data.companyName;
    if (data.investmentEntities.firstInvestment != null) {
      this.funds += data.investmentEntities.firstInvestment.investmentEntity.name;
    }
    if (data.investmentEntities.secondInvestment != null) {
      this.funds += `,${data.investmentEntities.secondInvestment.investmentEntity.name}`;
    }
    this.invDate = data.portfolioSimulation.firstInvestmentDate;
    this.exDate = data.portfolioSimulation.lastDivestmentValoDate;
    this.invEquity = data.portfolioSimulation.investedInEquity;
    this.invEquityCatalog = data.portfolioSimulation.investedInEquityCatalog;
    this.invEquityHorsCatalog = data.portfolioSimulation.investedInEquityHorsCatalog;
    this.invEquityFree = data.portfolioSimulation.investedInEquityFree;
    this.invDebt = data.portfolioSimulation.investedInDebt;
    this.invDebtCatalog = data.portfolioSimulation.investedInDebtCatalog;
    this.invDebtHorsCatalog = data.portfolioSimulation.investedInDebtHorsCatalog;
    this.invDebtFree = data.portfolioSimulation.investedInDebtFree;
    this.totInv = data.portfolioSimulation.totalInvested;
    this.held = data.portfolioSimulation.held;
    this.div = data.portfolioSimulation.divested;
    this.RCostExit = data.portfolioSimulation.costOfExited;
    this.RDivInt = data.portfolioSimulation.dividendsAndInterests;
    this.RExProc = data.portfolioSimulation.realizedProceeds;
    this.RCGain = data.portfolioSimulation.capitalGain;
    this.RCMult = data.portfolioSimulation.costMultiple;
    this.RIrr = data.portfolioSimulation.grossIrr;
    this.CostUnr = data.portfolioSimulation.costOfUnrealized;
    this.UnDivInt = data.portfolioSimulation.unrealizedDividendsAndInterests;
    this.UnFMV = data.portfolioSimulation.fmv;
    this.UnCGain = data.portfolioSimulation.unrealizedCapitalGain;
    this.UnCMult = data.portfolioSimulation.unrealizedCostMultiple;
    this.UnIrr = data.portfolioSimulation.unrealizedGrossIrr;
    this.valMeth =
      data.portfolioSimulation.valuationMethod != null ? data.portfolioSimulation.valuationMethod.value : '';
    this.OvCGain = data.portfolioSimulation.overallCapitalGain;
    this.OvCMult = data.portfolioSimulation.overallCostMultiple;
    this.OvIrr = data.portfolioSimulation.overallGrossIrr;
  }
}
