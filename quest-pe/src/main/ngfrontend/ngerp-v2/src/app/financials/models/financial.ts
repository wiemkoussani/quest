import { Currency } from './currency';
import { Parameter } from '../models/parameter';
import { Company } from './company';
import { FinancialType } from '../models/financial-type';

export class Financial {
  id: number;
  financialSector: Parameter;
  financialStatus: Parameter;
  financialType: FinancialType;
  consolidated: boolean;
  year: Number;
  company: Company;
  currency: Currency;
  comment: Text;
  entryOrExit: string;
  documents: any[];
  isEdit: boolean;
  dealId: number;
  companyId: number;

  constructor() {
    this.documents = [];
    this.isEdit = false;
  }
}
