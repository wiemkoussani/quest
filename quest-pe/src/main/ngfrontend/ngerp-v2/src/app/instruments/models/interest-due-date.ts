import { Periodicity } from './periodicity.enum';

export class InterestDueDate {
  id: number;

  rateType: string;

  additionalProfitRate: string;

  rate: number;

  fromDate: Date;

  toDate: Date;

  periodicity: Periodicity;

  comments: string;

  withholdingTaxRateExist: boolean;

  withholdingTaxRate: string;
}
