import { AfricinvestEntity, Parameter, Currency } from 'models-lib';
import { FeesComponent } from '../components/fees/fees.component';
import { FeesHistory } from './fees-history';
import { PaymentDetail } from './payment-detail';

export class FeesDto {
  advisor: AfricinvestEntity;
  amountToBeReInvoiced: string;
  approvedBudgetInLcy: number = 0;
  classification: Parameter;
  currency: Currency;
  date: Date;
  deal: any;
  equivalentInEuro: number;
  id: number;
  providers: AfricinvestEntity[] = [];
  scopeOfServices: string;
  invoiced: number;
  paid: number;
  paidFcy: number;
  description: string;
  documents: any[];
  history: FeesHistory[];
  company: any;
  fund: any;
  contractSigningDate: Date;
  estimatedBudget: number;
  subType: Parameter;
  paymentDetails: PaymentDetail[] = [];
  permissionLevel: number;

  constructor() {
    this.providers = [];
    this.history = [];
    this.documents = [];
  }
}
