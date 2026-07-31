import { DatePipe } from '@angular/common';
import { NumberFormatPipe } from '../../shared/pipes/number-format.pipe';

export class CapitalCallAndDistribution {
  datePipe = new DatePipe('en-FR');
  np = new NumberFormatPipe();
  date?: any;
  investorName?: string;
  typeCashflow?: string;
  amount?: string;
  description?: string;
  cashflowType: any = {
    CAPITAL_CALL: 'Capital call',
    DISTRIBUTION: 'Distribution',
    RESIDUAL_VALUE: 'Residual value',
    DISTRIBUTION_OF_CURRENT_PROCEEDS: 'Distribution of Current Proceeds',
  };

  constructor() {}

  convertCapitalCallAndDistribution(entity): CapitalCallAndDistribution {
    let capitalCallAndDistribution: CapitalCallAndDistribution = new CapitalCallAndDistribution();
    capitalCallAndDistribution.date = this.datePipe.transform(entity.date, 'dd/MM/yy');
    capitalCallAndDistribution.investorName = entity.investor.shortName;
    capitalCallAndDistribution.typeCashflow = entity.typeCashflow.code;
    capitalCallAndDistribution.amount = this.np.transform(entity.amount);
    capitalCallAndDistribution.description = entity.description;

    return capitalCallAndDistribution;
  }
}
