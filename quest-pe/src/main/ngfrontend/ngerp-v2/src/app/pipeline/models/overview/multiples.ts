import { SubmittedForm } from 'models-lib';

export class Multiples {
  sales: number;
  priceEarning: number;
  priceToBook: number;
  comments: string;
  premoneyEval: number;
  postmoneyEval: number;
  valuationAtEntry: any[] = [];
  customValuationAtEntry: SubmittedForm;
  constructor() {}
}
