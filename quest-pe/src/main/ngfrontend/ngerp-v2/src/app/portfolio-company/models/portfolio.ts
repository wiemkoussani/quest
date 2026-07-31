export class Portfolio {
  id: number;
  company: string;
  funds: string;
  invDate: number;
  exDate: number;
  exValoDate: number;
  invEquity: number;
  invEquityCatalog: number;
  invEquityHorsCatalog: number;
  invEquityFree: number;
  invDebt: number;
  invDebtFree: number;
  invDebtHorsCatalog: number;
  invDebtCatalog: number;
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
  country: any;
  sectors: any[];
  sectorsDisplayName: string;
  currency: any;
  soughtTransaction: string;
  businessDescription: string;
  fundInvestmentSize: number;
  dealStatus: string;
  backgroundColor: string;
  portfolioInformation: any;
  companyDescription: string;
  permissionLevel: number;
  historyPermissionLevel: number;
  companySectors: any[];

  constructor() {
    this.funds = '';
    this.sectors = [];
    this.fundInvestmentSize = 0;
    this.sectorsDisplayName = '';
    this.businessDescription = '';
    this.companyDescription = '';
    this.soughtTransaction = '';
    this.companySectors = [];
  }

  public convertToPortfolio(data: any) {
    this.id = data.id;
    this.company = data.companyName;
    this.companyDescription = data.companyDescription;
    if (data.investmentEntities.firstInvestment != null) {
      this.funds += data.investmentEntities.firstInvestment.investmentEntity.name;
      this.fundInvestmentSize = data.investmentEntities.firstInvestment.investmentSize;
    }
    if (data.investmentEntities.coInvestments != null) {
      data.investmentEntities.coInvestments.forEach((investment) => {
        this.funds += `,${investment.investmentEntity.name}`;
        this.fundInvestmentSize += investment.investmentSize;
      });
    }
    this.invDate = data.portfolioSimulation.firstInvestmentDate;
    this.exValoDate = data.portfolioSimulation.lastDivestmentValoDate;
    this.exDate = data.portfolioSimulation.lastDivestmentDate;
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
    this.currency = data.localCurrency ? data.localCurrency.name : '-';
    this.soughtTransaction = data.soughtTransaction;
    this.businessDescription = data.businessDescription;
    this.country = data.country ? data.country.name : '-';
    this.sectors = data.sectors;
    this.dealStatus = data.dealStatus;
    this.backgroundColor = data.dealStatusColor;
    if (data.sectors.length !== 0) {
      this.sectors.map((sector) => {
        let sectorName = `${sector.name}.` + `\n`;
        this.sectorsDisplayName += sectorName;
      });
    } else {
      this.sectorsDisplayName = '-';
    }
    this.portfolioInformation = data.portfolioInformation;
    this.permissionLevel = data.permissionLevel;
    this.historyPermissionLevel = data.historyPermissionLevel;
    this.companySectors = data.companySectors;
  }
  public setPortfoliosectorsDisplayName(data: any) {
    if (data.sectors.length == 0 && data.companySectors.length !== 0) {
      this.sectorsDisplayName = '';
      this.companySectors.map((sector) => {
        let sectorName = `${sector.name}.` + `\n`;
        this.sectorsDisplayName += sectorName;
      });
    } else {
      this.sectorsDisplayName = '-';
    }
  }
}
