import { SubmittedForm } from 'models-lib';

export class CompanySize {
  asOfYear: number;
  asOfDate: Date;
  financialsCurrency: any;
  ebitda: number;
  netIncome: number;
  numberOfEmployees: number;
  netEquity: number;
  netDebt: number;
  totalAssets: number;
  turnover: number;
  salaries: number;
  keyFigures: any[] = [];
  companyCustomIndicators: any[] = [];
  customKeyFigures: SubmittedForm;
  revenue: number;

  constructor() {}
}
