import { AfricinvestEntity, Parameter, Currency } from 'models-lib';

export class FeesGrid {
  advisor: AfricinvestEntity;
  amountToBeReInvoiced: string;
  approvedBudgetInLcy: number;
  classification: Parameter;
  currency: Currency;
  date: Date;
  deal: any;
  equivalentInEuro: number;
  id: number;
  provider: AfricinvestEntity;
  scopeOfServices: string;
  invoiced: number;
  paid: number;

  constructor() {}
}
