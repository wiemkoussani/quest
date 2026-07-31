import { FundName, OverviewMainterms, Status, SubmittedForm } from 'models-lib';
import { Stakeholder } from './stakeholder';
import { DealInfo } from './overview/deal-info';
import { CompanySize } from './overview/company-size';
import { Multiples } from './overview/multiples';
import { MainInformations } from './overview/main-informations';
import { CashInOut } from './overview/cash-in-out';
import { CompanyProfile } from './overview/company-profile';
import { OverviewCompanyKeyDate } from './overview/overview-company-key-date';
import { OverviewIcApprovalDto } from './overview/overview-ic-approval';

export class DealCompanyOverview {
  id: number;
  dealStatus: string;
  dealStatusDto: Status;
  investmentType: any;
  country: any;
  deals: any[] = [];
  followOnDeals: any[] = [];
  status: string;
  fund: FundName = new FundName();
  cofund: FundName;
  cofunds: FundName[];
  stakeholders: Stakeholder[] = [];
  companyProfile: CompanyProfile = new CompanyProfile();
  overviewMainTerms: OverviewMainterms = new OverviewMainterms();
  dealInfo: DealInfo = new DealInfo();
  companySize: CompanySize = new CompanySize();
  multiples: Multiples = new Multiples();
  mainInformations: MainInformations = new MainInformations();
  cashInOut: CashInOut = new CashInOut();
  overviewIcApproval: OverviewIcApprovalDto = new OverviewIcApprovalDto();
  overviewCompanykeys: OverviewCompanyKeyDate = new OverviewCompanyKeyDate();
  ticketSizeLCY: number;
  submittedForm: SubmittedForm;

  constructor() {}
}
