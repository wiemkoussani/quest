import { UserManagement } from '../user-management/user-management';
import { Currency } from '../utils/Currency';
import { SubmittedForm } from '../custom-form/SubmittedForm';
import { DealSource } from './deal-source';

export class DealDto {
  confidential: boolean;
  dealLead: UserManagement;
  dealOwners: UserManagement[];
  id: number;
  investmentType: any;
  investments: DealInvestmentsDto;
  dealSources: DealSource[] = [];
  currency: Currency;
  keyStakeholders: Text;
  sectors: any[] = [];
  sectorList: any[] = [];
  transaction: number;
  ticketSize: number;
  associate: any;
  analyst: any;
  companyStatus: any;
  shareholdingPercentage: number;
  source: any;
  subStatus: any;
  investmentProfile: string;
  officersAndDirectors: Text;
  emptyInvestmentOpportunityEquityValue: number;
  investmentOpportunityEquityValue: number;
  ticketSizeLCY: number;
  exchangeRate: number;
  submittedForm: SubmittedForm;
  constructor() {
    this.confidential = false;
    this.investments = new DealInvestmentsDto();
  }
}
export class DealInvestmentsDto {
  firstInvestment: any = {};
  secondInvestment: any = {};
  coInvestments: any[] = [];

  constructor() {}
}
