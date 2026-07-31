import { investorContribution } from './investor-contribution';
import { FundName, BankAccount } from 'models-lib';
import { InvestorName } from 'src/app/investors/models/investor-name';
import { ReportSignature } from './report-signature';
import { ReportContact } from './report-contact';

export class NoticePDFData {
  investor: InvestorName;
  fund: FundName;
  type: string;
  opening: string;
  presentation: string;
  dateOfNoticeDate: string;
  dateOfCallDeadlineDate: string;
  purposeOpening: string;
  purpose: string;
  afterPurpose: string;
  investmentContributions: investorContribution;
  expensesContributions: investorContribution;
  managementFeesContributions: investorContribution;
  distributions: investorContribution;
  capitalContribution: investorContribution;
  aggregateFundCommitmentsAsOfToday: number;
  aggregateUndrawnCommitmentsAsOfToday: number;
  aggregateUndrawnCommitmentsFollowingNotice: number;
  investorsCommitmentAsPercentageOfAggregateFundCommitments: number;
  representation: string;
  signatures: string[];
  contacts: string;
  undrawnCommitmentFollowingTheLastDrawdown: number;
  capitalContributionRequestedUnderThisDrawdown: number;
  netDisbursementRequestedUnderThisDrawdown: number;
  aggregateCapitalContributionsFollowingThisDrawdown: number;
  remainingUndrawnComitmentFollowingThisDrawdown: number;
  bankAccount: BankAccount;
  issueDate: Date;

  constructor() {
    this.investmentContributions = new investorContribution();
    this.expensesContributions = new investorContribution();
    this.managementFeesContributions = new investorContribution();
    this.distributions = new investorContribution();
    this.capitalContribution = new investorContribution();
    this.signatures = [];
  }
}
