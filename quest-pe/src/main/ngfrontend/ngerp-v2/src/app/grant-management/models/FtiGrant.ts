import { Contact, Document } from 'models-lib';
import { FinancialPlan } from './FinancialPlan';
import { InvestmentPlan } from './InvestmentPlan';
import { Project } from './Project';
import { UnlockRequestHistory } from './UnlockRequestHistory';

export class FtiGrant {
  id: number;
  benefitGrantDecisionNumber: string;
  investmentPlan: InvestmentPlan;
  financialPlan: FinancialPlan;
  promoter: Contact;
  project: Project;
  amount: number;
  benefitName: String;
  documents: Document[];
  unlockRequestHistory: UnlockRequestHistory[];
  firstRequestInitiationDays: number[];
  secondRequestInitiationDays: number[];
  finishDays: number[];
  editInfrastructure: boolean;
  group: string;
  amountInvestPercent: number;
  amountExpenseInfra: number;
  hasInfrastructureAddButton: boolean = false;
  constructor() {
    this.documents = [];
  }
}
