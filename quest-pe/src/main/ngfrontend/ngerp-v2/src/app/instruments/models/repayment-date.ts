import { AmortizationType } from './amortization-type.enum';
import { Periodicity } from './periodicity.enum';

export class RepaymentDate {
  id: number;

  fromDate: Date;

  toDate: Date;

  gracePeriodFromDate: Date;

  gracePeriodToDate: Date;

  amortizationType: AmortizationType;

  periodicityEnum: Periodicity;

  comments: string;

  kpi: string;

  specifyCriteria: string;
}
