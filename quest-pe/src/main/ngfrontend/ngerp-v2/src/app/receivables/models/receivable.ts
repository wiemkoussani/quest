import { CapitalCallAndDistribution } from 'src/app/capital-calls-distributions/models/capital-calls-distribution';
import { Cashflow } from 'src/app/investment-cashflows/models/cashflow';

export class Receivable {
  id: number;
  company: any;
  beneficiary: any;
  currency: any;
  description: Text;
  fund: any;
  payer: any;
  invoiceDate: Date;
  paymentDate: Date;
  paid: boolean;
  validated: boolean;
  type: any;
  amount: number;
  payable: boolean;
  cashflow: Cashflow;
  distribution: CapitalCallAndDistribution;
  reminderBefore: number;
  withReminder: boolean;
  reminderDateChanged: boolean;
  amountFundCcy: number;
  selectedPortion: any;
  permissionLevel: number;
  capitalCallAndDistPermissionLevel: number;
  cashflowPermissionLevel: number;
  editCashflowPermissionLevel: number;

  constructor() {
    this.paid = false;
    this.validated = false;
    this.payable = false;
    this.reminderDateChanged = true;
  }
}
