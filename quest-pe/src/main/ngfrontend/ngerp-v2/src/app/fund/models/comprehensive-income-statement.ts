import { FinancialStatement } from './financial-statement';
import { FinancialStatementTypeEnum } from './financial-statement-type.enum';

export class ComprehensiveIncomeStatement extends FinancialStatement {
  otherNetChangesOfFinancialAssets: number;
  realizedGainLoss: number;
  transactionCost: number;
  interestIncome: number;
  dividendIncome: number;
  equalisationIncome: number;
  foreignExchangeDifference: number;
  totalNetIncome: number;
  investmentManagerFees: number;
  administrationFees: number;
  bankCharges: number;
  custodianFees: number;
  directorsFees: number;
  investmentCommitteeFees: number;
  professionalIndemnityFees: number;
  legalAndProfessionalFees: number;
  complianceAndRegulatoryFees: number;
  otherExpenses: number;
  totalOperatingExpenses: number;
  dividendDistribution: number;
  netMovementInNetAssets: number;
  constructor() {
    super();
    this.type = FinancialStatementTypeEnum.COMPREHENSIVE_INCOME;
  }
}
