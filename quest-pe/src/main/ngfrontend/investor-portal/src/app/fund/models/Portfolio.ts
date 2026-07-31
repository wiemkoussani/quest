import { DatePipe } from '@angular/common';
import { NumberFormatPipe } from '../../shared/pipes/number-format.pipe';

export class FundPortfolio {
  datePipe = new DatePipe('en-FR');
  np = new NumberFormatPipe();
  company: string;
  invDate: any;
  exValDate: any;
  invEq: any;
  invDebt: any;
  totalInv: any;
  heldPercent: any;
  divPercent: any;
  realizedCapGain: any;
  realizedCostMult: any;
  realizedIRR: any;
  unrealizedCapGain: any;
  unrealizedCostMult: any;
  unrealizedIRR: any;
  overallCapGain: any;
  overallCostMult: any;
  overallIRR: any;
  id: number;

  constructor() {}

  convertToPortfolio(entity): FundPortfolio {
    let portfolio: FundPortfolio = new FundPortfolio();
    portfolio.company = entity.companyName;
    portfolio.id = entity.id;
    portfolio.invDate = this.datePipe.transform(entity.portfolioSimulation.firstInvestmentDate, 'dd/MM/yy');
    portfolio.exValDate = this.datePipe.transform(entity.portfolioSimulation.lastDivestmentValoDate, 'dd/MM/yy ');

    portfolio.invEq = this.np.transform(entity.portfolioSimulation.investedInEquity);

    portfolio.invDebt = this.np.transform(entity.portfolioSimulation.investedInDebt);

    portfolio.totalInv = this.np.transform(entity.portfolioSimulation.totalInvested);

    portfolio.heldPercent = `${entity.portfolioSimulation.held}%`;
    portfolio.divPercent = `${entity.portfolioSimulation.divested}%`;

    portfolio.realizedCapGain = this.np.transform(entity.portfolioSimulation.capitalGain);

    if (entity.portfolioSimulation.costMultiple !== 0) {
      portfolio.realizedCostMult = `x${this.np.transform(entity.portfolioSimulation.costMultiple)}`;
    } else {
      portfolio.realizedCostMult = this.np.transform(entity.portfolioSimulation.costMultiple);
    }

    if (entity.portfolioSimulation.grossIrr !== 1000 && entity.portfolioSimulation.grossIrr != null) {
      portfolio.realizedIRR = `${entity.portfolioSimulation.grossIrr}%`;
    } else {
      portfolio.realizedIRR = '-';
    }

    portfolio.unrealizedCapGain = this.np.transform(entity.portfolioSimulation.unrealizedCapitalGain);

    if (entity.portfolioSimulation.unrealizedCostMultiple !== 0) {
      portfolio.unrealizedCostMult = `x${this.np.transform(entity.portfolioSimulation.unrealizedCostMultiple)}`;
    } else {
      portfolio.unrealizedCostMult = this.np.transform(entity.portfolioSimulation.unrealizedCostMultiple);
    }

    if (
      entity.portfolioSimulation.unrealizedGrossIrr !== 1000 &&
      entity.portfolioSimulation.unrealizedGrossIrr != null
    ) {
      portfolio.unrealizedIRR = `${entity.portfolioSimulation.unrealizedGrossIrr}%`;
    } else {
      portfolio.unrealizedIRR = '-';
    }

    portfolio.overallCapGain = this.np.transform(entity.portfolioSimulation.overallCapitalGain);

    if (entity.portfolioSimulation.overallCostMultiple !== 0) {
      portfolio.overallCostMult = `x${this.np.transform(entity.portfolioSimulation.overallCostMultiple)}`;
    } else {
      portfolio.overallCostMult = this.np.transform(entity.portfolioSimulation.overallCostMultiple);
    }

    if (entity.portfolioSimulation.overallGrossIrr !== 1000 && entity.portfolioSimulation.overallGrossIrr != null) {
      portfolio.overallIRR = `${entity.portfolioSimulation.overallGrossIrr}%`;
    } else {
      portfolio.overallIRR = '-';
    }

    return portfolio;
  }
}
