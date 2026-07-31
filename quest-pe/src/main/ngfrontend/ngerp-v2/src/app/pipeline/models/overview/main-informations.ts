import { Currency } from 'src/app/esg/models/currency';
import { InvestmentEntity, Office, Parameter } from 'models-lib';

export class MainInformations {
  currency: Currency;
  firstInvestmentEntity: InvestmentEntity;
  secondInvestmentEntity: any = {};
  coInvestmentEntities:any[] = [];
  investmentRange: Parameter;
  // ticketSize: number;
  // ticketSizeLCY: number;
  transaction: number;
  dealOwners: any[];
  office: Office;
  exchangeRate: number;

  constructor() {}
}
