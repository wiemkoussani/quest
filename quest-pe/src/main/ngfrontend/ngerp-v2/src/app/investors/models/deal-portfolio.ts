import { DatePipe } from '@angular/common';
import { MultipleFormatPipe, RateFormatPipe, NumberFormatPipe } from 'utils-lib';
import { CONFIG } from '../../../environments/config';

export class DealPortfolio {
  amountFormatPipe: NumberFormatPipe = new NumberFormatPipe(CONFIG);
  multipleFormatPipe: MultipleFormatPipe = new MultipleFormatPipe();
  rateFormatPipe: RateFormatPipe = new RateFormatPipe();

  datePipe = new DatePipe('en-FR');

  id: number;
  companyName: string;
  funds: string;
  invDate: any;
  exitDate: any;
  lastDivestmentDate: any;
  invEq: number;
  invDebt: number;
  totalInv: number;
  held: any;
  divest: any;
  costExited: number;
  divIntReal: number;
  exitProceeds: number;
  capGainReal: number;
  costMultReal: any;
  IRRreal: number;
  costUnrealized: number;
  divIntUnr: number;
  FMV: number;
  capGainUnreal: number;
  costMultUnreal: any;
  IRRunreal: number;
  valMeth: string;
  capGainOverall: number;
  costMultOverall: any;
  IRRoverall: number;

  constructor() {}

  convertToDealPortfolio(data: any, isTotalRow: boolean) {
    this.id = data.id;
    this.companyName = data.companyName;
    if (data.investmentEntities.firstInvestment != null)
      this.funds = data.investmentEntities.firstInvestment.investmentEntity.name;
    if (data.portfolioSimulation != null) {
      this.invDate = this.datePipe.transform(data.portfolioSimulation.firstInvestmentDate, 'dd/MM/yyyy');
      this.exitDate = this.datePipe.transform(data.portfolioSimulation.lastDivestmentValoDate, 'dd/MM/yyyy');
      this.lastDivestmentDate = this.datePipe.transform(data.portfolioSimulation.lastDivestmentDate, 'dd/MM/yyyy');
      this.invEq = this.amountFormatPipe.transform(
        data.portfolioSimulation.investedInEquity,
        isTotalRow ? 'FORMAT_DISPLAY' : 'RAW_DISPLAY',
      );
      this.invDebt = this.amountFormatPipe.transform(
        data.portfolioSimulation.investedInDebt,
        isTotalRow ? 'FORMAT_DISPLAY' : 'RAW_DISPLAY',
      );
      this.totalInv = this.amountFormatPipe.transform(
        data.portfolioSimulation.totalInvested,
        isTotalRow ? 'FORMAT_DISPLAY' : 'RAW_DISPLAY',
      );
      this.held = this.rateFormatPipe.transform(data.portfolioSimulation.held);
      this.divest = this.amountFormatPipe.transform(
        data.portfolioSimulation.divested,
        isTotalRow ? 'FORMAT_DISPLAY' : 'RAW_DISPLAY',
      );
      this.costExited = this.amountFormatPipe.transform(
        data.portfolioSimulation.costOfExited,
        isTotalRow ? 'FORMAT_DISPLAY' : 'RAW_DISPLAY',
      );
      this.divIntReal = this.amountFormatPipe.transform(
        data.portfolioSimulation.dividendsAndInterests,
        isTotalRow ? 'FORMAT_DISPLAY' : 'RAW_DISPLAY',
      );
      this.exitProceeds = this.amountFormatPipe.transform(
        data.portfolioSimulation.realizedProceeds,
        isTotalRow ? 'FORMAT_DISPLAY' : 'RAW_DISPLAY',
      );
      this.capGainReal = this.amountFormatPipe.transform(
        data.portfolioSimulation.capitalGain,
        isTotalRow ? 'FORMAT_DISPLAY' : 'RAW_DISPLAY',
      );
      this.costMultReal = this.amountFormatPipe.transform(data.portfolioSimulation.costMultiple);
      this.IRRreal = this.rateFormatPipe.transform(data.portfolioSimulation.grossIrr);
      this.costUnrealized = this.amountFormatPipe.transform(
        data.portfolioSimulation.costOfUnrealized,
        isTotalRow ? 'FORMAT_DISPLAY' : 'RAW_DISPLAY',
      );
      this.divIntUnr = this.amountFormatPipe.transform(
        data.portfolioSimulation.unrealizedDividendsAndInterests,
        isTotalRow ? 'FORMAT_DISPLAY' : 'RAW_DISPLAY',
      );
      this.FMV = this.amountFormatPipe.transform(
        data.portfolioSimulation.fmv,
        isTotalRow ? 'FORMAT_DISPLAY' : 'RAW_DISPLAY',
      );
      this.capGainUnreal = this.amountFormatPipe.transform(
        data.portfolioSimulation.unrealizedCapitalGain,
        isTotalRow ? 'FORMAT_DISPLAY' : 'RAW_DISPLAY',
      );
      this.costMultUnreal = this.multipleFormatPipe.transform(data.portfolioSimulation.unrealizedCostMultiple);
      this.IRRunreal = this.rateFormatPipe.transform(data.portfolioSimulation.unrealizedGrossIrr);

      if (data.portfolioSimulation.valuationMethod != null) {
        this.valMeth = data.portfolioSimulation.valuationMethod.value;
      }
      this.capGainOverall = this.amountFormatPipe.transform(
        data.portfolioSimulation.overallCapitalGain,
        isTotalRow ? 'FORMAT_DISPLAY' : 'RAW_DISPLAY',
      );
      this.costMultOverall = this.multipleFormatPipe.transform(data.portfolioSimulation.overallCostMultiple);
      this.IRRoverall = this.rateFormatPipe.transform(data.portfolioSimulation.overallGrossIrr);
    }
    return this;
  }
}
